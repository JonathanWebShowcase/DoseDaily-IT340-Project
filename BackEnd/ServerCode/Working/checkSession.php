<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the php to read and process the request
- Author: Jonathan Rodriguez
============================================================================================================
*/

//we need to set the rules for the cookie we are sending back before we send it back
require_once "/var/www/private/cookieManager.php";

//Tells php to start using sessions 
session_start();

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic

============================================================================================================
*/

//1) check if GET is used at the HTTP request method
        if($_SERVER["REQUEST_METHOD"] !== "GET") {
                //405 says you made the connection but you are using the wrong HTTP method
                sendErrorResponse(405, false, "incorrect Request Type");
        }

//2) Check if the user has a valid session on server
        if(isset($_SESSION["logged_in"])){
        //1) prepare proper response JSON
                $returnJSON = [
                    "firstname" => $_SESSION["firstname"],
                    "type" => $_SESSION["type"],
                    "userID"  => $_SESSION["userID"]
                ];

        //2) send back JSON to client and exit
                echo json_encode($returnJSON);
                exit;   
        }
//3) If there is no session return a error code
        else{
            sendErrorResponse(401, false, "No User Found With This Session");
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

?>