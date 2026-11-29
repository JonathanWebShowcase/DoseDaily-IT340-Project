package customJava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;

import androidx.recyclerview.widget.RecyclerView;

import com.example.dosedaily.R;

import java.util.ArrayList;


public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder>{


    // Holds the medication records that will be displayed
    ArrayList<Medication> medicationList;

    // Constructor
    public MedicationAdapter(ArrayList<Medication> medicationList) {
        this.medicationList = medicationList;
    }

    // Creates the individual card views
    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_item, parent, false);

        return new MedicationViewHolder(view);
    }

    // Connects medication data to the card views
    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {

        Medication medication = medicationList.get(position);

        holder.medicationName.setText(medication.getName());
        holder.medicationTiming.setText(medication.getTime());

        // Load the drawable using the icon name from the database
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
    }

    // Returns the number of medication records
    @Override
    public int getItemCount() {
        return medicationList.size();
    }

    // Holds references to the views inside each card
    public static class MedicationViewHolder extends RecyclerView.ViewHolder {

        ImageView medicationIcon;
        TextView medicationName;
        TextView medicationTiming;

        public MedicationViewHolder(@NonNull View itemView) {
            super(itemView);

            medicationIcon = itemView.findViewById(R.id.adherenceIcon);
            medicationName = itemView.findViewById(R.id.medicationName);
            medicationTiming = itemView.findViewById(R.id.medicationTiming);
        }
    }

    public void updateMedications(ArrayList<Medication> newList) {

        medicationList = new ArrayList<>(newList);

        notifyDataSetChanged();
    }
}
