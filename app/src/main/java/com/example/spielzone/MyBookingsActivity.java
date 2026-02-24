package com.example.spielzone;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    // Section 1: Bookings
    private RecyclerView recyclerBookings;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;

    // Section 2: Joined Games
    private RecyclerView recyclerJoinedGames;
    private GameAdapter gameAdapter; // Re-using the adapter we made earlier!
    private List<GameEvent> joinedGameList;

    private FirebaseFirestore db;
    private String myUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        db = FirebaseFirestore.getInstance();
        myUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // 1. Setup Bookings List
        recyclerBookings = findViewById(R.id.recycler_my_bookings);
        recyclerBookings.setLayoutManager(new LinearLayoutManager(this));
        bookingList = new ArrayList<>();
        bookingAdapter = new BookingAdapter(bookingList);
        recyclerBookings.setAdapter(bookingAdapter);

        // 2. Setup Joined Games List
        recyclerJoinedGames = findViewById(R.id.recycler_joined_games);
        recyclerJoinedGames.setLayoutManager(new LinearLayoutManager(this));
        joinedGameList = new ArrayList<>();
        gameAdapter = new GameAdapter(this, joinedGameList);
        recyclerJoinedGames.setAdapter(gameAdapter);

        // 3. Load Data
        loadMyBookings();
        loadJoinedGames();
    }

    private void loadMyBookings() {
        db.collection("bookings")
                .whereEqualTo("userId", myUserId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        bookingList.clear();
                        for (DocumentSnapshot doc : snapshots) {
                            Booking booking = doc.toObject(Booking.class);
                            bookingList.add(booking);
                        }
                        bookingAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void loadJoinedGames() {
        // "array-contains" is a powerful Firestore query
        db.collection("public_games")
                .whereArrayContains("joinedPlayerIds", myUserId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        joinedGameList.clear();
                        for (DocumentSnapshot doc : snapshots) {
                            GameEvent game = doc.toObject(GameEvent.class);
                            if (game != null) {
                                game.setDocumentId(doc.getId());
                                joinedGameList.add(game);
                            }
                        }
                        gameAdapter.notifyDataSetChanged();
                    }
                });
    }
}