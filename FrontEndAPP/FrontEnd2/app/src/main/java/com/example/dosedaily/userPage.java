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
import customJava.UIhandler;


public class userPage extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

        View loadingSpinner;
        httpHandler apiCall;
        View mainView;

/*
==============================================================================================
                            EVENT PROCESSING
        - Handles Major Events of the script and calls helper functions below
==============================================================================================
 */

//A) OnCreate Event
        @Override
        protected void onCreate(Bundle savedInstanceState) {
        //1) Required XML binding
                super.onCreate(savedInstanceState);
                WindowCompat.enableEdgeToEdge(getWindow());
                setContentView(R.layout.activity_user_page);
                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        //2) Assign refernce to the spinning wheel here
                loadingSpinner = findViewById(R.id.loadingOverlay);
                apiCall = new httpHandler(this);
        }


//B) If user tries to link an account to theirs
        public void moveToLinkAccount(View view){
        //1) initiate intent
                Intent moveToLinkAccountIntent = new Intent(
                        userPage.this,
                        LinkAccount.class
                );
        //2) actually move to activity
                startActivity(moveToLinkAccountIntent);
        }

//C) user clicks the logout button
        public void logUserOut(View view){
        //1) set the spinner to visible
                UIhandler.showSpinner(loadingSpinner);

        //2) make the server request to log out
                apiCall.makeServerCall("logout.php", "GET",null, new httpHandler.ApiResponseHandler() {
                            @Override
                            public void onSuccess(JSONObject response) {
                            //1) Hide the spinner
                                    UIhandler.hideSpinner(loadingSpinner);
                            //2) log user out with cleanLogout()
                                    cleanLogout();
                            }
                            @Override
                            public void onError(int errorCode, String error) {
                            //1) Hide the spinner
                                    UIhandler.hideSpinner(loadingSpinner);
                            //2) Log the error that occurs to the system
                                    UIhandler.logError("MainActivity.java", "OnCreate", errorCode, error);
                            //3) Display Error messege to the client
                                    UIhandler.showError(mainView, "Error Logging Out");
                            }
                        }
                );
        }

/*
==============================================================================================
                            FUNCTIONS  USED
            -   All Helper functions go that aid the events above
==============================================================================================
 */

        //method to clear cookies and move users
        public void cleanLogout(){
        //1) initialize the Intent
                Intent entryIntent = new Intent(
                        userPage.this,
                        MainActivity.class);
        //2) Set up the flags to make the home the new root of the stack
                entryIntent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

        //3) Clear the client cookies
                apiCall.clearCookies();

        //4) Move user to the homepage
                startActivity(entryIntent);
        }

}