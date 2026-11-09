package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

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