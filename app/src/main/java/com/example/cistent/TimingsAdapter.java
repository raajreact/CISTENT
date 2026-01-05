package com.example.cistent;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class TimingsAdapter extends RecyclerView.Adapter<TimingsAdapter.TimingViewHolder> {

    private List<String> timings;
    private String facultyId;
    private FirebaseFirestore db;

    public TimingsAdapter(List<String> timings, String facultyId) {
        this.timings = timings;
        this.facultyId = facultyId;
        db = FirebaseFirestore.getInstance();
    }

    public void updateFaculty(List<String> timings, String facultyId) {
        this.timings = timings;
        this.facultyId = facultyId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TimingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timing, parent, false);
        return new TimingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimingViewHolder holder, int position) {
        String timing = timings.get(position);
        holder.textTiming.setText(timing);
        holder.deleteBtn.setOnClickListener(v -> {
            if (facultyId != null) {
                // FIX: Using "faculty"
                db.collection("faculty").document(facultyId)
                        .update("FREE_TIMINGS", FieldValue.arrayRemove(timing));
            }
        });
    }

    @Override
    public int getItemCount() { return timings.size(); }

    static class TimingViewHolder extends RecyclerView.ViewHolder {
        TextView textTiming;
        ImageButton deleteBtn;
        public TimingViewHolder(@NonNull View itemView) {
            super(itemView);
            textTiming = itemView.findViewById(R.id.textTiming);
            deleteBtn = itemView.findViewById(R.id.deleteTimingButton);
        }
    }
}