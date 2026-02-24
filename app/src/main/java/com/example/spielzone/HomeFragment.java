package com.example.spielzone;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private VenueAdapter adapter;

    // TWO Lists
    private List<Venue> allVenues; // Keeps the master copy
    private List<Venue> displayList; // What is currently shown

    private FirebaseFirestore db;

    // Filter Buttons
    private Button btnAll, btnFootball, btnBadminton, btnCricket;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        db = FirebaseFirestore.getInstance();

        // Initialize Lists
        allVenues = new ArrayList<>();
        displayList = new ArrayList<>();

        // Setup Recycler
        recyclerView = view.findViewById(R.id.recycler_venues);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VenueAdapter(getContext(), displayList);
        recyclerView.setAdapter(adapter);

        // Setup Filter Buttons
        btnAll = view.findViewById(R.id.btnFilterAll);
        btnFootball = view.findViewById(R.id.btnFilterFootball);
        btnBadminton = view.findViewById(R.id.btnFilterBadminton);
        btnCricket = view.findViewById(R.id.btnFilterCricket);

        // Set Click Listeners
        btnAll.setOnClickListener(v -> filter("All", btnAll));
        btnFootball.setOnClickListener(v -> filter("Football", btnFootball));
        btnBadminton.setOnClickListener(v -> filter("Badminton", btnBadminton));
        btnCricket.setOnClickListener(v -> filter("Cricket", btnCricket));

        loadVenues();

        return view;
    }

    private void loadVenues() {
        db.collection("venues").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        allVenues.clear();
                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            Venue venue = document.toObject(Venue.class);
                            if (venue != null) {
                                venue.setDocumentId(document.getId());
                                allVenues.add(venue);
                            }
                        }
                        // Initially, show ALL
                        filter("All", btnAll);
                    }
                });
    }

    private void filter(String sportType, Button selectedButton) {
        // 1. Clear current view
        displayList.clear();

        // 2. Filter logic
        if (sportType.equals("All")) {
            displayList.addAll(allVenues);
        } else {
            for (Venue v : allVenues) {
                // Check if the sport name matches (Case insensitive is safer)
                if (v.getSport().equalsIgnoreCase(sportType)) {
                    displayList.add(v);
                }
            }
        }

        // 3. Update Adapter
        adapter.updateList(displayList);

        // 4. Update Button Colors (Visual Feedback)
        resetButtonColors();
        selectedButton.setBackgroundColor(Color.BLACK); // Active
    }

    private void resetButtonColors() {
        int greyColor = Color.parseColor("#777777");
        btnAll.setBackgroundColor(greyColor);
        btnFootball.setBackgroundColor(greyColor);
        btnBadminton.setBackgroundColor(greyColor);
        btnCricket.setBackgroundColor(greyColor);
    }
}