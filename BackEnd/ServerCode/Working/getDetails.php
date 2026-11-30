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

    //if not POST send back error
    if($_SERVER["REQUEST_METHOD"] !== "GET") {
            //405 says you made the connectiopn but you are using the wrong HTTP method
            sendErrorResponse(405, false, "incorrect Request Type");
    }

    //Send error if no session exists 
    if(!isset($_SESSION["logged_in"])){
            //set proper response code for unauthorized user
            sendErrorResponse(401, false, "No User Found With This Session");
        }

/*
============================================================================================================
        
            PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic

============================================================================================================
*/


//1) Assign Values to Variables we will be using 
        $medID = (int) $_GET['medID'];
        $userID = $_SESSION['userID'];

//3) 
        try {
            //SQL to grab everything from the medication row where ID is found AND the userID matches 
            $sql = "SELECT *
                    FROM medication
                    WHERE id = :medID AND userID = :userID";
            
            //prepare the SQL
            $stmt = $pdo->prepare($sql);

            //Prepare arguments to be fed 
            $stmt->execute([
                ':medID' => $medID,
                ':userID' => $userID
            ]);

            //Actually make the request 
            $medication = $stmt->fetch(PDO::FETCH_ASSOC);

            //check for error from DB if $medication is empty
            if (!$medication) {
                sendErrorResponse(421, false, "Medication not found");
            }

            //Return medication information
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