package com.example.dosedaily;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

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
import customJava.UIhandler;
import customJava.httpHandler;

public class editMedication extends AppCompatActivity {
/*
====================================================================================================
                                    HEADER
                        - Initialize the variables we need for this script
====================================================================================================
*/

//1) Initialize variables for containers I need
        View mainView;
        httpHandler apiCall;
        int medicationID;
        View loadingSpinner;
        LinearLayout doseOneCont;
        EditText medicationName ;
        Button buttonONE;
        TextView errorMessageBOX;
        TextView timeErrorBox;
        TextView dayPickerErrorBox;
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
        String selectedTime;
        //Int that determines the frequency of the data
        int medFrequency;
/*
====================================================================================================
                                    PROCESS EVENTS
            - Using the data above call the methods corresponding to the events of the app
====================================================================================================
 */

//A) call the onCreate AndroidLifecycle method to initialize variables and call the spinner method
    @Override
        protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_edit_medication);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Assign reference to the root of the XML
        mainView = findViewById(R.id.main);
        apiCall = new httpHandler(this);

        //assign medication ID
        medicationID = getIntent().getIntExtra("medID", -1);

        //Assign References to the LinearLayout containers for doses
        doseOneCont = findViewById(R.id.dose1Container);

        //Assign reference to the EditText we need
        medicationName = findViewById(R.id.medNameInput);

        //Assign values for the buttons
        buttonONE = findViewById(R.id.dose1Time);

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
    }

//B) On Clicking the button Open up the Prompt asking users if they want to upload an image from gallery or take a new photo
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


//C) Event for pressing the send button
        public void submitMedication(View view){
            selectedIcon = iconAdapter.getSelectedIcon();

            //1) Get list of days selected AND name of medication
            int selectedDay = -1;

            //Loop throguh and add the corresponding integer of the array
            for (int i = 0; i < dayPicker.getChildCount(); i++) {

                Chip chip = (Chip) dayPicker.getChildAt(i);

                if (chip.isChecked()) {
                    selectedDay = (Integer) chip.getTag();
                    break;
                }
            }

            //3) grab user input for the medication name
            String medInput = medicationName.getText().toString().trim();
            //validate the data we are putting into it (ALSO FREQUENCY BUT THATS GLOBAL)
            if(dataValidation(medInput, selectedDay) == false){
                //exit the code if the validation failed
                return;
            }

            //5) Build Out MAIN JSON
            try {
                medicationJSON.put("medID", medicationID);
                medicationJSON.put("name", medInput);
                medicationJSON.put("time",selectedTime);
                medicationJSON.put("day", selectedDay);
                medicationJSON.put("icon", selectedIcon);
            } catch (JSONException error){
                error.printStackTrace();
            }

            //Set the loading bar to visible at first
            UIhandler.showSpinner(loadingSpinner);

            //6) Make the HTTP request with the data and handle the return
            apiCall.makeServerCall("editMedication.php", "POST",medicationJSON, new httpHandler.ApiResponseHandler() {
                        //7)Handle Success
                        @Override
                        public void onSuccess(JSONObject response) {
                            //1) make the spinning wheel dissapear
                            UIhandler.hideSpinner(loadingSpinner);

                            //2) creates new diolauge box
                            AlertDialog.Builder builder = new AlertDialog.Builder(editMedication.this);

                            //Set text for box
                            builder.setTitle("Success!");
                            builder.setMessage("Your medication was successfully edited.");

                            //This prevents the user from interacting with the UI while the box is open
                            builder.setCancelable(false);

                            //3) Pressing OK on the messege will run finish()
                            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                //1) onClick will prepare an intent to send the user back to the patient home
                                        Intent movetoHome = new Intent(editMedication.this,
                                                HomePatient.class);

                                //2) clear activity stack
                                        movetoHome.setFlags(
                                                //sets this the HomePatient as the new root of the tasks
                                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                                        //clears the previous stack so users cant go back
                                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        );

                                //3) Send then to home Patient
                                        startActivity(movetoHome);
                                }
                            });

                            //Handle Showing the diolauge box
                            AlertDialog dialog = builder.create();
                            dialog.show();
                        }
                        @Override
                        public void onError(int errorCode, String error) {
                            //Check if the error is 401
                            if (errorCode == 401){
                                //Calls UIhandler to log them out and send them back to homescreen
                                UIhandler.sessionExpired(editMedication.this, apiCall );
                                return;
                            }
                            //1) make the spinning wheel dissapear
                            UIhandler.hideSpinner(loadingSpinner);

                            //log error using the class
                            UIhandler.logError("editMedication.java", "submitMedication()",errorCode, error);
                            //2) Create the SnackBar error messege
                            UIhandler.showError(mainView, "Error Editing Medication\nPlease try Again Later.");
                        }

                    }
            );

    }

//D) Delete medication
        public void deleteMed(View view){
                deleteMedication();
        }

/*
====================================================================================================
                                    FUNCTIONS
            - Functions used to help the events above
====================================================================================================
 */


//1) Function for showing the Time picker box
        public void showTimePicker(View view){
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

                        selectedTime = String.format("%02d:%02d", hourOfDay, minute);

                        String displayTime = formatTime(hourOfDay, minute);
                        buttonONE.setText(displayTime);
                    }
                });

                timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
        }

//2) Function for converting from Military time to Human Readable time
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

//3) Method For Front end Reg Ex
        public boolean dataValidation(String medicationName, int selectedDay){
            //Clear out error boxes at first
            errorMessageBOX.setText("");
            timeErrorBox.setText("");
            dayPickerErrorBox.setText("");

            if (selectedDay == -1) {
                dayPickerErrorBox.setText("Please Select a Day");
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

            if (selectedTime == null) {
                timeErrorBox.setText("Please select a time.");
                return false;
            }


            //return true is passed
            return true;
    }

//4) Function for making the delete request
        public void deleteMedication(){
        //1) prepare the JSON to send
                JSONObject deleteMED = new JSONObject();

                try {
                        deleteMED.put("medID", medicationID);
                } catch (JSONException error){
                        error.printStackTrace();
                }


        //1) make the request
                UIhandler.showSpinner(loadingSpinner);
                apiCall.makeServerCall("deleteMed.php", "POST", deleteMED, new httpHandler.ApiResponseHandler() {
                            @Override
                            public void onSuccess(JSONObject response) {
                            //1) make the spinning wheel dissapear
                                    UIhandler.hideSpinner(loadingSpinner);

                            //2) creates new diolauge box
                                    AlertDialog.Builder builder = new AlertDialog.Builder(editMedication.this);

                                    //Set text for box
                                    builder.setTitle("Success!");
                                    builder.setMessage("Your medication was successfully deleted.");

                                    //This prevents the user from interacting with the UI while the box is open
                                    builder.setCancelable(false);

                            //3) Pressing OK on the messege will run finish()
                                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                        //1) onClick will prepare an intent to send the user back to the patient home
                                                Intent movetoHome = new Intent(editMedication.this,
                                                        HomePatient.class);

                                        //2) clear activity stack
                                                movetoHome.setFlags(
                                                        //sets this the HomePatient as the new root of the tasks
                                                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                                                //clears the previous stack so users cant go back
                                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                );

                                        //3) Send then to home Patient
                                                startActivity(movetoHome);
                                        }
                                    });

                                    //Handle Showing the diolauge box
                                    AlertDialog dialog = builder.create();
                                    dialog.show();
                            }
                            @Override
                            public void onError(int errorCode, String error) {
                            //1) Check if the error is 401
                                    if (errorCode == 401){
                                            //Calls UIhandler to log them out and send them back to homescreen
                                            UIhandler.sessionExpired(editMedication.this, apiCall );
                                            return;
                                    }
                            //2) make the spinning wheel dissapear
                                    UIhandler.hideSpinner(loadingSpinner);

                                    //log error using the class
                                    UIhandler.logError("editMedication.java", "deleteMedication()",errorCode, error);
                            //3) Create the SnackBar error messege
                                    UIhandler.showError(mainView, "Error Deleting Medication\nPlease try Again Later.");
                            }

                        }
                );
        }



}