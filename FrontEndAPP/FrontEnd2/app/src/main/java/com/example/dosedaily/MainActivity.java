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

public class MainActivity extends AppCompatActivity {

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
// 1) Make a GET request to the server to check if the users session is valid while the app is first loading

        //Assign a reference to the spinner on the XML
        View loadingSpinner = findViewById(R.id.loadingOverlay);

        //create the object
        httpHandler apiCall = new httpHandler(this);

        //Set the loading bar to visible at first
        loadingSpinner.setVisibility(View.VISIBLE);
        //make the call
        apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
                    @Override
                    public void onSuccess(JSONObject response) {
                        loadingSpinner.setVisibility(View.GONE);
                        System.out.println("=============SUCCESS - MainActivity OnCreate CheckSession=================");
                        System.out.println("SUCCESS RESPONSE: " + response);
                        //move user to their corresponding stuff by feeding in the proper server response
                        loggedUserMove(response);
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        loadingSpinner.setVisibility(View.GONE);
                        System.out.println("=============ERROR - MainActivity OnCreate CheckSession=================");
                        System.out.println("API ERROR CODE: " + errorCode);
                        System.out.println("API ERROR: " + error);

                        if (errorCode == 401){
                            //keep user here as they arnt authenticated
                        }
                    }

                }
        );
    }


// NON LOGGED IN
    //Method that moves user to the Login Activity (bundle of XML and JAVA)
    public void openLogin(View view){

        //this is the intent for moving onto the login Activity
        Intent loginIntent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        startActivity(loginIntent);

    }

    //Method that moves user to the Register Activity
    public void openRegister(View view){

        //initiate intent for moving to register activity
        Intent registerIntent = new Intent(
                MainActivity.this,
                RegisterActivity.class
        );

        //actually perform the moving using the intent
        startActivity(registerIntent);
    }

//LOGGED IN USERS - move to HomePage
    public void loggedUserMove(JSONObject response){
    //Grab the data from the JSON
        String type = response.optString("type");

    //Set up intents for the method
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

        //this is the intent for moving onto the login Activity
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

    //Decide where client should go
        //moves to patient homepage
        if (type.equals("patient")){
            startActivity(patientHomePage);
        };
        //moves to caregier homepage
        if (type.equals("caregiver")){
            startActivity(caregiverHomePage);
        };
    }

}