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

import customJava.httpHandler;
import customJava.UIhandler;

public class confirmRegistrationCode extends AppCompatActivity {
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

        EditText codeBox;
        TextView errorMess;
        String emailUsed;
/*
==============================================================================================
                            EVENT PROCESSING
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */

//A) OnCreate Event
        @Override
        protected void onCreate(Bundle savedInstanceState) {
        //required XML initialization
                super.onCreate(savedInstanceState);
                WindowCompat.enableEdgeToEdge(getWindow());
                setContentView(R.layout.activity_confirm_registration_code);
                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        //1) Assign values to major XML and class vairables
                apiCall = new httpHandler(this);
                mainView = findViewById(R.id.main);
                loadingSpinner = findViewById(R.id.loadingOverlay);

                codeBox = findViewById(R.id.codeInput);
                errorMess = findViewById(R.id.errorTextView);
                emailUsed  = getIntent().getStringExtra("email");
        }

//B Press Resend Mail

//C Press Verify Mail
        public void verifyCode(View view){
        //1) Prepare JSON
                JSONObject sendInfo = new JSONObject();
                try {
                    sendInfo.put("email", emailUsed);
                    sendInfo.put("code", codeBox.getText());
                } catch (JSONException error){
                    error.printStackTrace();
                }

        //2) Make api request to endpoint
                UIhandler.showSpinner(loadingSpinner);
                apiCall.makeServerCall("verifyCode.php", "POST", sendInfo, new httpHandler.ApiResponseHandler() {
                            @Override
                            public void onSuccess(JSONObject response) {;
                            //Hide the spinner
                                    UIhandler.hideSpinner(loadingSpinner);

                            //1) Prepare intent to move user back to login
                                    Intent login = new Intent(
                                            confirmRegistrationCode.this,
                                            LoginActivity.class
                                    );

                            //2) We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                                    login.setFlags(
                                            //sets this the HomePatient as the new root of the tasks
                                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                            //clears the previous stack so users cant go back
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                            //3) Actually moves the user
                                    startActivity(login);

                            }
                            @Override
                            public void onError(int errorCode, String error) {
                                    //Hide the spinning wheel
                                    UIhandler.hideSpinner(loadingSpinner);
                                    UIhandler.logError("confirmRegistrationCode.java", "verifyCode", errorCode, error);
                                    UIhandler.showError(mainView, "Error Checking Code\n Please Try again later");
                            }
                        }
                );
        //3)
        }
}