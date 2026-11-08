<?
//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//require the database connection
require_once "/var/www/private/connection.php";

//Grab the raw data from the request body
$rawInput = file_get_contents('php://input');

//if not POST
if($_SERVER["REQUEST_METHOD"] !== "POST") {
    //405 says you made the connectiopn but you are using the wrong HTTP method
        http_response_code(405);
}
elseif($_SERVER["REQUEST_METHOD"] === "POST") {

/*
        EXPECTED INPUT 

        {
        "email" => x,
        "password" => y
        }


*/

// 1) Check if the raw data is acceptable JSON 

        //turn the data into a PHP array
        try{
                //Check if something is wrong
                $data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

                //assign variables off of the JSON
                $email = $data["email"];
                $password = $data["password"];

                //call function to log user in 
                logUserIn($email, $password);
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
// 2) Take the data and make SQL request 

        //FIRST check if there a user in the database with the username



//function for logging user in 
function logUserIn($email, $password){
        //Prepare SQL to grab everything from the user where email matches
        $stmt = $pdo->prepare("SELECT * FROM users WHERE email = ?");
        //execute the SQL to the database using the email variable 
        $stmt->execute([$email]);
        //Get the result as an associative array and store it in a variable
        $dbresponse = $stmt->fetch(PDO::FETCH_ASSOC)

        //SECOND check if this user matches the password provided 

        //here we check that db responded with something and use password verify to compare the hashes 
        if($dbresponse && password_verify($password, $dbresponse["password"])){
                //generate Session token
                
                //Call method that creates giant return JSON
                $cacheDataToSend = require buildCache.php;
        }
        else{
                //create an error response for the front end to catch
                http_response_code(400);
                //exit the file
                exit;
        }
}

}
?>