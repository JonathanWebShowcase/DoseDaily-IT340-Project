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

public class userPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_user_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    //method to move to the Link Account user
    public void moveToLinkAccount(View view){
        //initiate intent
        Intent moveToLinkAccountIntent = new Intent(
                userPage.this,
                LinkAccount.class
        );
        //actually move to activity
        startActivity(moveToLinkAccountIntent);
    }

    public void logUserOut(View view){
        //create an object of the API handler class we made
        apiHandler apiCall = new apiHandler();

        //make the call
        apiCall.makeServerCall("logout.php", "GET",null, new apiHandler.ApiResponseHandler() {
                    // 4) Call the method that moves users based on what kind of account
                    @Override
                    public void onSuccess(JSONObject response) {

                    }
                    @Override
                    public void onError(int errorCode, String error) {

                    }

                }
        );

    }

}