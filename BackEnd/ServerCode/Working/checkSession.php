<?php


//we need to set the rules for the cookie we are sending back before we send it back
require_once "/var/www/private/cookieManager.php";
//Tells php to start using sessions 
session_start();

//check if GET is used at the HTTP request method
if($_SERVER["REQUEST_METHOD"] === "GET") {

//1) Check if the user has a valid session on server
        if(isset($_SESSION["logged_in"])){

            $returnJSON = [
                "firstname" => $_SESSION["firstname"],
                "type" => $_SESSION["type"],
                "userID"  => $_SESSION["userID"]
            ];
//2) If there is a session return the proper JSON of user data
            //send data back and exit
            echo json_encode($returnJSON);
            exit;   
        }
//3) If there is no session return a error code
        else{
            //set proper response code for unauthorized user
            http_response_code(401);
            //set up return json
            $return = [
                "status" => false,
                "message" => "No User Found With This Session"
            ];
            //send it back and exit
            echo json_encode($return);
            exit;  

        }

    }

?>