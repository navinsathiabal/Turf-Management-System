package com.example.spielzone;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Google Material Design Imports
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    private TextView tvVenueName;
    private CalendarView calendarView;
    private Spinner spinnerTime;
    private CheckBox cbPublicGame;
    private Button btnConfirmBooking;

    // NEW: Variables for the "Friends" input
    private TextInputLayout inputLayoutFriends;
    private TextInputEditText etFriendsCount;

    // Data variables
    private String venueId, venueName, selectedDate;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        tvVenueName = findViewById(R.id.tvBookingVenueName);
        calendarView = findViewById(R.id.calendarView);
        spinnerTime = findViewById(R.id.spinnerTime);
        cbPublicGame = findViewById(R.id.cbPublicGame);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        // Initialize the new "Friends" inputs
        inputLayoutFriends = findViewById(R.id.inputLayoutFriends);
        etFriendsCount = findViewById(R.id.etFriendsCount);

        // Get Intent Data
        venueId = getIntent().getStringExtra("venueId");
        venueName = getIntent().getStringExtra("venueName");
        tvVenueName.setText("Book: " + venueName);

        // Setup Time Spinner
        String[] timeSlots = {"6:00 PM - 7:00 PM", "7:00 PM - 8:00 PM", "8:00 PM - 9:00 PM", "9:00 PM - 10:00 PM"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, timeSlots);
        spinnerTime.setAdapter(adapter);

        // Setup Calendar
        calendarView.setMinDate(System.currentTimeMillis());
        long date = calendarView.getDate();
        selectedDate = android.text.format.DateFormat.format("dd/MM/yyyy", new java.util.Date(date)).toString();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
        });

        // TOGGLE LOGIC: Show/Hide the friends input when checkbox changes
        cbPublicGame.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                inputLayoutFriends.setVisibility(View.VISIBLE);
            } else {
                inputLayoutFriends.setVisibility(View.GONE);
                etFriendsCount.setText("0"); // Reset to 0
            }
        });

        // HANDLE BOOKING CLICK
        btnConfirmBooking.setOnClickListener(v -> {
            saveBooking();
        });
    }

    private void saveBooking() {
        String selectedTime = spinnerTime.getSelectedItem().toString();
        String userId = mAuth.getCurrentUser().getUid();

        // DISABLE button so they can't double click
        btnConfirmBooking.setEnabled(false);
        btnConfirmBooking.setText("Checking Availability...");

        // CRITICAL: Check if this slot is already taken in the database
        db.collection("bookings")
                .whereEqualTo("venueId", venueId)
                .whereEqualTo("date", selectedDate)
                .whereEqualTo("time", selectedTime)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    // If the list is NOT empty, it means a booking exists!
                    if (!querySnapshot.isEmpty()) {
                        Toast.makeText(this, "Slot already booked! Please choose another time.", Toast.LENGTH_LONG).show();

                        // Re-enable button so they can try again
                        btnConfirmBooking.setEnabled(true);
                        btnConfirmBooking.setText("Confirm Booking");
                    } else {
                        // SLOT IS FREE! Proceed to save.
                        proceedToSave(userId, selectedTime);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error checking availability", Toast.LENGTH_SHORT).show();
                    btnConfirmBooking.setEnabled(true);
                    btnConfirmBooking.setText("Confirm Booking");
                });
    }

    // Move the actual saving logic to this helper method
    private void proceedToSave(String userId, String selectedTime) {
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("venueId", venueId);
        bookingData.put("venueName", venueName);
        bookingData.put("userId", userId);
        bookingData.put("date", selectedDate);
        bookingData.put("time", selectedTime);
        bookingData.put("timestamp", System.currentTimeMillis());

        db.collection("bookings").add(bookingData)
                .addOnSuccessListener(documentReference -> {
                    if (cbPublicGame.isChecked()) {
                        createPublicGame(userId, selectedDate, selectedTime);
                    } else {
                        Toast.makeText(this, "Booking Confirmed!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Booking Failed", Toast.LENGTH_SHORT).show();
                    btnConfirmBooking.setEnabled(true);
                });
    }

    private void createPublicGame(String userId, String date, String time) {
        // 1. Get number of friends
        String friendsText = etFriendsCount.getText().toString();
        if (friendsText.isEmpty()) friendsText = "0";
        int friendsCount = Integer.parseInt(friendsText);

        if (friendsCount > 9) {
            Toast.makeText(this, "Too many friends for this sport!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> gameData = new HashMap<>();
        gameData.put("hostId", userId);
        gameData.put("venueName", venueName);
        gameData.put("date", date);
        gameData.put("time", time);
        gameData.put("sport", "Football");
        gameData.put("maxPlayers", 10);

        // 2. Add Host + Friends to the list
        ArrayList<String> players = new ArrayList<>();
        players.add(userId); // Add Host

        // Add Placeholders for Friends
        for (int i = 0; i < friendsCount; i++) {
            players.add(userId + "_friend_" + (i+1));
        }

        gameData.put("joinedPlayerIds", players);

        db.collection("public_games").add(gameData)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Booking & Public Game Created!", Toast.LENGTH_LONG).show();
                    finish();
                });
    }
}