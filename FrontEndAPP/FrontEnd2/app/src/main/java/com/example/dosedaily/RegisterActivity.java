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

public class RegisterActivity extends AppCompatActivity {

/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

    //Build In Android Lifecycle method that runs when the app is first booted on clients phone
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
        //we need to initialize the method for changing data
        chooseType();
    }

//Create Variable for Spinner Widget for deciding patient or caregiver
Spinner typeSpinner;

//create variables for all the edit texts here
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


/*
==============================================================================================
                            PROCESSING AREA
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */


//1) Grab inputs and sanitize the data
        public void registerClicked(View view) {
            //Get data
            String firstNameInput = firstNameBox.getText().toString().trim();
            String lastNameInput = lastNameBox.getText().toString().trim();
            String emailInput = emailBox.getText().toString().trim();
            String passInput = passWordBox.getText().toString().trim();
            String confirmPassInput = confPassBox.getText().toString().trim();

            //Name regular expression
            String nameRegex = "^[A-Za-z]+$";
            //Email Regular Expression (an @ symbol and must have .com|.edu|.org)
            String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|edu|org)$";
            //Password Regular Expression (minimum of 1 Upper, 1 Lower, 1 Symbol, 1 Number)
            String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

            //check if first name is valid
            if (Pattern.matches(nameRegex, firstNameInput) == false) {
                //Prepare error
                errorMessage = "Invalid First Name \nNo Numbers \nNo Symbols";
                //set the text view to the error
                firstNameMessBox.setText(errorMessage);
                //exit the code
                return;
            }
            else {
                firstNameMessBox.setText("");
            }

            //check if last name is valid
            if (Pattern.matches(nameRegex, lastNameInput) == false) {
                //Prepare error
                errorMessage = "Invalid Last Name \nNo Numbers \nNo Symbols";
                //set the text view to the error
                lastNameMessBox.setText(errorMessage);
                //exit the code
                return;
            }
            else {
                lastNameMessBox.setText("");
            }

            //check if email is valid
            if (Pattern.matches(emailRegex, emailInput) == false) {
                //Prepare error
                errorMessage = "Invalid Email Input\nPlease enter a valid email ending in .com, .edu, or .org";
                //set the text view to the error
                emailMessBox.setText(errorMessage);
                //exit the code
                return;
            }
            else {
                emailMessBox.setText("");
            }

            //check if password is valid
            if (Pattern.matches(passwordRegex, passInput) == false) {
                //Prepare error
                errorMessage = "Password Input Must Have\n-------------------\n \n1 Symbol \n From - @$!%*?& \n1 Uppercase \n1 Lowercase \n1 Number \n8 Characters Long";
                //set the text view to the error
                passMessBox.setText(errorMessage);
                //exit the code
                return;
            }
            else {
                passMessBox.setText("");
            }

            //check if confirm password matches the original password ( we need to use ! because .equals will return true and trigger the condition)
            if (!confirmPassInput.equals(passInput)) {
                //Prepare error
                errorMessage = "Password Do Not Match";
                //set the text view to the error
                passConfMessBox.setText(errorMessage);
                //exit the code
                return;
            }
            else {
                passConfMessBox.setText("");
            }
            //On success and ending this method it means all the things are now working and you try to make the call
            registerAPIcaller(firstNameInput, lastNameInput, emailInput, passInput, typeInput);

    }

//2) Call method to make API call
        public void registerAPIcaller(String firstNameInput, String lastNameInput, String emailInput, String passInput, String typeInput){
            //make new variable for API class I made
            httpHandler apiCall = new httpHandler(this);

            //build out JSON with the request
            JSONObject userInfo = new JSONObject();
        /*
            EXPECTED OUTPUT
            {
                "firstname" => a,
                "lastname" => b,
                "email" => c,
                "password" => d
                "type" => e
            }

            EXPECTED INPUT
            {
                "firstname" => b,
                "userID" => c,
                "type" => d
            }
         */
            //populate JSON (JAVA demands try catch for everything because compiled)
            try {
                userInfo.put("firstname", firstNameInput);
                userInfo.put("lastname", lastNameInput);
                userInfo.put("email", emailInput);
                userInfo.put("password", passInput);
                userInfo.put("type", typeInput);
            } catch (JSONException error){
                error.printStackTrace();
            }


            //make the call
            apiCall.makeServerCall("register.php", "POST", userInfo, new httpHandler.ApiResponseHandler() {
                        // 4) Call the method that moves users based on what kind of account
                        @Override
                        public void onSuccess(JSONObject response) {
                            System.out.println("=============SUCCESS - RegisterActivity =================");
                            System.out.println("SUCCESS RESPONSE: " + response);
// 3) Move User to the home page
                            moveActivities(response);
                        }
                        @Override
                        public void onError(int errorCode, String error) {
                            //clear out errors initially
                            emailMessBox.setText("");
                            finalMessageBox.setText("");

                            //if the error is 409 meaning the email already exists give a proper response ot the user
                            if (errorCode == 409){
                                emailMessBox.setText("Email Already In Use");
                            } else{
                                //on all other errors print to the system
                                finalMessageBox.setText("Error Creating Account");
                                System.out.println("=============ERROR - RegisterActivity =================");
                                System.out.println("API ERROR: " + error);
                            }

                        }

                    }
            );
        }


        
/*
==============================================================================================
                            METHODS USED
                    - All Core functions go that aid the processes above
==============================================================================================
 */



    //Method that controls the spinner and which option the user chose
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

    //Method that handles moving the user from activity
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

}


