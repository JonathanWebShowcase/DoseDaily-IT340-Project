package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.net.CookieHandler;
import java.net.CookieManager;

import customJava.httpHandler;

public class userPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_user_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Assign refernce to the spinning wheel here
        loadingSpinner = findViewById(R.id.loadingOverlay);
    }

    //Initialize the loading Spinner variable
    View loadingSpinner;

//If user tries to link an account to theirs
    public void moveToLinkAccount(View view){
        //initiate intent
        Intent moveToLinkAccountIntent = new Intent(
                userPage.this,
                LinkAccount.class
        );
        //actually move to activity
        startActivity(moveToLinkAccountIntent);
    }

//IF user tries to log out call this method
    //method that will initiate the log out process
    public void logUserOut(View view){
        //set the spinner to visible
        loadingSpinner.setVisibility(View.VISIBLE);

        //create an object of the API handler class we made
        httpHandler apiCall = new httpHandler(this);

        //make the call
        apiCall.makeServerCall("logout.php", "GET",null, new httpHandler.ApiResponseHandler() {
                    // 4) Call the method that moves users based on what kind of account
                    @Override
                    public void onSuccess(JSONObject response) {
                        loadingSpinner.setVisibility(View.GONE);
                        System.out.println("=============SUCCESS - userPage LogOUT=================");
                        System.out.println("LOGOUT RESPONSE: " + response);
                        //clear the cookies from the CookieJar
                        apiCall.clearCookies();
                        //Call the method that moves user back to the Home page
                        cleanLogout();
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        loadingSpinner.setVisibility(View.GONE);
                        System.out.println("=============ERROR - userPage LogOUT=================");
                        System.out.println("LOGOUT ERROR CODE: " + errorCode);
                        System.out.println("LOGOUT ERROR MESSAGE: " + error);
                    }

                }
        );

    }

    //method to clear cookies and move users
    public void cleanLogout(){
    //clear the cookies on the front end
        System.out.println("CLEAN LOGOUT: METHOD STARTED");
    //move user to the entry page

        //initialize the Intent
        Intent entryIntent = new Intent(
                userPage.this,
                MainActivity.class);
        //Set up the flags to make the home the new root of the stack
        entryIntent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(entryIntent);

    }

}