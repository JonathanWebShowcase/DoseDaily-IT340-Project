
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

//initiate the session from php side
session_start();

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic

============================================================================================================
*/
//1) Check if the request type is valid 
    if($_SERVER["REQUEST_METHOD"] !== "POST") {
            //405 says you made the connectiopn but you are using the wrong HTTP method
            sendErrorResponse(405, false, "incorrect Request Type");
    }
//2) Check if the session is valid 
    if(!isset($_SESSION["userID"])) {
        sendErrorResponse(401, false, "Invalid Session");
    }

//3) Check if the JSON is valid 

    //turn the data into a PHP array
    try{
    //1) decode JSON and check if error
            $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

    //2) assign variables off of the JSON
            $medID = $data["medID"];   

    } catch (JsonException $error){
    //3) on an error send back response to client with error
            sendErrorResponse(415, false, $error);
    }

//3) Validate medicationID
    //check if INT, and check if its within valid range 
    if(!is_int($medID) || $medID < 1) {
        sendErrorResponse(422, false, "Invalid Medication ID");
    }   


//4) Update doseTracker
    try {
    //1) set up SQL for updating the table
        $sql = "UPDATE doseTracker
                SET taken = 1
                WHERE medID = :medID
                AND userID = :userID
                AND taken = 0";
    
    //2) PHP PDO prepares the statement
        $stmt = $pdo->prepare($sql);

    //3) bind arguments to pass to the PDO
        $stmt->execute([
            ":medID" => $medID,
            ":userID" => $_SESSION["userID"]
        ]);

    //4) Check whether a record was updated
        if($stmt->rowCount() === 0) {
            sendErrorResponse(412, false, "Medication not found or already taken" );
        }

    //5) Return success
        http_response_code(200);

        echo json_encode([
            "success" => true,
            "message" => "Medication marked as taken"
        ]);

        exit;

    } catch(Throwable $error) {
        error_log("Medication Update Error: " . $error->getMessage());

        sendErrorResponse(500, false, "Unable to update medication" );
    }

/*
============================================================================================================
        FUNCTIONS FOR SCRIPT

- Set up helper functions to be reused within code for important tasks 
============================================================================================================
*/

//Function for sending errors to the user 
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
