package com.example.dosedaily;

import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import customJava.MedicationIcon;
import customJava.MedicationIconAdapter;
import customJava.httpHandler;

public class AddMedication extends AppCompatActivity {
/*
====================================================================================================
                                    HEADER
                        - Initialize the variables we need for this script
====================================================================================================
 */

//1) Initialize variables for containers I need
        Spinner frequencySpinnerWidget;
        LinearLayout doseOneCont;
        LinearLayout doseTwoCont;
        LinearLayout doseThreeCont;
        EditText medicationName ;
        Button buttonONE;
        Button buttonTWO;
        Button buttonTHREE;
        TextView errorMessageBOX;
        TextView timeErrorBox;
        TextView dayPickerErrorBox;
        View loadingSpinner;
        ChipGroup dayPicker;

        //All the stuff for the Icon Recycle view
        RecyclerView iconRecyclerView;

        ArrayList<MedicationIcon> medicationIcons;

        MedicationIconAdapter iconAdapter;

        String selectedIcon = "pill_ic";

//2) Initialize JSON object and variables to send to the backend
        //big JSON eventually being sent
        JSONObject medicationJSON = new JSONObject();
        //Sub Array for each of the medication times
        JSONArray scheduledTimes = new JSONArray();
        //Temp array to store values based on which button is clicked
        String[] selectedTimes = new String[3];
        //Int that determines the frequency of the data
        int medFrequency;

//3) call the onCreate AndroidLifecycle method to initialize variables and call the spinner method
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            WindowCompat.enableEdgeToEdge(getWindow());
            setContentView(R.layout.activity_add_medication);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            //Get reference to the spinner container
            frequencySpinnerWidget = findViewById(R.id.frequencySpinner);

            //Assign References to the LinearLayout containers for doses
            doseOneCont = findViewById(R.id.dose1Container);
            doseTwoCont = findViewById(R.id.dose2Container);
            doseThreeCont = findViewById(R.id.dose3Container);

            //Assign reference to the EditText we need
            medicationName = findViewById(R.id.medNameInput);

            //Assign values for the buttons
            buttonONE = findViewById(R.id.dose1Time);
            buttonTWO = findViewById(R.id.dose2Time);
            buttonTHREE = findViewById(R.id.dose3Time);

            //Get the TextViews we need for this
            errorMessageBOX = findViewById(R.id.medicationNameError);
            timeErrorBox = findViewById(R.id.doseErrorBox);
            dayPickerErrorBox = findViewById(R.id.dayPickeErrorBox);

            //Assign the Spinner
            loadingSpinner = findViewById(R.id.loadingOverlay);

            //Adding the ChipGroup functionality
            dayPicker = findViewById(R.id.dayPicker);

            //total options
            String[] days = {"M", "Tu", "W", "Th", "F", "Sa", "Su"};

            //Loop through length and populate the chip selector
            for (int i = 0; i < days.length; i++) {

                Chip chip = new Chip(this);

                chip.setText(days[i]);
                chip.setCheckable(true);
                chip.setClickable(true);

                // Store the actual day number
                chip.setTag(i + 1);

                dayPicker.addView(chip);
            }


            //Stuff for the Recycle view
            iconRecyclerView = findViewById(R.id.iconRecyclerView);

            medicationIcons = new ArrayList<>();

            medicationIcons.add(new MedicationIcon("pill_ic", R.drawable.pill_ic));
            medicationIcons.add(new MedicationIcon("vitamin_ic", R.drawable.vitamin_ic));
            medicationIcons.add(new MedicationIcon("syringe_ic", R.drawable.syringe_ic));
            medicationIcons.add(new MedicationIcon("drops_ic", R.drawable.drops_ic));

            iconAdapter = new MedicationIconAdapter(medicationIcons, selectedIcon);

            iconRecyclerView.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
            );

            iconRecyclerView.setAdapter(iconAdapter);

            //We need to call this here so its ready. This method will initiate a listener on the spinner that handles calling the method when it changes
            populateDoses();
        }
/*
====================================================================================================
                                    PROCESS EVENTS
            - Using the data above call the methods corresponding to the events of the app
====================================================================================================
 */

//1) On Clicking the button Open up the Prompt asking users if they want to upload an image from gallery or take a new photo
        public void imagePrompt(View view){
            //This is the alert box that allows us to decide which option we are choosing
            new AlertDialog.Builder(this)
                    .setTitle("Add Medication Photo")
                    //Assign the values of the alert box from a predefined array we built
                    .setItems(R.array.photo_options, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            //Decides which was seelcted
                            if (which == 0) {
                                System.out.println("Camera");
                            }
                            else if (which == 1) {
                                System.out.println("Gallery");
                            }
                        }
                    })
                    .show();
        }

//2) Method that determines how many of the dose buttons there are on the screen
        public void populateDoses(){
            //tell java to listen to the OnItemSelectedListener for the spinner which only runs when the item inside the spinner has been changed
            //The AdapterView is a built in thing within java for android that gives us methods we need to make things happen. By using new we are creating an instance of this without needing a variable of it
            frequencySpinnerWidget.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    //AdapterView<?> decides which of the items was selected
                    //position will hold the array value of the item selected

                    //assign the value of what the user selected here, +1 because arrays start at 0
                    medFrequency = position +1;

                    //Call method for updating visibility
                    updateVisibility(medFrequency);

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    //This is what is called when theres nothing changed in the spinner
                }
            });
        }

//3) Events for pushing each of the three max buttons to add the time for the medication
        public void doseOneButton(View view){
            //Variable for button
            int button = 0;
            //call method to
            showTimePicker(button);
        }
        public void doseTwoButton(View view){
            //Variable for button
            int button = 1;
            //call method to
            showTimePicker(button);
        }
        public void doseThreeButton(View view){
            //Variable for button
            int button = 2;
            //call method to
            showTimePicker(button);
        }

//4) Event for pressing the send button
        public void submitMedication(View view){
                selectedIcon = iconAdapter.getSelectedIcon();

        //1) Get list of days selected AND name of medication
                //Array list of selected days
                List<Integer> selectedDays = new ArrayList<>();

                //Loop throguh and add the corresponding integer of the array
                for (int i = 0; i < dayPicker.getChildCount(); i++) {

                    Chip chip = (Chip) dayPicker.getChildAt(i);

                    if (chip.isChecked()) {
                        selectedDays.add((Integer) chip.getTag());
                    }
                }

        //3) grab user input for the medication name
                String medInput = medicationName.getText().toString().trim();
                //validate the data we are putting into it (ALSO FREQUENCY BUT THATS GLOBAL)
                if(dataValidation(medInput, selectedDays) == false){
                    //exit the code if the validation failed
                    return;
                }

        //4) Build out medication time Array AND day of week Array
                //code to build out depending on the values provided
                jsonArrayBuilder();
                //just shove whats in there since it cant be empty at this point
                JSONArray daysJSON = new JSONArray(selectedDays);

        //5) Build Out MAIN JSON
                try {
                    medicationJSON.put("name", medInput);
                    medicationJSON.put("frequency", medFrequency);
                    medicationJSON.put("times",scheduledTimes);
                    medicationJSON.put("days", daysJSON);
                    medicationJSON.put("icon", selectedIcon);
                } catch (JSONException error){
                    error.printStackTrace();
                }

                //Set the loading bar to visible at first
                loadingSpinner.setVisibility(View.VISIBLE);

        //6) Make the HTTP request with the data and handle the return
                httpHandler apiCall = new httpHandler(this);
                apiCall.makeServerCall("addMedication.php", "POST",medicationJSON, new httpHandler.ApiResponseHandler() {
        //7)Handle Success
                            @Override
                            public void onSuccess(JSONObject response) {
                            //1) make the spinning wheel dissapear
                                    loadingSpinner.setVisibility(View.GONE);

                                    System.out.println("=============SUCCESS - AddMedication =================");
                                    System.out.println("SUCCESS RESPONSE: " + response);

                            //2) creates new diolauge box
                                    AlertDialog.Builder builder = new AlertDialog.Builder(AddMedication.this);

                                    //Set text for box
                                    builder.setTitle("Success!");
                                    builder.setMessage("Your medication was successfully added.");

                                    //This prevents the user from interacting with the UI while the box is open
                                    builder.setCancelable(false);

                            //3) Pressing OK on the messege will run finish()
                                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            //onClick will send the user back to the activity they were at before
                                            finish();
                                        }
                                    });

                                    //Handle Showing the diolauge box
                                    AlertDialog dialog = builder.create();
                                    dialog.show();
                            }
                            @Override
                            public void onError(int errorCode, String error) {
                            //1) make the spinning wheel dissapear
                                    loadingSpinner.setVisibility(View.GONE);

                                    System.out.println("=============Error - AddMedication =================");
                                    System.out.println("ERROR CODE: " + errorCode);
                                    System.out.println("ERROR RESPONSE: " + error);

                            //2) Create the SnackBar error messege
                                    Snackbar snackbar = Snackbar.make(
                                            findViewById(R.id.main),
                                            "Error adding Medication\nPlease Try Again Later",
                                            Snackbar.LENGTH_LONG
                                    );

                                    //Style the snackbar
                                    snackbar.setBackgroundTint(Color.parseColor("#db331d"));
                                    snackbar.setTextColor(Color.WHITE);

                                    //Call the snackbar
                                    snackbar.show();
                            }

                        }
                );

        }

/*
====================================================================================================
                                    FUNCTIONS
            - Functions used to help the events above
====================================================================================================
 */

//1) Function for changing how many buttons you see on screen
        public void updateVisibility(int amount){
            //conditions deciding how many doses are selected
            if(amount == 1){
                //if only 1 needed hide the other two
                doseTwoCont.setVisibility(View.GONE);
                doseThreeCont.setVisibility(View.GONE);
            }
            else if (amount == 2){
                //if only 2 selected make an extra one Visible and the other invisible
                doseTwoCont.setVisibility(View.VISIBLE);
                doseThreeCont.setVisibility(View.GONE);
            }
            else if(amount == 3){
                //if 3 selected make all of them visible
                doseTwoCont.setVisibility(View.VISIBLE);
                doseThreeCont.setVisibility(View.VISIBLE);
            }
        }

//2) Function for showing the Time picker box
        public void showTimePicker(int button){
            //initialize empty button variable
            Button buttonUsed;

            //Decide which button we clicked to change the value of the text
            if(button == 0){
                buttonUsed = buttonONE;
            }
            else if (button == 1) {
                buttonUsed = buttonTWO;
            }
            else{
                buttonUsed = buttonTHREE;
            }

            //JAVA functionality for setting up the time picker dialog
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                    .setHour(8)
                    .setMinute(0)
                    .build();

            timePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    int hourOfDay = timePicker.getHour();
                    int minute = timePicker.getMinute();

                    String selectedTime = String.format("%02d:%02d", hourOfDay, minute);

                    selectedTimes[button] = selectedTime;

                    String displayTime = formatTime(hourOfDay, minute);
                    buttonUsed.setText(displayTime);
                }
            });

            timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
        }
//3) Function for converting from Military time to Human Readable time
        public String formatTime(int hourOfDay, int minute) {

            // Convert military hour to 12-hour format
            int displayHour = hourOfDay % 12;

            // Handle midnight and noon
            if (displayHour == 0) {
                displayHour = 12;
            }

            // Determine AM or PM
            String amPm;

            if (hourOfDay >= 12) {
                amPm = "PM";
            } else {
                amPm = "AM";
            }

            // Return formatted time
            return String.format(

                    java.util.Locale.US,
                    "%d:%02d %s",
                    displayHour,
                    minute,
                    amPm
            );
        }

//4) Method For Front end Reg Ex
        public boolean dataValidation(String medicationName, List selectedDays){
            //Clear out error boxes at first
            errorMessageBOX.setText("");
            timeErrorBox.setText("");
            dayPickerErrorBox.setText("");

            //Check if the selected days are empty
            if (selectedDays.isEmpty()){
                dayPickerErrorBox.setText("Please Select At least One Day");
                return false;
            }

            //define name RegEx
            String nameRegex = "^[A-Za-z0-9 ]+$";

            //Check if the name of the medication is valid
            if (Pattern.matches(nameRegex, medicationName) == false) {
                //Prepare error
                String errorMessage = "Invalid Medication Name \nNo Symbols Allowed";
                //set the text view to the error
                errorMessageBOX.setText(errorMessage);
                //exit the code
                return false;
            }

            //Set the initial boolean to false
            boolean missingTime = false;

            //Check if any of the inputs are null for selected medFrequency
            for (int i = 0; i < medFrequency; i++) {
                if (selectedTimes[i] == null) {
                    missingTime = true;
                    break;
                }
            }

            //If it fails the test
            if (missingTime) {
                timeErrorBox.setText("Please select a time for each dose.");
                return false;
            }

            //return true is passed
            return true;
        }

//5) Function for building out the times array for the nested array within the JSON
        public void jsonArrayBuilder(){
            //reset with a new empty JSONarray when called just to clean out what was there before
            scheduledTimes = new JSONArray();
            //decide how many you need
            switch (medFrequency) {
                case 1:
                    scheduledTimes.put(selectedTimes[0]);
                    break;

                case 2:
                    scheduledTimes.put(selectedTimes[0]);
                    scheduledTimes.put(selectedTimes[1]);
                    break;

                default:
                    scheduledTimes.put(selectedTimes[0]);
                    scheduledTimes.put(selectedTimes[1]);
                    scheduledTimes.put(selectedTimes[2]);
                    break;
            }
        }

}
