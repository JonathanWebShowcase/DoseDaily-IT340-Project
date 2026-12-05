<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the php to read and process the request
- Author: Jonathan Rodriguez
============================================================================================================
*/

//PRCE is the engine used for the preg_match, this turns OFF J.I.T that causes memory issues
ini_set('pcre.jit', '0');

//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//require the database connection
require_once "/var/www/private/connection.php";
require_once "/var/www/private/emailHandler.php";

//Grab the raw data from the request body
$rawInput = file_get_contents('php://input');

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic


EXPECTED INPUT 
        {
        "firstname" => a
        "lastname" => b
        "email" => c
        "password" => d
        "type" => e
        }

EXPECTED OUTPUT
        {
        "firstname" => b,
        "userID" => c,
        "type" => d
        }


============================================================================================================
*/

//1) Check if the session is valid 
        if($_SERVER["REQUEST_METHOD"] !== "POST") {
                //405 says you made the connection but you are using the wrong HTTP method
                sendErrorResponse(405, false, "incorrect Request Type");
        }


//2) Check if valid JSON input

        //turn the data into a PHP array
        try{
        //1) Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

        //2) assign variables off of the JSON
                $firstname = $data["firstname"];
                $lastname = $data["lastname"];
                $email = $data["email"];
                $password = $data["password"];
                $type = $data["type"];

        //3) prepare a valid JSON variable 
                $validUserJSON = [
                        "firstname" => $firstname,
                        "lastname" => $lastname,
                        "email" => $email,
                        "password" => $password,
                        "type" => $type,
                ];

        } catch (JsonException $error){
                //on an error give bad request code
                sendErrorResponse(415, false, $error);
        }

// 2) Validate the data server wise

        //check if the JSOn is valid
        if (!validateData($validUserJSON)){
                sendErrorResponse(422, false, "Empty JSON array");
        }

// 3) Check for duplicate email
        
        if(checkEmailExists($pdo, $validUserJSON["email"])){
                sendErrorResponse(409, false, "Duplicate Email Found");
        }

// 4) Attempt to register and send code to user to the user
        try {
        //1) Start transaction to ensure that the entire process goes smooth and doesnt get missing or broken saves
                $pdo->beginTransaction();

        //2) Insert user into pendingUsers
                $stmt = $pdo->prepare("
                        INSERT INTO pendingUsers (firstname, lastname, email, password, type)
                        VALUES (:firstname, :lastname, :email, :password, :type)
                ");

                $stmt->execute([
                        ":firstname" => $validUserJSON["firstname"],
                        ":lastname"  => $validUserJSON["lastname"],
                        ":email"     => $validUserJSON["email"],
                        ":password"  => password_hash($validUserJSON["password"], PASSWORD_DEFAULT),
                        ":type"      => $validUserJSON["type"]
                ]);

        //3) Grab the newly created pendingUsers.id immediately aftr inserting the row above
                $newUserId = (int) $pdo->lastInsertId();

        //4) Generate ONE 6-digit code + hash it for the DB
                $plainCode  = str_pad((string) random_int(0, 999999), 6, '0', STR_PAD_LEFT);
                $hashedCode = password_hash($plainCode, PASSWORD_DEFAULT);

        //5) Calculate 15-minute expiration timestamp
                $tz = new DateTimeZone('America/New_York');
                $expiresAt = (new DateTimeImmutable('now', $tz))
                        ->modify('+15 minutes')
                        ->format('Y-m-d H:i:s');

        //6) Insert verification record linked to $newUserId
                $verStmt = $pdo->prepare("
                        INSERT INTO verification (pendingID, code, expires, attempts)
                        VALUES (:pendingID, :code, :expires, 0)
                ");
                $verStmt->execute([
                        ":pendingID" => $newUserId,
                        ":code"      => $hashedCode,
                        ":expires"   => $expiresAt
                ]);

        //7) Commit both inserts to MySQL
                $pdo->commit();

        // 7) Send Email and return success code to the client
                $body = "
                        <h2>Your Verification Code is</h2>
                        <p>$plainCode</h1>";
                sendEmail($validUserJSON["email"], "DoseDaily Verification Code", $body);
                serverReturn();

//5) Catch errors or success and return to client
        } catch (PDOException $e) {
        //1) Undo the pendingUsers insert if verification insert failed
                if ($pdo->inTransaction()) {
                        $pdo->rollBack();
                }
        
        //2) log the error
                error_log("Registration SQL error: " . $e->getMessage());
                sendErrorResponse(469, false, "Failed PDO transaction");
        }
        
/*
============================================================================================================
        FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/
//function for checking data validity will EXIT if not valid
function validateData($validUserJSON){
        //1) Define the regular expressions
                $emailRegex = '/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.(com|edu|org)$/';
                $passwordRegex = '/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/';
                $nameRegex = "/^[A-Za-z]+$/";

        //2) check the first name
                if (preg_match($nameRegex, $validUserJSON["firstname"]) === 0) {
                        //returns false to break out of function
                        return false;
                }

        //3) check the last name
                if (preg_match($nameRegex, $validUserJSON["lastname"]) === 0) {
                        //returns false to break out of function
                        return false;
                }

        //4) check the email
                if (preg_match($emailRegex, $validUserJSON["email"]) === 0) {
                        //returns false to break out of function
                        return false;
                }

        //5) check the password
                if (preg_match($passwordRegex, $validUserJSON["password"]) === 0) {
                        //returns false to break out of function
                        return false;
                }

        //6) return true if all tests passed
                return true;
}

//function to grab user data to prepare to send it back to client
function serverReturn(){
         //establish proper http code
        http_response_code(201);

        //build out template for proper response
        $goodResponse = [
                "success" => true,
                "messege" => "Code Send and Database Inserted into",
        ];

        //send out data and exit
        echo json_encode($goodResponse);
        exit;
}

//function to check if the email is already registered since you dont want duplicate accounts 
function checkEmailExists($pdo, $email) {
//----------------CHECK USERS TABLE---------------------------

//1) prepare the SQL that checks the DB for any existing emails
        $stmt = $pdo->prepare("SELECT id FROM users WHERE email = :email LIMIT 1");
        $stmt->execute([":email" => $email]);

//2) response from DB
        $emailRes = $stmt->fetch(PDO::FETCH_ASSOC);
//3) if it returns anything send back an error because duplicate email found
        if ($emailRes) {
                error_log("Email Duplicate found");
                return true;
        }

//----------------CHECK PENDING-USERS TABLE---------------------------

//1) prepare the SQL that checks the DB for any existing emails
        $stmt = $pdo->prepare("SELECT id FROM pendingUsers WHERE email = :email LIMIT 1");
        $stmt->execute([":email" => $email]);

//2) response from DB
        $emailRes = $stmt->fetch(PDO::FETCH_ASSOC);
//3) if it returns anything send back an error because duplicate email found
        if ($emailRes) {
                error_log("Email Duplicate found");
                return true;
        }

        return false;
}

//function for sending back error data based on response code 
function sendErrorResponse($statusCode, $status ,$data) {
        //set the HTTP code
        http_response_code($statusCode);
        //set the return message
        $responseJSON = [
                "status" => $status,
                "message" => $data
        ];
        //send back the response and exit the server
        echo json_encode($responseJSON);
        exit;
}

?>