package com.example.dosedaily;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Assign the XML references
        firstNameBox = findViewById(R.id.firstNameInput);
        lastNameBox = findViewById(R.id.lastNameInput);
        passWordBox = findViewById(R.id.emailInput);
        confPassBox = findViewById(R.id.passInput);
    }

    //create variables for all the edit texts here
    EditText firstNameBox;
    EditText lastNameBox;
    EditText passWordBox;
    EditText confPassBox;


    public void registerClicked(View view){
    //1 Get all the data from the things

    //2 Do Client Side data validation
        //no symbols in first name or last name
        //email must have acceptable regEx requirments
    }

}