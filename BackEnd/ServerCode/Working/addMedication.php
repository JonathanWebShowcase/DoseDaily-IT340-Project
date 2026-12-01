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
			"frequency" => y,
			"times" => [x,y,z]
			"days" => [a,b,c], 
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
                $frequency = $data["frequency"];
                $times = $data["times"];
                $days = $data["days"];
                $icon = $data["icon"];

        //3) Create usable JSON for the rest of the functions
                $validUserJSON = [
                    "name" => $name,
                    "frequency" => $frequency,
                    "times" => $times,
                    "days" => $days,
                    "icon" => $icon
                ];
        } catch (JsonException $error) {
                //on an error send back response to client with error
                sendErrorResponse(415, false, $error);
        }

//4) Validate Data using validateData()
        if (validateData($validUserJSON) == false) {
                sendErrorResponse(422, false, "Invalid Data Sent");
        }

//5) Loop Through frequency and add a medication for each 
    /* 
    --------------------------PDO TRANSACTION NOTES -----------------------------
    
            - A PDO method we can use to do a bundle or requests and if ANY of them fail
                this will throw an error. 
            - If it fails with any errors we can use rollBack() to undo the changes we made 
            - If it succedes with no errors it will commit the changes to the DB 
    -----------------------------------------------------------------------------
    */

        try {
        //1) tell PDO to begin the transaction
                $pdo->beginTransaction();

        //2)Nested Loop - loop through the sent JSON for every day of the week to add medication

                foreach ($validUserJSON["days"] as $day) {

        //3) Nested Loop - on every day of the week go through every dose recorded
                    foreach ($validUserJSON["times"] as $time) {

        //4) check if insert Medication failed using insertMedication()
                        if (!insertMedication($pdo, $validUserJSON, $day, $time)) {
                        //Set error messege for the try catch to record to log
                            throw new Exception("Medication insertion failed");
                        }
                    }
                }

        //5) If All insertions success commit them all to the DB 
                $pdo->commit();

        //6) Send back good response to the server 
                serverReturn();
        } 
        
//6) Handle Transaction error
        catch (Throwable $error) {
        //1) Log the actual error
            error_log("Medication Insert Error: " . $error->getMessage());

        //2) Log where the error occurred
            error_log("File: " . $error->getFile());
            error_log("Line: " . $error->getLine());

        //3) Undo database changes
            if ($pdo->inTransaction()) {
                $pdo->rollBack();
            }
        //4) send the client an error response 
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
    //1) Validate that the name is acceptable
        if (
        //check if empty
            !isset($validUserJSON["name"]) ||
        //check if string
            !is_string($validUserJSON["name"]) ||
        //check if only whitespace
            trim($validUserJSON["name"]) === ""
        )
        {
            return false;
        }

    //2) validate the frequency time being sent to see if we can use it 
        if (
        //check if empty
            !isset($validUserJSON["frequency"]) ||
        // check if INT
            !is_int($validUserJSON["frequency"]) ||
        // check that its a valid value
            $validUserJSON["frequency"] < 1
        ) {
            return false;
        }

    //3) validate the time(s)
        if (
        // check if empty
            !isset($validUserJSON["times"]) ||
        // check if ARRAY
            !is_array($validUserJSON["times"]) ||
        //check if the count matches the amount of times listen in frequency
            count($validUserJSON["times"]) !== $validUserJSON["frequency"]
        )
        {
            return false;
        }

    //4) Go through every time send in from array
        foreach ($validUserJSON["times"] as $time) {
            if (
            //check if a valid string 
                !is_string($time) ||
            //check if it matches expected format with RegEx
                !preg_match('/^(?:[01]\d|2[0-3]):[0-5]\d$/', $time)
            ) 
            {
                return false;
            }
        }

    //5) Validate days array
        if (
        // check if set 
            !isset($validUserJSON["days"]) ||
        //check if its an array
            !is_array($validUserJSON["days"]) ||
        
            empty($validUserJSON["days"])
        ) {

            return false;
        }

    //6) Go through every day send in from array
        foreach ($validUserJSON["days"] as $day) {
            if (
            // check if INT
                !is_int($day) ||
            //check if its lower than 1 (monday)
                $day < 1 ||
            //check if its higher than 7 (sunday)
                $day > 7)
            {
                return false;
            }
        }

    //7) ensures there are no duplicate days 
        if (
        //get count of items 
            count($validUserJSON["days"]) !==
        //count how many unique values are in the data 
            count(array_unique($validUserJSON["days"]))) {
        //if the amount of days mismatch with amount of unique details will return false
            return false;
        }

    //8) Data valid all tests passed return true
        return true;
}

//function to add medication and its dose tracker record within nested loop
    function insertMedication($pdo, $JSON, $day, $time){


//------FIRST INSERT INTO MEDICATIONS ------


    //1) Prepare SQL for inserting medication
            $sql = "INSERT INTO medication
                (userID, name, frequency, day, `time`, icon)
                VALUES (:userID, :name, :frequency, :day, :time, :icon)";

    //2) Prepare the statment with PDO 
            $stmt = $pdo->prepare($sql);

    //3) Bind Arguments to the prepared SQL
            $result = $stmt->execute([
                ':userID'    => $_SESSION["userID"],
                ':name'      => $JSON["name"],
                ':frequency' => $JSON["frequency"],
                ':day'       => $day,
                ':time'      => $time,
                ':icon'      => $JSON["icon"]
            ]);

    //4) Check and see if there was an error inserting the medication
            if (!$result) {
                return false;
            }


//------SECOND INSERT INTO doseTracker ------


    //1) Retrieve the newly generated medication row ID
            $medID = $pdo->lastInsertId();

    //2) Write SQL for inserting previous medication into doseTracker
            $sql = "INSERT INTO doseTracker
                (userID, medID, `time`, taken, notification)
                VALUES (:userID, :medID, :time, :taken, :notification)";

    //3) Prepare SQL before binding arguments
            $stmt = $pdo->prepare($sql);

    //4) Bind arguments to the doseTable
            $result = $stmt->execute([
                ':userID'       => $_SESSION["userID"],
                ':medID'        => $medID,
                ':time'         => $time,
                //These two will default to this until changed by other features of the app
                ':taken'        => 0,
                ':notification' => 0
            ]);

    //6) Return result
            return $result;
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
