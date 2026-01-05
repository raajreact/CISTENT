package com.example.cistent;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CISTENT_APP";
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private AutoCompleteTextView autoDay, autoTime, autoBlock, autoCompleteFacultyName;
    private MaterialButton findButton, findFacultyButton, manageTimingsButton;
    private MaterialButtonToggleGroup modeToggleGroup;
    private LinearLayout classroomSearchLayout, facultySearchLayout;
    private CardView facultyResultLayout;
    private TextView textFacultyName, textFacultyDept, textFacultyBlock, textFacultyRoom, textFacultyCabin;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private FreeRoomAdapter adapter;

    private List<String> allFacultyNames;
    private Map<String, DocumentSnapshot> facultyMap;
    private HashMap<String, List<String>> allRoomsMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initUI();
        initializeAllRooms();
        setupClassroomDropdowns();
        fetchFacultyData();

        // --- ADMIN RESTRICTION LOGIC ---
        String userEmail = currentUser.getEmail();
        if (userEmail != null && (
                userEmail.equals("kalyan.23mic7058@vitapstudent.ac.in") ||
                        userEmail.equals("swaroop.23mic7314@vitapstudent.ac.in"))) {
            manageTimingsButton.setVisibility(View.VISIBLE);
        } else {
            manageTimingsButton.setVisibility(View.GONE);
        }

        modeToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.classroomModeButton) {
                    classroomSearchLayout.setVisibility(View.VISIBLE);
                    facultySearchLayout.setVisibility(View.GONE);
                    facultyResultLayout.setVisibility(View.GONE);
                } else if (checkedId == R.id.facultyModeButton) {
                    classroomSearchLayout.setVisibility(View.GONE);
                    facultySearchLayout.setVisibility(View.VISIBLE);
                }
            }
        });
        modeToggleGroup.check(R.id.classroomModeButton);

        findButton.setOnClickListener(v -> findFreeClassrooms());
        findFacultyButton.setOnClickListener(v -> searchFaculty());
        manageTimingsButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ManageTimingsActivity.class)));
    }

    private void initUI() {
        autoDay = findViewById(R.id.autoCompleteDay);
        autoTime = findViewById(R.id.autoCompleteTime);
        autoBlock = findViewById(R.id.autoCompleteBlock);
        autoCompleteFacultyName = findViewById(R.id.autoCompleteFacultyName);
        findButton = findViewById(R.id.findButton);
        findFacultyButton = findViewById(R.id.findFacultyButton);
        modeToggleGroup = findViewById(R.id.modeToggleGroup);
        manageTimingsButton = findViewById(R.id.manageTimingsButton);
        classroomSearchLayout = findViewById(R.id.classroomSearchLayout);
        facultySearchLayout = findViewById(R.id.facultySearchLayout);
        facultyResultLayout = findViewById(R.id.facultyResultLayout);
        textFacultyName = findViewById(R.id.textFacultyName);
        textFacultyDept = findViewById(R.id.textFacultyDept);
        textFacultyBlock = findViewById(R.id.textFacultyBlock);
        textFacultyRoom = findViewById(R.id.textFacultyRoom);
        textFacultyCabin = findViewById(R.id.textFacultyCabin);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FreeRoomAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        allFacultyNames = new ArrayList<>();
        facultyMap = new HashMap<>();
    }

    private void fetchFacultyData() {
        db.collection("faculty").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                allFacultyNames.clear();
                facultyMap.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String name = doc.getString("NAME");
                    if (name != null) {
                        String upperName = name.trim().toUpperCase(Locale.ROOT);
                        allFacultyNames.add(name);
                        facultyMap.put(upperName, doc);
                    }
                }
                ArrayAdapter<String> facultyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, allFacultyNames);
                autoCompleteFacultyName.setAdapter(facultyAdapter);
                autoCompleteFacultyName.setOnItemClickListener((parent, view, position, id) -> {
                    String selection = (String) parent.getItemAtPosition(position);
                    displayFaculty(facultyMap.get(selection.toUpperCase(Locale.ROOT)));
                });
            }
        });
    }

    private void searchFaculty() {
        String query = autoCompleteFacultyName.getText().toString().trim().toUpperCase(Locale.ROOT);
        if (query.isEmpty()) return;
        DocumentSnapshot match = null;
        for (Map.Entry<String, DocumentSnapshot> entry : facultyMap.entrySet()) {
            if (entry.getKey().contains(query)) {
                match = entry.getValue();
                break;
            }
        }
        if (match != null) displayFaculty(match);
        else Toast.makeText(this, "No matching faculty found", Toast.LENGTH_SHORT).show();
    }

    private void displayFaculty(DocumentSnapshot doc) {
        if (doc == null) return;
        textFacultyName.setText(doc.getString("NAME"));
        textFacultyDept.setText(doc.getString("DEPT"));
        textFacultyBlock.setText("Block: " + doc.getString("BLOCK"));
        textFacultyRoom.setText("Room: " + doc.getString("ROOM"));
        String cabin = doc.getString("CABIN NO");
        textFacultyCabin.setText("Cabin: " + (cabin != null ? cabin : "N/A"));
        textFacultyCabin.setVisibility(View.VISIBLE);
        facultyResultLayout.setVisibility(View.VISIBLE);
    }

    private void findFreeClassrooms() {
        String day = autoDay.getText().toString();
        String time = autoTime.getText().toString();
        String block = autoBlock.getText().toString();
        if (day.isEmpty() || time.isEmpty() || block.isEmpty()) return;
        progressBar.setVisibility(View.VISIBLE);
        db.collection("all_bookings").whereEqualTo("Day", day).whereEqualTo("Time Slot", time).whereEqualTo("Block", block).get().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                HashSet<String> booked = new HashSet<>();
                for (DocumentSnapshot d : task.getResult()) { booked.add(d.getString("Room No")); }
                List<String> free = new ArrayList<>();
                List<String> master = allRoomsMap.get(block);
                if (master != null) { for (String r : master) { if (!booked.contains(r)) free.add(block + " " + r); } }
                Collections.sort(free);
                adapter.updateData(free);
            }
        });
    }

    private void initializeAllRooms() {
        allRoomsMap = new HashMap<>();
        List<String> cb = new ArrayList<>(); for (int i = 101; i < 130; i++) cb.add(String.valueOf(i)); allRoomsMap.put("CB", cb);
        List<String> ab1 = new ArrayList<>(); for (int i = 101; i < 120; i++) ab1.add(String.valueOf(i)); allRoomsMap.put("AB1", ab1);
    }

    private void setupClassroomDropdowns() {
        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT"};
        autoDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, days));
        String[] slots = {"08:00 – 08:50", "08:50 – 09:40", "09:00 – 09:50", "09:50 – 10:40", "10:00 – 10:50"};
        autoTime.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, slots));
        String[] blocks = {"CB", "AB1", "AB2", "TH"};
        autoBlock.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, blocks));
    }
}