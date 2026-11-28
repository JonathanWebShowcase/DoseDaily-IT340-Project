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
        "name" => x,
        "frequency" => y,
        "times" => [x,y,z]
        }

============================================================================================================
*/

//1) Validate that the session does exist 
        if(isset($_SESSION["logged_in"])){
            $sessionValid = true;
        }
        else{
            sendErrorResponse(401, false, "Invalid Session");
        }

//2) Validate JSON
        try{
                //Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

                //assign variables off of the JSON
                $name = $data["name"];
                $frequency = $data["frequency"];
                $times = $data["times"];

                //Create usable JSON for the rest of the functions
                $validUserJSON = [
                        "name" => $name,
                        "frequency" => $frequency,
                        "times" => $times
                ];

        } catch (JsonException $error){
                //on an error send back response to client with error
                sendErrorResponse(415, false, $error);
        }

//3) Validate Data
        if(validateData($validUserJSON) == false){
            sendErrorResponse(422, false, "Invalid Data Sent");
        }

//4) Loop Through frequency and add a medicationfor each 
        try {
            // Start transaction
            $pdo->beginTransaction();

            // Initialize counter
            $i = 0;

            // Loop through medication times
            while($i < $validUserJSON["frequency"]) {

            if(!insertMedication($pdo, $validUserJSON, $i)){
                throw new Exception("Medication insertion failed");
            }
                // Update counter
                $i++;
            }

            // All insertions succeeded
            $pdo->commit();

//5) Send back proper response 
            serverReturn(); 

       } catch (Throwable $error) {

            // Log the actual error
            error_log("Medication Insert Error: " . $error->getMessage());

            // Log where the error occurred
            error_log("File: " . $error->getFile());
            error_log("Line: " . $error->getLine());

            // Undo database changes
            if($pdo->inTransaction()) {
                $pdo->rollBack();
            }

            sendErrorResponse(500, false, "Unable to save medication");

        }

/*
============================================================================================================
        FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/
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

//function to test for regular expression
function validateData($validUserJSON){
        //Validate that the name is acceptable
        if(!isset($validUserJSON["name"]) ||
            !is_string($validUserJSON["name"]) ||
            trim($validUserJSON["name"]) === "") {

            return false;
        }

        //validate the frequency time being sent to see if we can use it 
        if(!isset($validUserJSON["frequency"]) || 
            !is_int($validUserJSON["frequency"]) ||
            $validUserJSON["frequency"] < 1) {

            return false;
        }

        if(!isset($validUserJSON["times"]) ||
            !is_array($validUserJSON["times"]) ||
            count($validUserJSON["times"]) !== $validUserJSON["frequency"]) {
            return false;
        }

        foreach($validUserJSON["times"] as $time){
            if(!is_string($time) ||
            !preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d$/', $time)) {

                return false;
            }
        }

        //return the clean JSON
        return true;
}

//function to add info to the database 
function insertMedication($pdo, $JSON, $i){
    //Write out the SQL
    $sql = "INSERT INTO medication (userID, name, frequency, `time`) 
            VALUES (:userID, :name, :frequency, :time)";
    //Prepare the SQL
    $stmt = $pdo->prepare($sql);
    //Execute the SQL
    $result = $stmt->execute([
        ':userID'    => $_SESSION["userID"],
        ':name'      => $JSON["name"],
        ':frequency' => $JSON["frequency"],
        ':time'      => $JSON["times"][$i]
    ]);
    
    //we cant send an error from here because it will break if trying to insert multiple so just return the response 
    return $result;
}

//Function to send working response 
function serverReturn(){
         //establish proper http code
        http_response_code(200);

        //build out template for proper response
        $goodResponse = [
                "status" => true,
                "message" => "no errors",
        ];

        //send out data and exit
        echo json_encode($goodResponse);
        exit;
}


?>