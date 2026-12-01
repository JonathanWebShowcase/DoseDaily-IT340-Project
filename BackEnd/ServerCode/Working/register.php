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

//Grab the raw data from the request body
$rawInput = file_get_contents('php://input');

//we need to set the rules for the cookie we are sending back before we send it back
require_once "/var/www/private/cookieManager.php";

//initiate the session from php side
session_start();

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
        
        if(checkEmailExists($pdo, $cleanJSON["email"])){
                sendErrorResponse(409, false, "Duplicate Email Found");
        }


        //check if the CLEAN Json is there
        if ($cleanJSON){
                //check if the email you are trying to work with is taken
                //Internal Error Handling 

                //call the function to make PDO request
                $dbresponse = attemptRegister($pdo, $cleanJSON);
        }
        //if function found RegEx errors Send back error 
        else{
                sendErrorResponse(422, false, "Invalid Data Sent");
        }

// 4) Return data to the user

        //check if theres a response from the DB  
        if ($dbresponse){
                //initialize the session variables
                $_SESSION["logged_in"] = true;
                $_SESSION["firstname"] = $dbresponse["firstname"];
                $_SESSION["type"] = $dbresponse["type"];
                $_SESSION["userID"] = $dbresponse["id"];

                //send response to the user
                serverReturn();
        }
        //Send Back Database error to client
        else{
                sendErrorResponse(412, false, "Empty DataBase");
        }
        
/*
============================================================================================================
        FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/
//PDO to register the USER
function attemptRegister($pdo, $cleanJSON){
//1) Use a try catch to look for any errors
        try {
        //1) Prepare the SQL statement to be made to the backend
                $stmt = $pdo->prepare("INSERT INTO users (firstname, lastname, email, password, type)
                        VALUES (:firstname, :lastname, :email, :password, :type)");
                
        //2) will hold true or false if the SQL worked and user was entered
                $result = $stmt->execute([
                        ":firstname" => $cleanJSON["firstname"],
                        ":lastname"  => $cleanJSON["lastname"],
                        ":email"     => $cleanJSON["email"],
                        //using password_hash to hash the password before inserting into the DB
                        ":password"  => password_hash($cleanJSON["password"], PASSWORD_DEFAULT),
                        ":type"      => $cleanJSON["type"]
                        ]);

        //3) check if the SQL succeded return true or false
                if($result){
                //1) this is MySQL code to get the last inputed index and use that to grab the user data from table
                        $newUserId = $pdo->lastInsertId();

                        //prepre the sql to get everything where id = the id we got above
                        $userStmt = $pdo->prepare("SELECT * FROM users WHERE id = :id");
                        $userStmt->execute([':id' => $newUserId]);
                        
                        //return the proper JSON
                        return $userStmt->fetch(PDO::FETCH_ASSOC);

                }
                else{
                        return false;
                }

        } catch (PDOException $e) {
                //Log the error message for debugging
                error_log("Registration SQL error: " . $e->getMessage());
                return false;
        }       
}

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
        http_response_code(200);

        //build out template for proper response
        $goodResponse = [
                "userID" => $_SESSION["userID"],
                "firstname" => $_SESSION["firstname"],
                "type" => $_SESSION["type"]
        ];

        //send out data and exit
        echo json_encode($goodResponse);
        exit;
}

//function to check if the email is already registered since you dont want duplicate accounts 
        function checkEmailExists($pdo, $email) {
        //1) prepare the SQL that checks the DB for any existing emails
                $stmt = $pdo->prepare("SELECT id FROM users WHERE email = :email LIMIT 1");
                $stmt->execute([":email" => $email]);

        //2) response from DB
                $emailRes = $stmt->fetch(PDO::FETCH_ASSOC);
        //3) if it returns anything send back an error because duplicate email found
                if ($emailRes) {
                        error_log("Email Duplicate fouind");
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