package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import customJava.Medication;
import customJava.MedicationAdapter;
import customJava.httpHandler;

public class HomePatient extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

//1) Define XML widgets used throught the app
        ChipGroup dayPicker;
        TextView et1;
        TextView et2;
        //create initial object based on httpHandler class
        httpHandler apiCall = new httpHandler(this);
        //Class variable for holding the medications we get from the server
        ArrayList<Medication> medicationList = new ArrayList<>();
        RecyclerView medicationRecycler;
        MedicationAdapter medicationAdapter;

/*
==============================================================================================
                            EVENT PROCESSING
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */

//A) On create initialize the Chip view and call checkSession.php
        @Override
        protected void onCreate(Bundle savedInstanceState) {
        //required chunk for handling XML and initializing app
                super.onCreate(savedInstanceState);
                WindowCompat.enableEdgeToEdge(getWindow());
                setContentView(R.layout.activity_home_patient);
                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
        //1) Initialize Recycle View functionality
                //Make reference to the XML widget
                medicationRecycler = findViewById(R.id.RecyclerOne);

                //Create the object of MedicationAdapter for turning ArrayList into the cards
                medicationAdapter = new MedicationAdapter(medicationList);

            //These are important things that the XML widget needs
                //This one will tell it how to arange its details
                medicationRecycler.setLayoutManager(new LinearLayoutManager(this));
                //This one will tell it which class to use as its adapter which we made ourselves
                medicationRecycler.setAdapter(medicationAdapter);

        //2) Add the ChipGroup functionality
                //assign XML value to the variable
                dayPicker = findViewById(R.id.dayPicker);

                //Set up the total options for what we need
                String[] days = {"M", "Tu", "W", "Th", "F", "Sa", "Su"};

                //Loop through the days and add a chip button for every option
                for (int i = 0; i < days.length; i++) {
                //1) create variable
                        Chip chip = new Chip(this);
                //2) Set text of variable
                        chip.setText(days[i]);
                //3) tell java its clickable
                        chip.setCheckable(true);
                //4) Give it an ID
                        chip.setId(View.generateViewId());
                //5) Give the chips a tag we can use to tell the cards which day to display
                        chip.setTag(i + 1);
                //6) add the chip to the ChipGroup
                        dayPicker.addView(chip);
                }

        //3) Listen for day selection changes to update the RecyclerView
                et2 = findViewById(R.id.DateView1);
                //here we put an OnClick event for the DayPicker ChipGroup so any click will run this
                //1) checks if it isnt empty first
                dayPicker.setOnCheckedStateChangeListener((group, checkedIds) -> {

                                if (!checkedIds.isEmpty()) {

                                    int selectedID = checkedIds.get(0);
                                    Chip selectedChip = group.findViewById(selectedID);

                                    int selectedDay = (int) selectedChip.getTag();
                                    Log.d("DAY_PICKER", "Selected day: " + selectedDay);

                                    switch (selectedDay) {
                                        case 1:
                                            et2.setText("Monday");
                                            break;
                                        case 2:
                                            et2.setText("Tuesday");
                                            break;
                                        case 3:
                                            et2.setText("Wednesday");
                                            break;
                                        case 4:
                                            et2.setText("Thursday");
                                            break;
                                        case 5:
                                            et2.setText("Friday");
                                            break;
                                        case 6:
                                            et2.setText("Saturday");
                                            break;
                                        case 7:
                                            et2.setText("Sunday");
                                            break;
                                    }

                                    filterMedications(selectedDay);

                                } else {
                                    et1.setText("");
                                }
                            });

        //3) Make a GET request to the server to get the data from the client
                // assign reference to the XML ID
                et1 = findViewById(R.id.textView3);

                //make the call
                apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
        // 4) OnSuccess put users first name in the top
                            @Override
                            public void onSuccess(JSONObject response) {
                            //1) Get the string for the JSON
                                    try {
                                        // Grab the firstname from the JSON
                                        String firstname = response.getString("firstname");

                                        // Update the TextView
                                        et1.setText("Welcome " + firstname);

                                    } catch (JSONException error) {
                                        error.printStackTrace();
                                    }
                            //2) Call function for getting medication data from server
                                    getMedication();
                            }
        //5) OnError Call function to send user back to the homescreen and clear the local cookies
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


//B) method to move user to add medication activity
        public void moveToAddMed(View view){
        //1) create an intent to prepare the moving of activities
                Intent addMedIntent = new Intent(
                        HomePatient.this,
                        AddMedication.class);

        //2) move the user to the activity
                startActivity(addMedIntent);
        }

//C) Method to move user to the user details page
        public void moveToUser(View view){
        //1) make an intent to prepare the moving of activities
                Intent moveUserIntent = new Intent(
                        HomePatient.this,
                        userPage.class);

        //2) actually move the thing
                startActivity(moveUserIntent);
        }


/*
==============================================================================================
                            FUNCTIONS USED
                    - All Core functions go that aid the processes above
==============================================================================================
 */
//1) Function for moving user back to the home page on server session error
        public void moveToHome(){
        //1) create intent for sending user back to the home page
                Intent homePageIntent = new Intent(
                        HomePatient.this,
                        MainActivity.class );

        //2) We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                homePageIntent.setFlags(
                        //sets this the HomePatient as the new root of the tasks
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                        //clears the previous stack so users cant go back
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                );
        //3) Move the user back to the homepage
                startActivity(homePageIntent);
        }

//2) Function for calling getMedication onSuccessfull return of medications
        public void getMedication(){
        //1) We will reuse the same thing we used above
                apiCall.makeServerCall("getMedications.php", "GET",null, new httpHandler.ApiResponseHandler() {
        //2) OnSuccess
                            @Override
                            public void onSuccess(JSONObject response) {
                            //1) Try catch for trying to build objects with return
                                    try {
                                        System.out.println("JSON_OUTPUT:\n" + response.toString(4));
                                    //1) Grabs all the medication details  from the return JSON
                                            JSONArray medications = response.getJSONArray("medications");

                                    //2) Loop through amount of medication you got
                                            for (int i = 0; i < medications.length(); i++) {
                                            //1) Hold one single medication in JSON object
                                                    JSONObject medication = medications.getJSONObject(i);

                                            //2) build object with our custom class based on the above JSON we built with constructor
                                                    Medication newMedication = new Medication(
                                                            medication.getInt("id"),
                                                            medication.getString("name"),
                                                            medication.getString("icon"),
                                                            medication.getInt("day"),
                                                            medication.getString("time"),
                                                            medication.getInt("frequency")
                                                    );

                                            //4) add the newMedication into the class ArrayList to later feed into the Adapter
                                                    medicationList.add(newMedication);
                                            }

                                    //3) Check the date we recieve from the server
                                            int datePHP = response.getInt("date");

                                            //Decide what the text on the front should be
                                            switch (datePHP) {
                                                case 1:
                                                    et2.setText("Monday");
                                                    break;
                                                case 2:
                                                    et2.setText("Tuesday");
                                                    break;
                                                case 3:
                                                    et2.setText("Wednesday");
                                                    break;
                                                case 4:
                                                    et2.setText("Thursday");
                                                    break;
                                                case 5:
                                                    et2.setText("Friday");
                                                    break;
                                                case 6:
                                                    et2.setText("Saturday");
                                                    break;
                                                case 7:
                                                    et2.setText("Sunday");
                                                    break;
                                            }

                                            //Find and select the Chip matching today's date
                                            for (int i = 0; i < dayPicker.getChildCount(); i++) {

                                                Chip chip = (Chip) dayPicker.getChildAt(i);

                                                int chipDay = (int) chip.getTag();

                                                if (chipDay == datePHP) {
                                                    dayPicker.check(chip.getId());
                                                    break;
                                                }
                                            }
                                    //4) Show the current days medication
                                                filterMedications(datePHP);

                                    } catch (JSONException error) {
                                            error.printStackTrace();
                                    }
                            }
        //3) handle Error
                            @Override
                            public void onError(int errorCode, String error) {
                                System.out.println("=============ERROR - HomePatient  getMedications =================");
                                System.out.println("API ERROR CODE: " + errorCode);
                                System.out.println("API ERROR: " + error);

                            }
                        }
                );
        }

//3) Function for generating the card view onSuccessfull return of medications
            public void filterMedications(int selectedDay) {
            //1) make new temporary array to hold all the medication for that specific day
                    ArrayList<Medication> dailyMedications = new ArrayList<>();

            //2) loop through all the medication inside of the ArrayList that holds all the individual medication Objects
                    for (Medication medication : medicationList) {
            //3) Check if the return for the getDay() gives us the same as the day we selected
                    //If the medication is Day 3 for wednesday and we want to look at wednesday this will be true
                        if (medication.getDay() == selectedDay) {
            //4) Add every medication it finds in the ArrayList that corresponds to that day inside of this new ArrayList
                            dailyMedications.add(medication);
                        }
                    }
            //5) Call the method of the medicationAdapter object we made above and feed it the new ArrayList to repopulate the RecycleView
                    medicationAdapter.updateMedications(dailyMedications);
            }
}