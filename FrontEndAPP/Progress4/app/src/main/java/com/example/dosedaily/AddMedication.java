package com.example.dosedaily;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddMedication extends AppCompatActivity {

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

        //We need to call this here so its ready. This method will initiate a listener on the spinner that handles calling the method when it changes
        populateDoses();

    }
    //Initialize variables for containers I need
    Spinner frequencySpinnerWidget;
    LinearLayout doseOneCont;
    LinearLayout doseTwoCont;
    LinearLayout doseThreeCont;

    //method for opening the alert box that prompts user for image or camera
    public void imagePrompt(View view){
        System.out.println("Called image Prompt FUnction");

        /*
            TESTER CODE TO DELETE LATER
         */

        new AlertDialog.Builder(this)
                .setTitle("Add Medication Photo")
                .setItems(R.array.photo_options, new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {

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

    //Method that determines how many of the dose buttons there are on the screen
    public void populateDoses(){
        //tell java to listen to the OnItemSelectedListener for the spinner which only runs when the item inside the spinner has been changed
        //The AdapterView is a built in thing within java for android that gives us methods we need to make things happen. By using new we are creating an instance of this without needing a variable of it
        frequencySpinnerWidget.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                //AdapterView<?> decides which of the items was selected
                //position will hold the array value of the item selected

                //assign the value of what the user selected here, +1 because arrays start at 0
                int medFrequency;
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

    //Method for changing the amount of buttons on screen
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


}
