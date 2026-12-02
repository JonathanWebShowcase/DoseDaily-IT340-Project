<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the php to read and process the request
- Author: Jonathan Rodriguez
============================================================================================================
*/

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

//1) check if the request type is GET
        if($_SERVER["REQUEST_METHOD"] !== "GET") {
                //405 says you made the connectiopn but you are using the wrong HTTP method
                sendErrorResponse(405, false, "incorrect Request Type");
        }

//2) Send error if no session exists 
        if(!isset($_SESSION["logged_in"])){
                //set proper response code for unauthorized user
                sendErrorResponse(401, false, "No User Found With This Session");
        }

//3) Assign Values to Variables we will be using 
        //remmber GET is send via URL parameters
        $medID = (int) $_GET['medID'];
        $userID = $_SESSION['userID'];
        $linkedAccount = $_SESSION['linkedAccount'];


//4) Try catch to look for matching data from the DB
        try {
        //1) write SQL to grab everything from the medication row 
        //where ID is found AND the userID OR linkedAccount matches 
                $sql = "SELECT *
                        FROM medication
                        WHERE id = :medID
                        AND (userID = :userID OR userID = :linkedAccount)";
                                
        //2) prepare the SQL before binding arguments 
                $stmt = $pdo->prepare($sql);

        //3) Bind arguments to feed into request
                $stmt->execute([
                        ':medID' => $medID,
                        ':userID' => $userID,
                        ':linkedAccount' => $linkedAccount
                ]);

        //4) Actually make the request 
                $medication = $stmt->fetch(PDO::FETCH_ASSOC);

        //5) check for error from DB if $medication is empty
                if (!$medication) {
                        sendErrorResponse(412, false, "Medication not found");
                }

        //6) Return medication information and exit script
                http_response_code(200);
                echo json_encode([
                        "status" => true,
                        "medication" => $medication
                ]);
                exit;

        } catch (PDOException $e) {
                sendErrorResponse(480, false, "Try Catch Failed ");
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


?>