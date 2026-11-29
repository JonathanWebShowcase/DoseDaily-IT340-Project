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

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONException;
import org.json.JSONObject;

import customJava.httpHandler;

public class HomePatient extends AppCompatActivity {

    ChipGroup dayPicker;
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

        //Adding the ChipGroup functionality
        dayPicker = findViewById(R.id.dayPicker);

        //total options
        String[] days = {"M", "Tu", "W", "Th", "F", "Sa", "Su"};

        for (int i = 0; i < days.length; i++) {

            Chip chip = new Chip(this);

            chip.setText(days[i]);
            chip.setCheckable(true);
            chip.setId(View.generateViewId());

            dayPicker.addView(chip);
        }

        // 3. Listen for day selection changes
        dayPicker.setOnCheckedStateChangeListener((group, checkedIds) -> {

            if (!checkedIds.isEmpty()) {

                int selectedID = checkedIds.get(0);

                Chip selectedChip = group.findViewById(selectedID);

                String selectedDay = selectedChip.getText().toString();

                // Load medications for selectedDay
            }

        });

// 1) Make a GET request to the server to get the data from the client
        httpHandler apiCall = new httpHandler(this);

        //assign reference to the XML ID
        et1 = findViewById(R.id.textView3);

        //make the call
        apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
                    // 4) Call the method that moves users based on what kind of account
                    @Override
                    public void onSuccess(JSONObject response) {
                        System.out.println("=============SUCCESS - HomePatient OnCreate CheckSession=================");
                        System.out.println("GET REQUEST SUCCESS RESPONSE: " + response);

                        //Change the front og the user by grabbing JSON response
                        //JAVA requres some kind of try catch for handling a bas JSON response
                        try {
                            // Grab the firstname from the JSON
                            String firstname = response.getString("firstname");

                            // Update the TextView
                            et1.setText(firstname);

                        } catch (JSONException error) {
                            error.printStackTrace();
                        }
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        System.out.println("=============ERROR - HomePatient OnCreate CheckSession=================");
                        System.out.println("API ERROR CODE: " + errorCode);
                        System.out.println("API ERROR: " + error);

                        //clear out client cookies
                        apiCall.clearCookies();

                        //Move back to the front page
                        moveToHome();
                    }

                }
        );


    }

    //Create variable that will hold the reference to the top box in home page
    TextView et1;



    //method to move user to add medication activity
    public void moveToAddMed(View view){
        //make an intent to prepare the moving of activities
        Intent addMedIntent = new Intent(
                HomePatient.this,
                AddMedication.class);

        //actually move the user to the activity
        startActivity(addMedIntent);
    }

    //Method for using user to the user details page
    public void moveToUser(View view){
        //make an intent to prepare the moving of activities
        Intent moveUserIntent = new Intent(
                HomePatient.this,
                userPage.class);

        //actually move the thing
        startActivity(moveUserIntent);
    }

    //Method for moving user back to the home page on server session error
    public void moveToHome(){
        //create intent for sending user back to the home page
        Intent homePageIntent = new Intent(
                HomePatient.this,
                MainActivity.class );

        //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
        homePageIntent.setFlags(
                //sets this the HomePatient as the new root of the tasks
                Intent.FLAG_ACTIVITY_NEW_TASK |
                //clears the previous stack so users cant go back
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(homePageIntent);
    }

}