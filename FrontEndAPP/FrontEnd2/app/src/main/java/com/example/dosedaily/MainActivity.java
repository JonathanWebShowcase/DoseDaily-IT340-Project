package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import customJava.httpHandler;
import customJava.UIhandler;

public class MainActivity extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */
        httpHandler apiCall;
        View loadingSpinner;
        View mainView;

/*
==============================================================================================
                            EVENT PROCESSING
        - Handles Major Events of the script and calls helper functions below
==============================================================================================
 */


//A) - call the onCreate method to initialize app
        @Override
        protected void onCreate(Bundle savedInstanceState) {
                super.onCreate(savedInstanceState);
                WindowCompat.enableEdgeToEdge(getWindow());
                setContentView(R.layout.activity_main);
                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        //1) Assign Major XML widget referenes
                //Spinning wheel
                loadingSpinner = findViewById(R.id.loadingOverlay);
                //Assign reference to the root of the XML
                mainView = findViewById(R.id.main);
                apiCall = new httpHandler(this);

        //2) Set the loading bar to visible at first using custom class
                UIhandler.showSpinner(loadingSpinner);

        //3) make the call
                apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
                        @Override
                        public void onSuccess(JSONObject response) {
                        //1) hide the spinner
                                UIhandler.hideSpinner(loadingSpinner);
                        //2) Call funtion to move user based on account type
                                loggedUserMove(response);
                        }
                        @Override
                        public void onError(int errorCode, String error) {
                        //2) Hide the spinner
                                UIhandler.hideSpinner(loadingSpinner);
                        //3) Log the error
                                UIhandler.logError("MainActivity.java", "OnCreate", errorCode, error);
                        }
                    }
            );
        }

//B) - Push Login Button
        public void openLogin(View view){
        //1) Create the intent for moving onto the login Activity
                Intent loginIntent = new Intent(
                        MainActivity.this,
                        LoginActivity.class
                );
        //2) Move the user to login page
                startActivity(loginIntent);
        }

//B) Push Register Button
        public void openRegister(View view){
        //1) initiate intent for moving to register activity
                Intent registerIntent = new Intent(
                        MainActivity.this,
                        RegisterActivity.class
                );
        //2) actually perform the moving using the intent
                startActivity(registerIntent);
        }

/*
==============================================================================================
                            FUNCTIONS  USED
            -   All Helper functions go that aid the events above
==============================================================================================
 */

//1) Function to move user when logged in
        public void loggedUserMove(JSONObject response){
        //1) Grab the data from the JSON
                String type = response.optString("type");

        //2 Set up intent for patient account
                //this is the intent for moving onto the login Activity
                Intent patientHomePage = new Intent(
                    MainActivity.this,
                        HomePatient.class
                );

                //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                patientHomePage.setFlags(
                        //sets this the HomePatient as the new root of the tasks
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                        //clears the previous stack so users cant go back
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

        //3) Set up intent for the caregiver account
                Intent caregiverHomePage = new Intent(
                        MainActivity.this,
                        HomeCaregiver.class
                );

                //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                caregiverHomePage.setFlags(
                        //sets this the HomePatient as the new root of the tasks
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                        //clears the previous stack so users cant go back
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

        //4) Decide where client should go
                if (type.equals("patient")){
                    startActivity(patientHomePage);
                };

                if (type.equals("caregiver")){
                    startActivity(caregiverHomePage);
                };
        }
}