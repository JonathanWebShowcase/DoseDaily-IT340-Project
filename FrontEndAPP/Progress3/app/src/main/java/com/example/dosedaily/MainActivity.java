package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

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
    }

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

}