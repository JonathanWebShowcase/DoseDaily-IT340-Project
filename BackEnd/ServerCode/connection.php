<?php 
    //Define the database connection variables
    $host = "192.168.62.20";
    $db = "pill_tracker";
    $user = "labadminx";
    $pass = "qwerty";


    $dsn = "mysql:host=$host;dbname=$db;";
    try {
        $pdo = new PDO($dsn, $user, $pass);

    } catch (\PDOException $e) {
        throw new \PDOException($e->getMessage(), (int)$e->getCode());
        //Log the error from the DB to the error log
        error_log("SQL Error: " . $e->getMessage());
        }
    /* this is a comment */
?>