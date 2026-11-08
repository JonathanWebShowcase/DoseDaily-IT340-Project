package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class LinkAccount extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_link_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    //Move users to the Confirm Code page and also send request to the server to generate a code to link account
    public void moveToConfirm(View view){
        //initiate intent
        Intent moveToConfIntent = new Intent(
                LinkAccount.this,
                confirmCode.class
        );

        //Send Request to the server with the email
        //if email exists continue to the link account page
        startActivity(moveToConfIntent);
        //if email doesnt exist dont move user and give message to user

    }
}