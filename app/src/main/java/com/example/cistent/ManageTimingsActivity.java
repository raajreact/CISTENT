package com.example.cistent;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageTimingsActivity extends AppCompatActivity {

    private static final String TAG = "ManageTimingsActivity";

    private FirebaseFirestore db;
    private AutoCompleteTextView autoFaculty, autoDay, autoTime;
    private MaterialButton addTimingButton, clearTimingsButton;
    private RecyclerView timingsRecyclerView;
    private TimingsAdapter timingsAdapter;
    private List<String> currentTimingsList;
    private List<String> allFacultyNames;
    private Map<String, String> facultyIdMap;
    private String selectedFacultyId = null;
    private ListenerRegistration facultyListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_timings);

        db = FirebaseFirestore.getInstance();
        currentTimingsList = new ArrayList<>();
        allFacultyNames = new ArrayList<>();
        facultyIdMap = new HashMap<>();

        autoFaculty = findViewById(R.id.autoCompleteFacultyManage);
        autoDay = findViewById(R.id.autoCompleteDayManage);
        autoTime = findViewById(R.id.autoCompleteTimeManage);
        addTimingButton = findViewById(R.id.addTimingButton);
        clearTimingsButton = findViewById(R.id.clearTimingsButton);
        timingsRecyclerView = findViewById(R.id.timingsRecyclerView);

        setupRecyclerView();
        setupDayTimeDropdowns();
        fetchFacultyData();

        addTimingButton.setOnClickListener(v -> addTiming());
        clearTimingsButton.setOnClickListener(v -> clearAllTimings());
    }

    private void fetchFacultyData() {
        // FIX: Using "faculty"
        db.collection("faculty").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                allFacultyNames.clear();
                facultyIdMap.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String name = doc.getString("NAME");
                    if (name != null) {
                        allFacultyNames.add(name);
                        facultyIdMap.put(name, doc.getId());
                    }
                }
                Collections.sort(allFacultyNames);
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, allFacultyNames);
                autoFaculty.setAdapter(adapter);

                autoFaculty.setOnItemClickListener((parent, view, position, id) -> {
                    String name = (String) parent.getItemAtPosition(position);
                    selectedFacultyId = facultyIdMap.get(name);
                    listenForTimings(selectedFacultyId);
                });
            }
        });
    }

    private void listenForTimings(String id) {
        if (facultyListener != null) facultyListener.remove();
        // FIX: Using "faculty"
        facultyListener = db.collection("faculty").document(id).addSnapshotListener((doc, e) -> {
            if (e != null) return;
            if (doc != null && doc.exists()) {
                List<String> timings = (List<String>) doc.get("FREE_TIMINGS");
                if (timings == null) timings = new ArrayList<>();
                currentTimingsList = timings;
                Collections.sort(currentTimingsList);
                timingsAdapter.updateFaculty(currentTimingsList, id);
            }
        });
    }

    private void addTiming() {
        String day = autoDay.getText().toString();
        String time = autoTime.getText().toString();
        if (selectedFacultyId == null || day.isEmpty() || time.isEmpty()) return;

        String timing = day + " " + time;
        // FIX: Using "faculty"
        db.collection("faculty").document(selectedFacultyId)
                .update("FREE_TIMINGS", FieldValue.arrayUnion(timing))
                .addOnSuccessListener(v -> Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show());
    }

    private void clearAllTimings() {
        if (selectedFacultyId == null) return;
        // FIX: Using "faculty"
        db.collection("faculty").document(selectedFacultyId)
                .update("FREE_TIMINGS", new ArrayList<String>())
                .addOnSuccessListener(v -> Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show());
    }

    private void setupDayTimeDropdowns() {
        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT"};
        autoDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, days));
        String[] timeSlots = {"08:00 – 08:50", "08:50 – 09:40", "09:00 – 09:50", "09:50 – 10:40", "10:00 – 10:50", "11:00 – 11:50", "12:00 – 12:50", "14:00 – 14:50", "15:00 – 15:50", "15:50 – 16:40"};
        autoTime.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, timeSlots));
    }

    private void setupRecyclerView() {
        timingsAdapter = new TimingsAdapter(currentTimingsList, selectedFacultyId);
        timingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        timingsRecyclerView.setAdapter(timingsAdapter);
    }
}