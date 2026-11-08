<?
//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//require the database connection
require_once "/var/www/private/connection.php";

//Grab the raw data from the request body
$rawInput = file_get_contents('php://input');

//1st get the submitted JSON with the token stored on the client 

/*
    EXAMPLE INPUT

    {
        "token" => x,
        "name" => y,
        "userID" => z (this will bethe primary key used to identify user on session table)
    }

*/

        //turn the data into a PHP array
        try{
                //Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

                //assign variables off of the JSON
                $token = $data["token"];
                $userID = $data["userID"];

                //run function that calls database
                checkDBSession($token, $userID);
        } catch (JsonException $error){
                //on an error give bad request code
                http_response_code(400);

                //build out the bad response json
                $badRequest = [
                        "message" => $error
                ];

                //send back error JSON
                echo json_encode($badRequest);
                exit;
        }


        //function to check the DB token table
        function checkDBSession($token, $userID){
            //prepare the SQL
            $stmt = $pdo->prepare("SELECT * FROM tokens WHERE userID = ?");
            //execute the SQL to the database using the email variable 
            $stmt->execute([$email]);
            //Get the result as an associative array and store it in a variable
            $dbTokenResponse = $stmt->fetch(PDO::FETCH_ASSOC);

            if($userID === $dbTokenResponse){
                //if the user has a valid id
                return true;
            }
            else{
                //call the file to make the user log in again
                http_response_()
            }


        }




?>