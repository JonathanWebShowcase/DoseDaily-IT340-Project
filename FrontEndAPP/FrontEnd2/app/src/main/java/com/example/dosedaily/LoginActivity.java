package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

import customJava.httpHandler;

public class LoginActivity extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

    //Build in Android LifeCycle method thats called when app is first accessed by the client
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et1 = findViewById(R.id.emailInput);
        et2 = findViewById(R.id.passInput);
        errorMessage = findViewById(R.id.errorTextView);
    }

    //Grab references to the Edit Text widgets of the login page
        EditText et1;
        EditText et2;
        TextView errorMessage;
        String errorText;



/*
==============================================================================================
                            PROCESSING AREA
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */




//1) Login Button will grab the input and check for validity
        public void loginAttemptPage(View view){

            //grab the actual string values from the widgets that client inputed
            String emailInput = et1.getText().toString().trim();
            String passwordInput = et2.getText().toString().trim();

            //Email Regular Expression (an @ symbol and must have .com|.edu|.org)
            String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|edu|org)$";
            //Password Regular Expression (minimum of 1 Upper, 1 Lower, 1 Symbol, 1 Number)
            String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

            //check if email matches
            if (Pattern.matches(emailRegex, emailInput) == false){
                //Prepare error
                errorText = "Invalid Email Input\nPlease enter a valid email ending in .com, .edu, or .org";
                //set the text view to the error
                errorMessage.setText(errorText);
                //exit the code
                return;
            }

            //check if password matches
            if (Pattern.matches(passwordRegex, passwordInput) == false){
                //Prepare error
                errorText = "Password Input Must Have\n-------------------\n \n1 Symbol \n1 Uppercase \n1 Lowercase \n1 Number \n8 Characters Long";
                //set the text view to the error
                errorMessage.setText(errorText);
                //exit the code
                return;
            }
//2) Call the API caller with valid data to send to the server
            loginAPIcaller(emailInput, passwordInput);
//3 Within the loginAPICaller there will be moveActivities which is the helper method that handles the moving of the user
        }



    /*
==============================================================================================
                            METHODS USED
                    - All Core functions go that aid the processes above
==============================================================================================
 */



//Method to move user to the right activity
    public void moveActivities(JSONObject response){

        /*
            EXPECTED INPUT
            {
                "firstname" => y,
                "userID" = z,
                "type" => a
            }
         */
        //Grab the data from the JSON
        String type = response.optString("type");
        //decide which activity to load
        if(type.equals("patient")){
            //make the intent to move to the patient home activity
            Intent patientLogin = new Intent(
                    LoginActivity.this,
                    HomePatient.class
            );

            //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
            patientLogin.setFlags(
                    //sets this the HomePatient as the new root of the tasks
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    //clears the previous stack so users cant go back
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            //actually calls the thing
            startActivity(patientLogin);
        }
        if(type.equals("caregiver")){
            //make the intent to move to the patient home activity
            Intent caregiverLogin = new Intent(
                    LoginActivity.this,
                    HomeCaregiver.class
            );

            //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
            caregiverLogin.setFlags(
                    //sets this the caregiver Page as the new root of the tasks
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    //clears the previous stack so users cant go back
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(caregiverLogin);
        }
    }

//Method To Log The User In And call the MoveActivities Method
    public void loginAPIcaller(String emailInput, String passwordInput){
        //make new variable for API class I made
        httpHandler apiCall = new httpHandler(this);

        //build out JSON with the request
        JSONObject userInfo = new JSONObject();
            /*
                EXPECTED OUTPUT
                {
                    "email" => x,
                    "password" => y
                }

                EXPECTED INPUT
                {
                    "token" => a,
                    "firstname" => b,
                    "userID" => c,
                    "type" => d
                }
             */

        //populate JSON (JAVA demands try catch for everything because compiled)
        try {
            userInfo.put("email", emailInput);
            userInfo.put("password", passwordInput);
        } catch (JSONException error){
            error.printStackTrace();
        }


        //make the call
        apiCall.makeServerCall("login.php", "POST", userInfo, new httpHandler.ApiResponseHandler() {
                    //4) Call the method that moves users based on what kind of account
                    @Override
                    public void onSuccess(JSONObject response) {
                        //feed in the response from the server to the moveActivities method
                        System.out.println("=============SUCCESS - LoginActivity =================");
                        System.out.println("SUCCESS RESPONSE: " + response);
                        //Move the user to the proper activity
                        moveActivities(response);
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        errorMessage.setText("Invalid User");
                        System.out.println("=============ERROR - LoginActivity =================");
                        System.out.println("API ERROR: " + error);

                    }

                }
        );
    }
}