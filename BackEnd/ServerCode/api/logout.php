<?php

// Start the existing PHP session.
session_start();

// Clear all session variables.
$_SESSION = [];

// Destroy the server-side session.
session_destroy();

//we need to have a return because if not the apiHandler will throw an issue
$return = [
    "status" => "success",
    "message" => "required messege"
];

echo json_encode($return);
exit();

?>