<?
//Tells PHP this will be a script expecting JSON instead of the default HTML
header("content-Type: application/json");

//require the database connection
require_once "/var/www/private/connection.php";

//Grab the raw data from the request body

//this is the giant JSON that will be sent back when the user either logs in or creates a new account for client cache 
$cacheStructure = [
    "user" => [],
    "medication" => [
        "monday" => [],
        "tuesday" => [],
        "wednesday" => [],
        "thursday" => [],
        "friday" => [],
        "saturday" => [],
        "sunday" => [],
    ]
];

//create Class to make objectsthat hold all the medication infromation
class medicationModel 
{
    public function __construct(
        public string $name,
        public string $frequency,
        public string $time,
        public int $adherance
    ) {}
}

//1) Grb session token data or generate a new token 

    //run SQL query based on email 


$casheResponse["user"]["email"] = $dbresponse["email"];


return $cacheStructure;
?>