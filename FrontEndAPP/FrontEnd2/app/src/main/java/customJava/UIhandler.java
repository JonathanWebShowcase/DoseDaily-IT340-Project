package customJava;


import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.example.dosedaily.MainActivity;
import com.example.dosedaily.R;
import com.google.android.material.snackbar.Snackbar;

/*
====================================================================================================
                                UI handler
        - I want this to be a class I can use anywhere that I can use to call common events I will
        need thruought the app

        --Ill be using static for this so I dont have to make constant objects of this class

====================================================================================================
 */
public class UIhandler {
/*
====================================================================================================
                                        EVENTS
        - Beneath are all the events that will be commonly used through the app

                                       EXAMPLES
        - UIhandler.sessionExpired(ClASS.this, apiCall); => this will call this static method
                This requires you to specify the current class because android uses EXTEND

        - UIhandler.showSpinner(loadingSpinner); => We dont need context all we need is view
        - UIhandler.hideSpinner(loadingSpinner); => We dont need context all we need is view

        - UIhandler.showError(mainView, "Error adding medication"); this will go away on its own




====================================================================================================
 */

//A) on 401 error for session expired will prompt user to move back to the homescreen
        public static void sessionExpired(Context context, httpHandler apiCall){
        //1) creates new diolauge box
                AlertDialog.Builder builder = new AlertDialog.Builder(context);

        //2) Set text for box
                builder.setTitle("Session Expired");
                builder.setMessage("Please Sign In Again");

                //This prevents the user from interacting with the UI while the box is open
                builder.setCancelable(false);

        //3) Set up Intent to move back to home Screen
                //create intent for sending user back to the home page
                Intent homePageIntent = new Intent(
                        context,
                        MainActivity.class );

                //We need to set up flags which tells android to clear the activity stack before this so users cant go backwards
                homePageIntent.setFlags(
                        //sets this the HomePatient as the new root of the tasks
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                        //clears the previous stack so users cant go back
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

        //4) Pressing OK on the messege will move user back to sign in and delete cookies
                builder.setPositiveButton("Log In", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //onClick will clear the clients cookies
                        apiCall.clearCookies();
                        //onClick will send the user back to the main activity
                        context.startActivity(homePageIntent);
                    }
                });

                //Handle Showing the diolauge box
                AlertDialog dialog = builder.create();
                dialog.show();
        }

//B) Show Spinning wheel
        public static void showSpinner(View spinner){
                spinner.setVisibility(View.VISIBLE);
        }

//C) Hide Spinning wheel
        public static void hideSpinner(View spinner){
            spinner.setVisibility(View.GONE);
        }

//D) Show Error Toast
        public static void showError(View view, String messege){
        //View in this case will refer to the root of the activities XML

        //1) Create the snackbar based on the current view you are currently in
                Snackbar snackbar = Snackbar.make(
                        view,
                        messege,
                        Snackbar.LENGTH_LONG
                );

        //2) Style the snackbar
                snackbar.setBackgroundTint(Color.parseColor("#db331d"));
                snackbar.setTextColor(Color.WHITE);

        //3) Call the snackbar
                snackbar.show();
        }

//E) Print Error to SystemLog
        public static void logError(String activity, String location, int errorCode, String error) {
                System.out.println("========================================");
                System.out.println("ERROR - " + activity);
                System.out.println("LOCATION: " + location);
                System.out.println("ERROR CODE: " + errorCode);
                System.out.println("ERROR RESPONSE: " + error);
                System.out.println("========================================");
        }



}
