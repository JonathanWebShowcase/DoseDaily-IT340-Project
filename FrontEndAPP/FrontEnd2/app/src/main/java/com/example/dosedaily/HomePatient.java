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
import customJava.UIhandler;

public class HomePatient extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

//1) Define XML widgets used throught the app
        View mainView;
        httpHandler apiCall;
        View loadingSpinner;
        ChipGroup dayPicker;
        TextView et1;
        TextView et2;
        //Class variable for holding the medications we get from the server
        ArrayList<Medication> medicationList = new ArrayList<>();
        RecyclerView medicationRecycler;
        MedicationAdapter medicationAdapter;
        private boolean firstResume = true;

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
        //1) Assign references to the XML widgets I need
                //Assign reference to the root of the XML
                mainView = findViewById(R.id.main);
                apiCall = new httpHandler(this);

                //Get reference to the spinner container
                loadingSpinner = findViewById(R.id.loadingOverlay);

        //2) Initialize Recycle View functionality
                //Make reference to the XML widget
                medicationRecycler = findViewById(R.id.RecyclerOne);

                //Create the object of MedicationAdapter for turning ArrayList into the cards
                medicationAdapter = new MedicationAdapter(this, medicationList);

            //These are important things that the XML widget needs
                //This one will tell it how to arange its details
                medicationRecycler.setLayoutManager(new LinearLayoutManager(this));
                //This one will tell it which class to use as its adapter which we made ourselves
                medicationRecycler.setAdapter(medicationAdapter);

        //3) Add the ChipGroup functionality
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

        //4) Listen for day selection changes to update the RecyclerView and the TextView
                et2 = findViewById(R.id.DateView1);
                //here we put an OnClick event for the DayPicker ChipGroup so any click will run this
                dayPicker.setOnCheckedStateChangeListener((group, checkedIds) -> {
                        //If not empty
                        if (!checkedIds.isEmpty()) {

                                int selectedID = checkedIds.get(0);
                                Chip selectedChip = group.findViewById(selectedID);

                                int selectedDay = (int) selectedChip.getTag();

                        // Call Function to choose the date based on the Int we recieved from the server
                                et2.setText(chooseDate(selectedDay));

                                filterMedications(selectedDay);

                        } else {
                                et2.setText("");
                        }
                });

        //5) Make a GET request to the server to get the data from the client
                // assign reference to the XML ID
                et1 = findViewById(R.id.textView3);

                //show the spinning wheel
                UIhandler.showSpinner(loadingSpinner);

                //make the call
                apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
        //6) OnSuccess put users first name in the top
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
        //7) OnError Call function to send user back to the homescreen and clear the local cookies
                            @Override
                            public void onError(int errorCode, String error) {
                            //Hide the spinner
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) check if 401 error
                                    if(errorCode == 401){
                                            UIhandler.sessionExpired(HomePatient.this, apiCall);
                                            return;
                                    }
                            //2) Log the error
                                    UIhandler.logError("HomePatient.java", "OnCreate", errorCode, error);
                            }
                        }
                );
        }

//B) On resume for when user comes back to the home screen gets new data
        @Override
        protected void onResume() {
                super.onResume();

        //On resume will run on start as well so we need to have a boolean check to ensure its only being called when people come back to the screen
                if (firstResume) {
                    firstResume = false;
                    return;
                }

                getMedication();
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

//1) Function for calling getMedication onSuccessfull return of medications
        public void getMedication(){
                UIhandler.showSpinner(loadingSpinner);
        //1) We will reuse the same thing we used above
                apiCall.makeServerCall("getMedications.php", "GET",null, new httpHandler.ApiResponseHandler() {
        //2) OnSuccess
                            @Override
                            public void onSuccess(JSONObject response) {
                            //hide the spinning wheel
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) Try catch for trying to build objects with return
                                    try {
                                    //1) Grabs all the medication details  from the return JSON
                                            JSONArray medications = response.getJSONArray("medications");
                                            System.out.println(medications.toString(4));


                                        //Clear before adding new ones
                                            medicationList.clear();
                                    //2) Loop through amount of medication you got and create objects of each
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
                                                            medication.getInt("frequency"),
                                                            medication.getString("taken")
                                                    );

                                            //3) add the newMedication into the class ArrayList to later feed into the Adapter
                                                    medicationList.add(newMedication);
                                            }

                                    //3) Check the date we recieve from the server
                                            int datePHP = response.getInt("date");

                                    //4) Find and select the Chip matching today's date and mark it selected
                                            for (int i = 0; i < dayPicker.getChildCount(); i++) {

                                                Chip chip = (Chip) dayPicker.getChildAt(i);

                                                int chipDay = (int) chip.getTag();

                                                if (chipDay == datePHP) {
                                                    dayPicker.check(chip.getId());
                                                    break;
                                                }
                                            }

                                    //5) Show the current days medication
                                                et2.setText(chooseDate(datePHP));
                                    //6) Call the function to populate the Recycle view
                                                filterMedications(datePHP);

                                    } catch (JSONException error) {
                            //2) Catch Any errors
                                            error.printStackTrace();
                                    }
                            }
        //3) handle Error
                            @Override
                            public void onError(int errorCode, String error) {
                            //hide the spinning wheel
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) check if error is 401
                                    if(errorCode ==401){
                                            UIhandler.sessionExpired(HomePatient.this, apiCall);
                                            return;
                                    }
                            //2) display error message
                                    UIhandler.showError(mainView, "Error Retrieving Medications");

                            //3) Log the error
                                    UIhandler.logError("HomePatient.java","getMedication()", errorCode, error);
                            }
                        }
                );
        }

//2) Function for generating the card view onSuccessfull return of medications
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

//3) Function for deciding which day of the week it is based on INT
        public String chooseDate(int number){
            //1) Set up switch statement
                //Decide what the text on the front should be
                    switch (number) {
                        case 1:
                            return "Monday";
                        case 2:
                            return "Tuesday";
                        case 3:
                            return "Wednesday";
                        case 4:
                            return "Thursday";
                        case 5:
                            return "Friday";
                        case 6:
                            return "Saturday";
                        default:
                            return "Sunday";
                    }
            //2) return the day of the week in string
            }
}