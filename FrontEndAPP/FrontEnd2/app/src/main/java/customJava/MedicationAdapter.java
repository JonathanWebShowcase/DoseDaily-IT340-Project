package customJava;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;

import androidx.recyclerview.widget.RecyclerView;

import com.example.dosedaily.R;
import com.example.dosedaily.caregiverDetails;
import com.example.dosedaily.medicationDetails;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

/*
====================================================================================================
                                NOTES - RecycleViews
        -This was easily my biggest hurdle when trying to implement this section of my feature so
    I want to take notes on RecycleViews

    -At its core it will take a predefined XML and treat it like an empty card that will be filled with data
    -To do this we need to have a class like this one that will represent each of the cards we want to represent

    - the adapter is the most important part of the Recycelr View process, It takes the existing ArrayList that
    holds all the objects you made of the items you want to display
    Then it will take that data and turn it into the card and shove it on the recycler view




====================================================================================================
 */


//Extend tells Java that this class will build off of their built in RecyclerView Class so alot of
//The methods we have within here are actually that
public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder>{


//1) This holds all the different medications that we built earlier
        ArrayList<Medication> medicationList;

        Context context;

        //we need a boolean to decide if the account is a caregiver or not
        private boolean isCaregiver;

//2) A constructuer is used to feed in an ArrayList and apply it to the object so we can use it throughout the script
        //  EXAMPLE:    medicationAdapter = new MedicationAdapter(medicationList);
        public MedicationAdapter(Context context, ArrayList<Medication> medicationList, boolean isCaregiver) {
                //This will allow us to grab info from the current activity in order to move them to the next late in onBind
                this.context = context;
                //This gives us a reference to the ArrrayList of objects
                this.medicationList = medicationList;
                //decides if the Recycelr view is meant for caregiver or patient for different Intents
                this.isCaregiver = isCaregiver;
        }

//3) This is what actually makes a New card BASED on the XML template you gave it earlier
        @NonNull
        @Override
        public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        /*
            LayoutInflator is what takes the XML template and gives you references to this new card
            Then with the new card we have properties of the widget we can actually manipulate

            This will return an empty card that now we can use the onBindViewHolder to add data to it
         */
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.card_item, parent, false);

                return new MedicationViewHolder(view);
        }

//4) This creates an object out of every single one of the cards you created in the step above,
    //this allows us to access its data and change it later on
        public static class MedicationViewHolder extends RecyclerView.ViewHolder {
                ImageView medicationIcon;
                TextView medicationName;
                TextView medicationTiming;
                MaterialCardView medicationCard;
                TextView medicationStatus;


        //Constructor to make classes based on the XML we feed into it
                public MedicationViewHolder(@NonNull View itemView) {
                    super(itemView);
        //Assigns the object variables with references to the XML ID;s we will be manipulating later
                        medicationIcon = itemView.findViewById(R.id.adherenceIcon);
                        medicationName = itemView.findViewById(R.id.medicationName);
                        medicationTiming = itemView.findViewById(R.id.medicationTiming);
                        medicationCard = itemView.findViewById(R.id.medicationCard);
                        medicationStatus = itemView.findViewById(R.id.medicationStatus);
                }
        }

//5) Takes the Objects made above in MedicationViewHolder and actually fills them with data from what we have
        //Holder is the Object of the card
        //position is the location of the item in ArrayList medicationList
        @Override
        public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        //1) Get the data from the current ArrayList item for medication class
                Medication medication = medicationList.get(position);

        //2) These two are based on the XML IDs we set up in the card template
                holder.medicationName.setText(medication.getName());
                holder.medicationTiming.setText(convertTime(medication.getTime()));

        //3) Load the drawable using the icon name from the database and matching it to inside drawable
                int iconResource = holder.itemView.getContext()
                        .getResources()
                        .getIdentifier(
                                medication.getIcon(),
                                "drawable",
                                holder.itemView.getContext().getPackageName()
                        );

                if (iconResource != 0) {
                    holder.medicationIcon.setImageResource(iconResource);
                }

        //4) Decide card color based on incoming JSON
                //looks at the medication object taken value to see if its "1" for taken
                if (medication.getTaken().equals("1")) {
                //set the ViewHolder object to the right color
                        holder.medicationCard.setCardBackgroundColor(
                                Color.parseColor("#5bb821")
                        );
                //set the ViewHolder object text to the right string and text
                        holder.medicationStatus.setText("TAKEN");
                        holder.medicationStatus.setTextColor(
                                Color.parseColor("#ffffff")
                        );
                //if it's not default to gray
                } else {
                //set the ViewHolder object to the right color
                        holder.medicationCard.setCardBackgroundColor(
                                Color.parseColor("#e6e6e6")
                        );
                //set the ViewHolder object text to the right string and text
                        holder.medicationStatus.setText("SCHEDULED");
                        holder.medicationStatus.setTextColor(Color.DKGRAY);
                }

        //5) Add an onClick event to every one of the cards we make
                holder.itemView.setOnClickListener(v -> {
                //1) Decide what type of account is trying to make the recycle view
                        //empty intent to populate
                        Intent intent;

                        if(isCaregiver){
                        //if the account is a caregiver
                                intent = new Intent(context, caregiverDetails.class);
                        //place medication ID in the extra
                                intent.putExtra("medicationID", medication.getId());
                        }
                        else{
                        //else the account is a patient
                                intent = new Intent(context, medicationDetails.class);
                        //place medication ID in the extra
                                intent.putExtra("medicationID", medication.getId());
                        }

                //2) now we actually need to move it but we need to add context in from of it to tell it
                    //it is moving from the context of the current activity you are in
                         context.startActivity(intent);
                });
        }

//6) Returns the number of medication records
        @Override
        public int getItemCount() {
            return medicationList.size();
        }


        public void updateMedications(ArrayList<Medication> newList) {

            medicationList = new ArrayList<>(newList);

            notifyDataSetChanged();
        }

//Function we are reusing from addMedication to display proper time

        public String convertTime(String time) {

            // Split the time into hours and minutes
            String[] timeParts = time.split(":");

            // Convert both values into integers
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            // Pass them into your existing formatter
            return formatTime(hour, minute);
        }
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
}
