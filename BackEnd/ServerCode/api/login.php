<?php
ini_set('pcre.jit', '0');

//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//require the database connection
require_once "/var/www/private/connection.php";

//Grab the raw data from the request body
$rawInput = file_get_contents('php://input');

//initiate the session from php side
session_start();

//if not POST
if($_SERVER["REQUEST_METHOD"] !== "POST") {
    //405 says you made the connectiopn but you are using the wrong HTTP method
        http_response_code(405);
}
elseif($_SERVER["REQUEST_METHOD"] === "POST") {

/*
        EXPECTED INPUT 
        {
        "email" => x,
        "password" => y
        }

        EXPECTED OUTPUT
        {
        "token" => a,
        "firstname" => b,
        "userID" => c,
        "type" => d
        }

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
                //on an error give bad request code
                http_response_code(452);

                //build out the bad response json
                $badRequest = [
                        "message" => $error
                ];

                //send back error JSON
                echo json_encode($badRequest);
                exit;
        }

}
// 2) Check if the data is valid to be used 

        //check if the $properUserJSOn variable has data in it 
        if ($validUserJSON){
                //feed them into the validate data function
                $cleanJSON = validateData($validUserJSON);
        }
        
// 3) Attempt to make DB request using PDO 

        //Attempt to make PDO request with clean JSON
        if ($cleanJSON){
                //feed the clean array into the PDOmethod
                $successDB = attemptLogIn($pdo, $cleanJSON);

                //set up the session variables that we will be using 
                $_SESSION["logged_in"] = true;
                $_SESSION["firstname"] = $successDB["firstname"];
        } else {
                $successDB = false;
        }

// 4) Prepare server response + get session token 

        //if the DB function returned the values
        if ($successDB){
                serverReturn($successDB);
        }
        else{
             //create an error response for the front end to catch
                http_response_code(412);

                //build out template for bad response
                $badRequest = [
                        "message" => "nothing from DB"
                ];

                //send data back and exit
                echo json_encode($badRequest);
                exit;   
        }


/*
--------------------------FUNCTIONS FOR THIS SCRIPT ----------------------------------------------------------------------------
*/

//function for checking data validity 
function validateData($validUserJSON){

        //Define the regular expressions
        $emailRegex = '/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.(com|edu|org)$/';
        $passwordRegex = '/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#_+-])[A-Za-z\d@$!%*?&#_+-]{8,}$/';

        //check the email
        if (preg_match($emailRegex, $validUserJSON["email"]) === 0) {
                //will send back code 406 for invalid data
                http_response_code(406);
                echo json_encode([
                        'success' => false,
                        'message' => "Invalid Email Input\nPlease enter a valid email ending in .com, .edu, or .org"
                ]);
                exit;
        }

        //check the password
        if (preg_match($passwordRegex, $validUserJSON["password"]) === 0) {
                //will send back code 406 for invalid data
                http_response_code(406);
                echo json_encode([
                        'success' => false,
                        'message' => "InvalidPassword"
                ]);
                exit;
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

        //check if the database responded with something 
        //ALSO check if password hash matches the hash on the database
        if ($dbresponse && password_verify($cleanJSON["password"], $dbresponse["password"])){
                //the database responded and its valid return the data from DB
                return $dbresponse;
        }
}

//function to handle returning data to client + getting token
function serverReturn($dbresponse){
        //if the data exists
        if($dbresponse){

                //establish proper http code
                http_response_code(200);

                //get Session Token
                $sessionToken = 123;

                //$sessionToken = require createToken.php

                //build out template for proper response
                $goodResponse = [
                        "token" => $sessionToken,
                        "userID" => $dbresponse["id"],
                        "name" => $_SESSION["firstname"],
                        "type" => $dbresponse["type"]
                ];

                //send out data and exit
                echo json_encode($goodResponse);
                exit;
        }else {
                //create an error response for the front end to catch
                http_response_code(414);

                //build out template for bad response
                $badRequest = [
                        "message" => "nothing from DB"
                ];

                //send data back and exit
                echo json_encode($badRequest);
                exit;
        }
}

?>