<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the php to read and process the request
- Author: Jonathan Rodriguez
============================================================================================================
*/

//require the database connection
        require_once "/var/www/private/connection.php";

//Tell PHP to start looking at session data 
        session_start();

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic

============================================================================================================
*/

//1) Make sure the user is logged in send error if not
        if (!isset($_SESSION['userID'])) {
                sendErrorResponse(401, false, "No User Found With This Session");
        }

//2) Use userID session to get all the data we need from the DB 
        $userID = $_SESSION['userID'];

//3) Set up complicated SQL for grabing from two different tables
        /* 
        --------------------------SQL NOTES -----------------------------

        - this SQL is more complicated since we want to join information from two tables into one request 

        - (SELECT) - This portion says that we are selecting these 7 columns, 
                all 6 from medication and only 1 from the doseTracker

        - (FROM and JOIN) - FROM tells SQL to get the data from medication as the primary table
                        - JOIN tellsSQL to bind the SQL table to the medications table 
        
        - (ON medication.id = doseTracker.medID) - tells database how to match the rows 
                the primary key should match to foreign key that points to it 
        
        - (WHERE) - medication.UserID = :userId - tells SQL to only return the data so it returns only data 
                that matches the specific user

        - (ORDER BY) - sorts the rows in this order 

        -----------------------------------------------------------------------------
        */

//4) Write out SQL 
        $sql = "SELECT
        medication.id,
        medication.name,
        medication.icon,
        medication.day,
        medication.time,
        medication.frequency,
        doseTracker.taken
        FROM medication
        JOIN doseTracker
        ON medication.id = doseTracker.medID
        WHERE medication.userID = :userID
        ORDER BY medication.id, medication.day, medication.time";

//5) Bind SQL to PDO 
        $stmt = $pdo->prepare($sql);

//6) Bind the parameters and execute the PDO request
        $stmt->bindParam(":userID", $userID, PDO::PARAM_INT);
        $stmt->execute();

//4) Store results in a variable
        //PDO::FETCH_ASSOC tells php to store what it gets in a associative array 
        //perfect for our JSON needs 
        $results = $stmt->fetchAll(PDO::FETCH_ASSOC);

//5) Send user back array
        $returnJSON = [
                "success" => true,
                "date" => date('N'),
                "medications" => $results
        ];

        echo json_encode($returnJSON);
        exit();
        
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