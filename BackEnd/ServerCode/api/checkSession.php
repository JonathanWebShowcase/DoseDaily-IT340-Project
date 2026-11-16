<?php

session_start();

if($_SERVER["REQUEST_METHOD"] === "GET") {
    if(isset($_SESSION["logged_in"])){

        $returnJSON = [
            "sessionStat" => "working",
            "firstname" => $_SESSION["firstname"]
        ];

        //send data back and exit
        echo json_encode($returnJSON);
        exit;   
    }else{
        http_response_code(401);
    }

}

?>