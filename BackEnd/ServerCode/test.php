<?php
//This is a test to make sure we can get the  app talking to the server

//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//Variable to hold the JSON
$responsePA = [
        "status" => "success user found",
        "type" => "patient",
        "message" => 1921231111112
];
$responseCA = [
        "status" => "success user found",
        "type" => "caregiver",
        "message" => 4214123132131
];
$responseFALSE = [
        "status" => "failed to find user",
        "type" => "null",
        "message" => 0
];

//Look for POST
if($_SERVER['REQUEST_METHOD'] == 'POST'){
        //Grab the raw data
        $rawInput = file_get_contents('php://input');
        //turn it into a PHP array
        try{
                //Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

                //Check for patient
                if($data['username'] == "edwin" && $data["password"] == "qwerty"){
                //give the success code
                http_response_code(200);
                echo json_encode($responsePA);
                exit;
                }

                //Check for caregiver
                elseif ($data["username"] == "dennis" && $data["password"] == "qwerty"){
                        http_response_code(200);
                        echo json_encode($responseCA);
                        exit;
                }
                //give the succedd code
        } catch (JsonException $error){
                //on an error give bad request code
                http_response_code(400);
                //send back error JSON
                echo json_encode($responseFALSE);
                exit;
        }
}
?>