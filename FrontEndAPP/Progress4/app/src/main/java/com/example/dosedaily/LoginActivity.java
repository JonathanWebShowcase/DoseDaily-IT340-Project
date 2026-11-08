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

import customJava.apiHandler;

public class LoginActivity extends AppCompatActivity {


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

        et1 = findViewById(R.id.usernameInput);
        et2 = findViewById(R.id.passInput);
        errorMessage = findViewById(R.id.errorTextView);
    }

    //Grab references to the Edit Text widgets of the login page
    EditText et1;
    EditText et2;
    TextView errorMessage;

    //login method called to view
    public void loginAttemptPage(View view){

        //make new variable for API class I made
        apiHandler apiCall = new apiHandler();

    //build out JSON containing the info for the

        //grab the actual string values from the widgets that client inputed
        String usernameInput = et1.getText().toString();
        String passwordInput = et2.getText().toString();

        //build out JSON with the request
        JSONObject userInfo = new JSONObject();
        //populate JSON (JAVA demands try catch for everything because compiled)
        try {
            userInfo.put("username", usernameInput);
            userInfo.put("password", passwordInput);
        } catch (JSONException error){
            error.printStackTrace();
        }

        System.out.println("USER INFO: " + userInfo.toString());

        //make the call
        apiCall.makeServerCall("test.php", "POST", userInfo, new apiHandler.ApiResponseHandler() {
                    @Override
                    public void onSuccess(JSONObject response) {
                        //feed in the response from the server to the moveActivities method
                        System.out.println("SUCCESS RESPONSE: " + response);
                        moveActivities(response);


                        //normally
                        //feed JSON into builder
                        //make reference to the data built
                        //send that data to the moveActivities to check what account type
                    }
                    @Override
                    public void onError(String error) {
                        errorMessage.setText("Invalid User");
                        System.out.println("API ERROR: " + error);

                    }

                }
        );
    }

    public void moveActivities(JSONObject response){
        //Grab the data from the JSON
        String type = response.optString("type");
        //decide which activity to load
        if(type.equals("patient")){
            //make the intent to move to the patient home activity
            Intent patientLogin = new Intent(
                    LoginActivity.this,
                    HomePatient.class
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

            startActivity(caregiverLogin);
        }
    }
}