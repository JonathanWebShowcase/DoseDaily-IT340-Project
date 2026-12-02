package com.example.dosedaily;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import customJava.httpHandler;
import customJava.UIhandler;

public class caregiverDetails extends AppCompatActivity {
/*
==============================================================================================
                            HEADER AREA
                    - Establish All necessary pieces of the program before process
==============================================================================================
 */

//1) Define XML and class level Variables needed thruought the script
        View mainView;
        httpHandler apiCall;
        View loadingSpinner;
        int medicationID;
        String dayString;
        String timeString;

        TextView medicationName;
        TextView medicationTime;
        ImageView iconHolder;


/*
==============================================================================================
                            EVENT PROCESSING
                    - Handles Major Processes of the script using helper functions below
==============================================================================================
 */

//A) OnCreate of the app
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            System.out.println("========== CAREGIVER DETAILS OPENED ==========");
        //Required XML binding
                super.onCreate(savedInstanceState);
                WindowCompat.enableEdgeToEdge(getWindow());
                setContentView(R.layout.activity_caregiver_details);
                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
        //1) Get XMl references and HTTP handler
                //Assign reference to the root of the XML
                mainView = findViewById(R.id.main);
                //Assign the Spinner
                loadingSpinner = findViewById(R.id.loadingOverlay);
                //Assign HTTP handler
                apiCall = new httpHandler(this);

        //2) Make references to the XML
                iconHolder = findViewById(R.id.medicationImage);
                medicationName = findViewById(R.id.medicationName);
                medicationTime = findViewById(R.id.medicationTime);

                //Get the intent detail we passed
                medicationID = getIntent().getIntExtra("medicationID", -1);
                //built out endpoint string
                String endpoint = "getDetails.php?medID=" + medicationID;

                UIhandler.showSpinner(loadingSpinner);
        //3) Call server to retrieve medication details
                apiCall.makeServerCall(endpoint, "GET",null, new httpHandler.ApiResponseHandler() {
        //4) onSuccess update the US
                            @Override
                            public void onSuccess(JSONObject response) {
                            //hide spinner
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) try catch to build out JSON response
                                    try {
                                    //1) Hold initial JSON
                                            JSONObject details = response.getJSONObject("medication");
                                    //2) Assign individual values
                                            int day = details.getInt("day");
                                            String time = details.getString("time");
                                            String icon = details.getString("icon");
                                            String name = details.getString("name");

                                    //3) If no errors call the updateDetails() function to update the display with values
                                            updateDetails(day,time,icon,name);
                                    } catch (JSONException error) {
                                            error.printStackTrace();
                                    }
                            }
        //5) onError handle the error
                            @Override
                            public void onError(int errorCode, String error) {
                            //Hide Spinning wheel
                                    UIhandler.hideSpinner(loadingSpinner);
                            //1) check if 401
                                    if(errorCode == 401){
                                        UIhandler.sessionExpired(caregiverDetails.this, apiCall);
                                        return;
                                    }
                            //2) Log error the system
                                    UIhandler.logError("caregiverDetails.java", "OnCreate()", errorCode, error);
                            //3) Show error to the client
                                    UIhandler.showError(mainView, "Error retrieving Medication");
                            }
                        }
                );
        }


/*
==============================================================================================
                            FUNCTIONS USED
                    - All Core functions go that aid the processes above
==============================================================================================
 */

//1) convert the time string into two seperate INTS and feed them into the formatTime()
        public String convertTime(String time) {
        // Split the time into hours and minutes
                String[] timeParts = time.split(":");

        // Convert both values into integers
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);

        // Pass them into your existing formatter
                return formatTime(hour, minute);
        }

//2) turns two INTS from convertTime() and turns them into relevant string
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

//3) takes the int of the day of the week and returns proper string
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
        }

//4) Function for updating the details on the screen
        public void updateDetails(int day, String time, String icon, String name){
        //1) turn the medicationDAY int into a string I can use and time
                dayString = chooseDate(day);
                //turn the day into a string
                timeString = convertTime(time);

        //2) Change values based on whats given through Intent
                //get ID based on the string of what the icon is
                int imageID = getResources().getIdentifier(
                        icon, "drawable", getPackageName()
                );
        //3) Set the values based on whats returned from the server
                //Set the value of the icon with the ID
                iconHolder.setImageResource(imageID);

                medicationName.setText(name);
                medicationTime.setText(dayString + " - " + timeString);
        }
}