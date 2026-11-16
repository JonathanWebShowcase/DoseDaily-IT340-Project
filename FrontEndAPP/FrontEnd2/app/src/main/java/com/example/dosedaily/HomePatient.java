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

import customJava.apiHandler;

public class HomePatient extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home_patient);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

// 1) Make a GET request to the server to get the data from the client
        apiHandler apiCall = new apiHandler();

        //make the call
        apiCall.makeServerCall("checkSession.php", "GET",null, new apiHandler.ApiResponseHandler() {
                    // 4) Call the method that moves users based on what kind of account
                    @Override
                    public void onSuccess(JSONObject response) {
                        //feed in the response from the server to the moveActivities method
                        System.out.println("GET REQUEST SUCCESS RESPONSE: " + response);
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        System.out.println("API ERROR CODE: " + errorCode);
                        System.out.println("API ERROR: " + error);
                    }

                }
        );


    }



    //method to move user to add medication activity
    public void moveToAddMed(View view){
        //make an intent to prepare the moving of activities
        Intent addMedIntent = new Intent(
                HomePatient.this,
                AddMedication.class);

        //actually move the user to the activity
        startActivity(addMedIntent);
    }

    public void moveToUser(View view){
        //make an intent to prepare the moving of activities
        Intent moveUserIntent = new Intent(
                HomePatient.this,
                userPage.class);

        //actually move the thing
        startActivity(moveUserIntent);
    }
}