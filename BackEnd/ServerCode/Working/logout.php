<?php

//we need to set the rules for the cookie we are sending back before we send it back
require_once "/var/www/private/cookieManager.php";
// Start the existing PHP session.
session_start();

// Clear all session variables.
$_SESSION = [];

// Destroy the server-side session.
session_destroy();

//we need to have a return because if not the apiHandler will throw an issue
$return = [
    "status" => true,
    "message" => "User Was Logged Out"
];

echo json_encode($return);
exit();

?>