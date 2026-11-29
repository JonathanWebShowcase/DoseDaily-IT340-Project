package customJava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.dosedaily.R;

import java.util.ArrayList;

public class MedicationIconAdapter extends RecyclerView.Adapter<MedicationIconAdapter.IconViewHolder> {
    ArrayList<MedicationIcon> icons;
    String selectedIcon;

    public MedicationIconAdapter(ArrayList<MedicationIcon> icons, String selectedIcon) {
        this.icons = icons;
        this.selectedIcon = selectedIcon;
    }

    public class IconViewHolder extends RecyclerView.ViewHolder {

        FrameLayout iconContainer;
        ImageView medicationIcon;

        public IconViewHolder(View itemView) {
            super(itemView);

            iconContainer = itemView.findViewById(R.id.iconContainer);
            medicationIcon = itemView.findViewById(R.id.medicationIcon);
        }
    }

    @Override
    public IconViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.medication_icon_item, parent, false);

        return new IconViewHolder(view);
    }

    @Override
    public void onBindViewHolder(IconViewHolder holder, int position) {

        MedicationIcon icon = icons.get(position);

        holder.medicationIcon.setImageResource(icon.imageResource);

        if (icon.name.equals(selectedIcon)) {
            holder.iconContainer.setBackgroundResource(R.drawable.icon_selected);
        } else {
            holder.iconContainer.setBackgroundResource(R.drawable.icon_unselected);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                selectedIcon = icon.name;

                notifyDataSetChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return icons.size();
    }

    public String getSelectedIcon() {
        return selectedIcon;
    }
}
