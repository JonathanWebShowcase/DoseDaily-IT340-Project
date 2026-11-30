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

import customJava.UIhandler;
import customJava.httpHandler;

public class LoginActivity extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

//1) Initialize the variables for XML widgets
        View mainView;
        httpHandler apiCall;
        View loadingSpinner;
        EditText et1;
        EditText et2;
        TextView errorMessage;
        String errorText;


//2) Call onCreate in Android LifeCycle it runs when app is first accessed by the client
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
        //Assign references to the XML widgets
                et1 = findViewById(R.id.emailInput);
                et2 = findViewById(R.id.passInput);
                errorMessage = findViewById(R.id.errorTextView);

                apiCall = new httpHandler(this);

                mainView = findViewById(R.id.main);

                //Get reference to the spinner container
                loadingSpinner = findViewById(R.id.loadingOverlay);
        }
/*
==============================================================================================
                            EVENT PROCESSING
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */

//A) Login Button Pressed
            public void loginAttemptPage(View view){
            //1) grab the actual string values from the widgets that client inputed
                    String emailInput = et1.getText().toString().trim();
                    String passwordInput = et2.getText().toString().trim();

            //2) Assign Regular Expressions
                    String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|edu|org)$";
                    //Password Regular Expression (minimum of 1 Upper, 1 Lower, 1 Symbol, 1 Number)
                    String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

            //3) check if email passes
                    if (Pattern.matches(emailRegex, emailInput) == false){
                        //Prepare error
                        errorText = "Invalid Email Input\nPlease enter a valid email ending in .com, .edu, or .org";
                        //set the text view to the error
                        errorMessage.setText(errorText);
                        //exit the code
                        return;
                    }

            //4) check if password passes
                    if (Pattern.matches(passwordRegex, passwordInput) == false){
                        //Prepare error
                        errorText = "Password Input Must Have\n-------------------\n \n1 Symbol \n1 Uppercase \n1 Lowercase \n1 Number \n8 Characters Long";
                        //set the text view to the error
                        errorMessage.setText(errorText);
                        //exit the code
                        return;
                    }
            //5) Call the API caller with valid data to send to the server
                //On success move user to the correct homescreen
                    loginAPIcaller(emailInput, passwordInput);
            }

/*
==============================================================================================
                            FUNCTIONS USED
                    - All Core functions go that aid the processes above
==============================================================================================
 */

//1) Method To Log The User In And call the MoveActivities Method
        public void loginAPIcaller(String emailInput, String passwordInput){
    //1) make new variable for API class I made and initialize JSON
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

    //2) populate JSON (JAVA demands try catch for everything because compiled)
            try {
                userInfo.put("email", emailInput);
                userInfo.put("password", passwordInput);
            } catch (JSONException error){
                error.printStackTrace();
            }

            UIhandler.showSpinner(loadingSpinner);

    //3) make the HTTP request to the server
            apiCall.makeServerCall("login.php", "POST", userInfo, new httpHandler.ApiResponseHandler() {
                        @Override
                        public void onSuccess(JSONObject response) {;
                                UIhandler.hideSpinner(loadingSpinner);
                        //Call function to move user to the right homepage
                                moveActivities(response);
                        }
                        @Override
                        public void onError(int errorCode, String error) {
                        //Set error text
                                errorMessage.setText("Invalid User");
                        //Hide the spinning wheel
                                UIhandler.hideSpinner(loadingSpinner);
                                UIhandler.logError("LoginActivity", "LoginAPICaller", errorCode, error);
                        }
                    }
            );
        }




//2) Method to move user to the right activity
        public void moveActivities(JSONObject response){

                        /*
                            EXPECTED INPUT
                            {
                                "firstname" => y,
                                "userID" = z,
                                "type" => a
                            }
                         */
        //1) Grab the type of account from the JSON
                String type = response.optString("type");

        //2) If account type is Patient
                if(type.equals("patient")){
                //1) make the intent to move to the patient home activity
                        Intent patientLogin = new Intent(
                                LoginActivity.this,
                                HomePatient.class
                        );

                //2) We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                        patientLogin.setFlags(
                                //sets this the HomePatient as the new root of the tasks
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        //clears the previous stack so users cant go back
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                //3) Actually moves the user
                        startActivity(patientLogin);
                }

        //3) If account type is Caregiver
                if(type.equals("caregiver")){
                //1) make the intent to move to the patient home activity
                        Intent caregiverLogin = new Intent(
                                LoginActivity.this,
                                HomeCaregiver.class
                        );

                //2) We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                        caregiverLogin.setFlags(
                                //sets this the caregiver Page as the new root of the tasks
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        //clears the previous stack so users cant go back
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );
                //3) Actually moves the user
                        startActivity(caregiverLogin);
                }
        }

}