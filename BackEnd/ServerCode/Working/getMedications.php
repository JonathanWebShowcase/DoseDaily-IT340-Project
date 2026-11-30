<?php

//require the database connection
        require_once "/var/www/private/connection.php";

//Tell PHP to start looking at session data 
        session_start();

//1) Make sure the user is logged in send error if not
        if (!isset($_SESSION['userID'])) {
                http_response_code(401);
                echo json_encode([
                    "success" => false,
                    "message" => "User not logged in"
                ]);
                exit;
        }

//3) Use userID session to get all the data we need from the DB 
        $userID = $_SESSION['userID'];

        // Retrieve the user's medications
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

        $stmt = $pdo->prepare($sql);
        $stmt->bindParam(":userID", $userID, PDO::PARAM_INT);
        $stmt->execute();

//4) Store results in a variable
        //PDO::FETCH_ASSOC tells php to store what it gets in a associative array 
        //perfect for our JSON needs 
        $results = $stmt->fetchAll(PDO::FETCH_ASSOC);

//5) Send user bback array
        $returnJSON = [
            "success" => true,
            "date" => date('N'),
            "medications" => $results
        ];

        echo json_encode($returnJSON);
        exit();

?>