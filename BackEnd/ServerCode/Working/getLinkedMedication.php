
<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the php to read and process the request
- Author: Jonathan Rodriguez
============================================================================================================
*/

//Require database connection
require_once "/var/www/private/connection.php";

//Start session
session_start();

//Set JSON response header
header("Content-Type: application/json");

/*
============================================================================================================
        
        PROCCESSING SECTION

- "mainframe" handles the core logic of the script
- will call all the designated functions at the bottom to support the core logic

============================================================================================================
*/

//1) if not POST send back error
    if($_SERVER["REQUEST_METHOD"] !== "GET") {
            //405 says you made the connectiopn but you are using the wrong HTTP method
            sendErrorResponse(405, false, "incorrect Request Type");
    }


//2) Make sure the user is logged in
    if (!isset($_SESSION["logged_in"])) {
        sendErrorResponse(401, false, "No User Found With This Session");
    }

//3) Make sure the logged-in account is a caregiver
    if (!isset($_SESSION['type']) || $_SESSION['type'] !== "caregiver") {
        sendErrorResponse(403, false, "Caregiver Access Only");
    }

//4) Make sure caregiver has a linked patient
    if (!isset($_SESSION['linkedAccount']) || $_SESSION['linkedAccount'] == 0) {
        //NOT AN ERROR JUST NO ACCOUNT LINKED
        serverReturn(215, true, "No Linked Patient Found");
    }

//5) Store linked patient's ID and create variable to hold data
    $linkedAccount = $_SESSION['linkedAccount'];

    error_log("LINKED ACCOUNT: " . var_export($linkedAccount, true));

//6) Retrieve medication information and dose tracking status
    try {
        $medications = getLinkedMeds($pdo, $linkedAccount);

        if (!empty($medications)) {
            http_response_code(200);
            echo json_encode([
                "status" => true,
                "date" => date('N'),
                "medications" => $medications
            ]);

        exit;
        } else {
            //NOT ERROR JUST NO MEDICATIONS
            serverReturn(217, true, "No Linked Medications Found");
        }
    } catch (PDOException $e) {
        error_log("DB Error in getLinkedMeds: " . $e->getMessage());
        sendErrorResponse(500, false, "Database error: " . $e->getMessage());
    }
/*
============================================================================================================
        FUNCTIONS
============================================================================================================
*/

//Function for sending error responses
function sendErrorResponse($statusCode, $status, $data) {

    http_response_code($statusCode);

    $responseJSON = [
        "status" => $status,
        "message" => $data
    ];

    echo json_encode($responseJSON);
    exit;
}

//Function for sending successfull returns to the client 
function serverReturn($statusCode, $status, $data) {

    http_response_code($statusCode);

    $responseJSON = [
        "status" => $status,
        "message" => $data
    ];

    echo json_encode($responseJSON);
    exit;
}

//Function for requesting data from the server
function getLinkedMeds($pdo, $linkedAccount){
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

    $stmt->bindParam(":userID", $linkedAccount, PDO::PARAM_INT);

    $stmt->execute();

    $medications = $stmt->fetchAll(PDO::FETCH_ASSOC);

    return $medications;
}

?>