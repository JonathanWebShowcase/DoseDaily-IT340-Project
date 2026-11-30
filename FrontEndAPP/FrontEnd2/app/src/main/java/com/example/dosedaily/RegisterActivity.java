package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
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
import customJava.UIhandler;

public class RegisterActivity extends AppCompatActivity {

/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

//1) Initialize Variables to hold XML widgets
        View mainView;
        httpHandler apiCall;
        View loadingSpinner;

        Spinner typeSpinner;

        EditText firstNameBox;
        EditText lastNameBox;
        EditText emailBox;
        EditText passWordBox;
        EditText confPassBox;

        //create all the variables for the text views here
        TextView firstNameMessBox;
        TextView lastNameMessBox;
        TextView emailMessBox;
        TextView passMessBox;
        TextView passConfMessBox;
        TextView finalMessageBox;

        //Empty String to fill stuff
        String errorMessage;
        String typeInput;



//2) Call OnCreate a Build In Android Lifecycle method that runs when the app is first booted on clients phone
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            WindowCompat.enableEdgeToEdge(getWindow());
            setContentView(R.layout.activity_register);
            /*
                USED TO FIX THE KEYBOARD ISSUE

                before the edge-edge tells android to render android elements like keyboard OVER the app

                we used built in WindowInsetsListener that tells the XML to calculate the height of the kayboard and move the XML on top of it
                it takes the height of the keyboard and automatically sets it as bottom padding effectivley moving it up above the kayboard

             */
            ScrollView scrollView = findViewById(R.id.scrollView);
            ViewCompat.setOnApplyWindowInsetsListener(scrollView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

                int bottomPadding = Math.max(imeInsets.bottom, systemBars.bottom);

                v.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        bottomPadding
                );

                return insets;
            });
        //Assing XML inputs
            //Assign reference to the root of the XML
            mainView = findViewById(R.id.main);
            apiCall = new httpHandler(this);

            //Assign the Spinner
            loadingSpinner = findViewById(R.id.loadingOverlay);

        //Assign the INPUT XML references
            firstNameBox = findViewById(R.id.firstNameInput);
            lastNameBox = findViewById(R.id.lastNameInput);
            emailBox = findViewById(R.id.emailInput);
            passWordBox = findViewById(R.id.passInput);
            confPassBox = findViewById(R.id.passConfInput);

        //Assign the OUTPUT XML references
            firstNameMessBox = findViewById(R.id.firstNameConfMess);
            lastNameMessBox = findViewById(R.id.lastNameConfMess);
            emailMessBox = findViewById(R.id.emailConfMess);
            passMessBox = findViewById(R.id.passwordMess);
            passConfMessBox = findViewById(R.id.passwordConfMess);
            finalMessageBox = findViewById(R.id.bigErrorMessage);

        //Assign Spinner XML reference
            typeSpinner = findViewById(R.id.userTypeSpinner);
        //we need to call the method for changing data here
            chooseType();
        }

/*
==============================================================================================
                            EVENT PROCESSING
        - Handles Major Events of the script and calls helper functions below
==============================================================================================
 */

//A) Register Button clicked
        public void registerClicked(View view) {
        //1) Get all the User Input Submited
                String firstNameInput = firstNameBox.getText().toString().trim();
                String lastNameInput = lastNameBox.getText().toString().trim();
                String emailInput = emailBox.getText().toString().trim();
                String passInput = passWordBox.getText().toString().trim();
                String confirmPassInput = confPassBox.getText().toString().trim();

        //2) Validate Data using regular expressions
                boolean dataIsValid = validateInput(firstNameInput, lastNameInput, emailInput, passInput, confirmPassInput);

        //3) When data is valid make HTTP request
                if (dataIsValid){
                    //On success and ending this method it means all the things are now working and you try to make the call
                    registerAPIcaller(firstNameInput, lastNameInput, emailInput, passInput, typeInput);
                }
                else{
                    return;
                }
        }

        
/*
==============================================================================================
                            FUNCTIONS  USED
            -   All Helper functions go that aid the events above
==============================================================================================
 */

//1) Method that controls the spinner and which option the user chose
        public void chooseType(){
                //tell java to listen to the OnItemSelectedListener for the spinner which only runs when the item inside the spinner has been changed
                //The AdapterView is a built in thing within java for android that gives us methods we need to make things happen. By using new we are creating an instance of this without needing a variable of it
                typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        //AdapterView<?> decides which of the items was selected
                        //position will hold the array value of the item selected

                        if(position == 0){
                            typeInput = "patient";
                        } else if (position == 1) {
                            typeInput = "caregiver";
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        //This is what is called when theres nothing changed in the spinner
                        typeInput = "patient";
                    }
                });
        }

//2) Method that handles moving the user from activity
        public void moveActivities(JSONObject response){

            /*
                Expected response SAME FOR REGISTER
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
                        RegisterActivity.this,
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
                        RegisterActivity.this,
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

//3) Validate User input
        public boolean validateInput(String firstName, String lastName, String email, String password, String confPass){
        //1) Initialize RegEx used
                String nameRegex = "^[A-Za-z]+$";
                //Email Regular Expression (an @ symbol and must have .com|.edu|.org)
                String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|edu|org)$";
                //Password Regular Expression (minimum of 1 Upper, 1 Lower, 1 Symbol, 1 Number)
                String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        //2) check if first name is valid
                if (Pattern.matches(nameRegex, firstName) == false) {
                    //Prepare error
                    errorMessage = "Invalid First Name \nNo Numbers \nNo Symbols";
                    //set the text view to the error
                    firstNameMessBox.setText(errorMessage);
                    //exit the code
                    return false;
                }
                else {
                    firstNameMessBox.setText("");
                }

        //3) check if last name is valid
                if (Pattern.matches(nameRegex, lastName) == false) {
                    //Prepare error
                    errorMessage = "Invalid Last Name \nNo Numbers \nNo Symbols";
                    //set the text view to the error
                    lastNameMessBox.setText(errorMessage);
                    //exit the code
                    return false;
                }
                else {
                    lastNameMessBox.setText("");
                }

        //4) check if email is valid
                if (Pattern.matches(emailRegex, email) == false) {
                    //Prepare error
                    errorMessage = "Invalid Email Input\nPlease enter a valid email ending in .com, .edu, or .org";
                    //set the text view to the error
                    emailMessBox.setText(errorMessage);
                    //exit the code
                    return false;
                }
                else {
                    emailMessBox.setText("");
                }

        //5) check if password is valid
                if (Pattern.matches(passwordRegex, password) == false) {
                    //Prepare error
                    errorMessage = "Password Input Must Have\n-------------------\n \n1 Symbol \n From - @$!%*?& \n1 Uppercase \n1 Lowercase \n1 Number \n8 Characters Long";
                    //set the text view to the error
                    passMessBox.setText(errorMessage);
                    //exit the code
                    return false;
                }
                else {
                    passMessBox.setText("");
                }

                //check if confirm password matches the original password ( we need to use ! because .equals will return true and trigger the condition)
                if (!confPass.equals(password)) {
                    //Prepare error
                    errorMessage = "Password Do Not Match";
                    //set the text view to the error
                    passConfMessBox.setText(errorMessage);
                    //exit the code
                    return false;
                }
                else {
                    passConfMessBox.setText("");
                }

        //6) return true if all tests passed
                return true;
        }

//4) Funcction for making HTTP request to the server  method to make API call
        public void registerAPIcaller(String firstNameInput, String lastNameInput, String emailInput, String passInput, String typeInput){
        //show spinning wheel
                UIhandler.showSpinner(loadingSpinner);

        //1) Initialize the apiHandler and JSON
                httpHandler apiCall = new httpHandler(this);

                //Initialize JSON with the request
                JSONObject userInfo = new JSONObject();

        //2) populate JSON (JAVA demands try catch for everything because compiled)
                try {
                    userInfo.put("firstname", firstNameInput);
                    userInfo.put("lastname", lastNameInput);
                    userInfo.put("email", emailInput);
                    userInfo.put("password", passInput);
                    userInfo.put("type", typeInput);
                } catch (JSONException error){
                    error.printStackTrace();
                }


        //3) make the server request and handle the response
                apiCall.makeServerCall("register.php", "POST", userInfo, new httpHandler.ApiResponseHandler() {
                            @Override
                            public void onSuccess(JSONObject response) {
                            //Hide spinner
                                    UIhandler.hideSpinner(loadingSpinner);
        //4) Move User to the home page on successfull login
                                    moveActivities(response);
                            }
                            @Override
                            public void onError(int errorCode, String error) {
                            //hide spinner
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) clear out errors initially
                                    emailMessBox.setText("");
                                    finalMessageBox.setText("");

                            //2) if the error is 409 meaning the email already exists give a proper response ot the user
                                    if (errorCode == 409){
                                        emailMessBox.setText("Email Already In Use");
                                    } else{
                                        UIhandler.logError("RegisterActivity.Java", "registerAPIcaller", errorCode, error);
                                    }
                            }
                        }
                );
        }
}


