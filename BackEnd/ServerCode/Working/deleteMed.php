
<?php
/*
============================================================================================================
        HEADER SECTION

- Set up settings important for the PHP script
============================================================================================================
*/

//Disable PCRE JIT
ini_set('pcre.jit', '0');

//Set JSON response header
header("Content-Type: application/json");

//Require database connection
require_once "/var/www/private/connection.php";

//Grab raw JSON input
$rawInput = file_get_contents('php://input');

//Set cookie rules
require_once "/var/www/private/cookieManager.php";

//Start session
session_start();

/*
============================================================================================================
        PROCESSING SECTION
============================================================================================================
*/

//1) Validate request type
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
        sendErrorResponse(405, false, "Incorrect Request Type");
}

//2) Validate session
if (!isset($_SESSION["logged_in"]) || !isset($_SESSION["userID"])) {
        sendErrorResponse(401, false, "Invalid Session");
}

//3) Decode JSON
try {
$data = json_decode($rawInput, true, 512, JSON_THROW_ON_ERROR);

} catch (JsonException $error) {
sendErrorResponse(415, false, "Invalid JSON");
}

//4) Validate that medID exists
if (
!isset($data["medID"]) ||
!is_int($data["medID"]) ||
$data["medID"] <= 0
) {
sendErrorResponse(422, false, "Invalid Medication ID");
}

$medID = $data["medID"];


//5) Delete medication and associated records
try {

//Start transaction
$pdo->beginTransaction();

/*
        Delete associated dose records first.

        This assumes your dose table references medication.id
        through a medicationID column.

        Change the column name if your actual schema differs.
*/
$sql = "DELETE FROM dose
        WHERE medID = :medID
        AND medID IN (
                SELECT id
                FROM medication
                WHERE id = :medID
                AND userID = :userID
        )";

$stmt = $pdo->prepare($sql);

$stmt->execute([
':medID' => $medID,
':userID' => $_SESSION["userID"]
]);


//Delete medication belonging to logged-in user
$sql = "DELETE FROM medication
        WHERE id = :medID
        AND userID = :userID";

$stmt = $pdo->prepare($sql);

$stmt->execute([
        ':medID' => $medID,
        ':userID' => $_SESSION["userID"]
]);


//Check whether a medication was actually deleted
if ($stmt->rowCount() === 0) {
        $pdo->rollBack();
        sendErrorResponse(404, false, "Medication not found");
}

//Commit transaction
$pdo->commit();

//Return success
serverReturn();

} catch (Throwable $error) {

//Rollback if transaction is still active
if ($pdo->inTransaction()) {
        $pdo->rollBack();
}

//Log actual error
error_log($error->getMessage());

//Return error
sendErrorResponse(500, false, "Unable to delete medication");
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


//Function for sending successful response
function serverReturn() {

http_response_code(200);

$goodResponse = [
        "status" => true,
        "message" => "Medication successfully deleted"
];

echo json_encode($goodResponse);
exit;
}

?>
