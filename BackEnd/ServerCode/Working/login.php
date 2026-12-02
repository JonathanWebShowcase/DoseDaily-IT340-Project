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

//if not POST send back error
if($_SERVER["REQUEST_METHOD"] !== "POST") {
        //405 says you made the connectiopn but you are using the wrong HTTP method
        sendErrorResponse(405, false, "incorrect Request Type");
}

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic


EXPECTED INPUT 
        {
        "email" => x,
        "password" => y
        }

EXPECTED OUTPUT
        {
        "firstname" => b,
        "userID" => c,
        "type" => d
        }


============================================================================================================
*/

// 1) Check if the raw data is acceptable JSON 

        //turn the data into a PHP array
        try{
                //Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

                //assign variables off of the JSON
                $email = $data["email"];
                $password = $data["password"];

                //Create usable JSON for the rest of the functions
                $validUserJSON = [
                        "email" => $email,
                        "password" => $password
                ];

        } catch (JsonException $error){
                //on an error send back response to client with error
                sendErrorResponse(415, false, $error);
        }

// 2) Check if the data is valid to be used 

        //check if the $validUserJSON variable has data in it 
        if ($validUserJSON){
                //feed them into the validate data function
                $cleanJSON = validateData($validUserJSON);
        }
        //if the array is empty send back an error to catch on front 
        else{
                sendErrorResponse(422, false, "Empty JSON array");
        }
        
// 3) Attempt to make DB request using PDO 

        //Attempt to make PDO request with clean JSON
        if ($cleanJSON){
                //feed the clean array into the PDOmethod
                $successDB = attemptLogIn($pdo, $cleanJSON);
        } else {
        //if function found RegEx errors Send back error 
                sendErrorResponse(422, false, "Invalid Data Sent");
        }

// 4) Prepare server response + get session token 

        //if the DB function returned the values
        if ($successDB){
                 //set up the session variables that we will be using 
                $_SESSION["logged_in"] = true;
                $_SESSION["firstname"] = $successDB["firstname"];
                $_SESSION["type"] = $successDB["type"];
                $_SESSION["userID"] = $successDB["id"];
                $_SESSION["linkedAccount"] = $successDB["linkedID"];


                serverReturn();
        }
        //send back error response for the front end to catch
        else{
                sendErrorResponse(412, false, "Empty DataBase");
        }


/*
============================================================================================================
        FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/

//function for checking data validity 
function validateData($validUserJSON){

        //Define the regular expressions
        $emailRegex = '/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.(com|edu|org)$/';
        $passwordRegex = '/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#_+-])[A-Za-z\d@$!%*?&#_+-]{8,}$/';

        //check the email
        if (preg_match($emailRegex, $validUserJSON["email"]) === 0) {
                //returns false to break out of function
                return false;
        }

        //check the password
        if (preg_match($passwordRegex, $validUserJSON["password"]) === 0) {
                //returns false to break out of function
                return false;   
        }

        //set up return for clean values
        $cleanJSON = [
                "email" => $validUserJSON["email"],
                "password" => $validUserJSON["password"]
        ];

        //return the clean JSON
        return $cleanJSON;
}

//function for checking if user exists
function attemptLogIn($pdo, $cleanJSON){
        //prepare SQL to grab everything where email matches
        $stmt = $pdo->prepare("SELECT * FROM users WHERE email = ?");
        //execute the PDO request
        $stmt->execute([$cleanJSON["email"]]);
        //Get the result as an associative array and store it in a variable
        $dbresponse = $stmt->fetch(PDO::FETCH_ASSOC);

        //check if the database responded with something + check if password hash matches the hash on the database
        if ($dbresponse && password_verify($cleanJSON["password"], $dbresponse["password"])){
                //the database responded and its valid return the data from DB
                return $dbresponse;
        }
        else{
                return false;
        }
}

//function to handle successfull returning data to client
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