<?php

//set up lifetime number 5 minutes or 300 seconds
$lifetime = 60 * 5;

//We need to set up the proper parameters for the cookie we are sending back to the client 
session_set_cookie_params([
    "lifetime" => $lifetime,
    "path" => '/',
    'secure' => false,
    "httponly" => true,
    "samesite" => "Lax"
]);

?>