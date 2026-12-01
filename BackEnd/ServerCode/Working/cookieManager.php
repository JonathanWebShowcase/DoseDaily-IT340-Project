<?php
/* 
--------------------------COOKIE LIFETIME NOTES -----------------------------

        - Cookies are one half of a session and PHP will compare the cookie
    to the server side session and if they match the $_SESSION variables will work
        
        - We need to use Zero Trust here by having the cookie we give to the client expire 
    Every so often.

        - Also certain libraries like the PermanentCookieJar one im using in the front end 
    wont record cookies to the disk storage unless they have an explicit lifetime on them

        -We include this file on anything that sends the initial cookie like Login.php
-----------------------------------------------------------------------------
*/

//1) set up lifetime number 5 minutes or 300 seconds
        $lifetime = 60 * 5;

//2) We need to set up the proper parameters for the cookie we are sending back to the client 
        session_set_cookie_params([
            "lifetime" => $lifetime,
            "path" => '/',
            'secure' => false,
            "httponly" => true,
            "samesite" => "Lax"
        ]);

?>