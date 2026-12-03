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
                        "name" => x,
                        "time" => c
                        "days" => g 
                        "icon" => z
        }

============================================================================================================
*/

//1) if not POST send back error
        if ($_SERVER["REQUEST_METHOD"] !== "POST") {
                //405 says you made the connection but you are using the wrong HTTP method
                sendErrorResponse(405, false, "incorrect Request Type");
        }

//2) Validate that the session does exist 
        if (!isset($_SESSION["logged_in"])) {
                sendErrorResponse(401, false, "Invalid Session");
        }

//3) Validate JSON
        try {
        //1) Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

        //2) assign variables off of the JSON
                $name = $data["name"];
                $time = $data["time"];
                $day = $data["day"];
                $icon = $data["icon"];
                $medID = $data["medID"];

        //3) Create usable JSON for the rest of the functions
                $validUserJSON = [
                "name" => $name,
                "time" => $time,
                "day" => $day,
                "icon" => $icon,
                "medID" => $medID
                ];
        } catch (JsonException $error) {
                //on an error send back response to client with error
                sendErrorResponse(415, false, "Invalid JSON");
        }

//4) Validate Data using validateData()
        if (validateData($validUserJSON) == false) {
                sendErrorResponse(422, false, "Invalid Data Sent");
        }

//5) Update Medication
        try {
        //1) Prepare SQL for inserting medication
                $sql = "UPDATE medication
                        SET 
                                name = :name,
                                day = :day,
                                time = :time,
                                icon = :icon
                        WHERE id = :id AND userID = :userID";

        //2) Prepare the statment with PDO 
                $stmt = $pdo->prepare($sql);

        //3) Bind Arguments to the prepared SQL
                $stmt->execute([
                        ':userID' => $_SESSION["userID"],
                        ':name'   => $validUserJSON["name"],
                        ':day'    => $validUserJSON["day"],
                        ':time'   => $validUserJSON["time"],
                        ':icon'   => $validUserJSON["icon"],
                        ':id'     => $validUserJSON["medID"]
                ]);

                if ($stmt->rowCount() === 0) {
                        sendErrorResponse(404, false, "Medication not found or no changes made");
                }

serverReturn();

        //4) Send back good response to the server 
                        serverReturn();
        } 
        
//6) Handle Transaction error
        catch (Throwable $error) {
        //1) Log the actual error
                error_log($error->getMessage());
        //2) send the client an error response 
                sendErrorResponse(500, false, "Unable to save medication");
        }

/*
============================================================================================================
                FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/
//function for sending back error data based on response code 
function sendErrorResponse($statusCode, $status, $data){
//1) set the HTTP code
        http_response_code($statusCode);
//2) set the return message
        $responseJSON = [
                "status" => $status,
                "message" => $data
        ];
//3) send back the response and exit the server
        echo json_encode($responseJSON);
        exit;
}

//function for validating data send to the servers
function validateData($validUserJSON){

        if (!isset($validUserJSON["medID"]) || !is_int($validUserJSON["medID"]) || $validUserJSON["medID"] <= 0) {
                return false;
        }

        if (
                !isset($validUserJSON["name"]) ||
                !is_string($validUserJSON["name"]) ||
                trim($validUserJSON["name"]) === ""
        ) {
                return false;
        }

        if (
                !isset($validUserJSON["day"]) ||
                !is_int($validUserJSON["day"]) ||
                $validUserJSON["day"] < 1 ||
                $validUserJSON["day"] > 7
        ) {
                return false;
        }

        if (
                !isset($validUserJSON["time"]) ||
                !is_string($validUserJSON["time"]) ||
                !preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d$/', $validUserJSON["time"])
        ) {
                return false;
        }

        if (!isset($validUserJSON["icon"]) || !is_string($validUserJSON["icon"]) || trim($validUserJSON["icon"]) === "") {
                return false;
        }

        return true;
}

//Function to send working response 
function serverReturn(){
//1) establish proper http code
        http_response_code(200);

//2) build out template for proper response
        $goodResponse = [
                "status" => true,
                "message" => "no errors",
        ];

//3) send out data and exit
        echo json_encode($goodResponse);
        exit;
}
