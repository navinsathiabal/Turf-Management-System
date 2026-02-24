package com.example.spielzone;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private Context context;
    private List<GameEvent> gameList;
    private String currentUserId;

    public GameAdapter(Context context, List<GameEvent> gameList) {
        this.context = context;
        this.gameList = gameList;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GameEvent game = gameList.get(position);

        holder.tvTitle.setText(game.getSport() + " @ " + game.getVenueName());
        holder.tvTime.setText(game.getDate() + " at " + game.getTime());

        // Calculate slots
        int currentPlayers = (game.getJoinedPlayerIds() != null) ? game.getJoinedPlayerIds().size() : 0;
        holder.tvSlots.setText("Slots: " + currentPlayers + "/" + game.getMaxPlayers());

        // LOGIC: Check if I already joined
        if (game.getJoinedPlayerIds() != null && game.getJoinedPlayerIds().contains(currentUserId)) {
            holder.btnJoin.setText("JOINED");
            holder.btnJoin.setEnabled(false); // Disable button
            holder.btnJoin.setBackgroundColor(0xFF888888); // Gray color
        } else if (currentPlayers >= game.getMaxPlayers()) {
            holder.btnJoin.setText("FULL");
            holder.btnJoin.setEnabled(false);
        } else {
            holder.btnJoin.setText("JOIN");
            holder.btnJoin.setEnabled(true);
            holder.btnJoin.setBackgroundColor(0xFFFF6200); // Orange color

            // Handle Join Click
            holder.btnJoin.setOnClickListener(v -> {
                joinGame(game.getDocumentId());
            });
        }
    }

    private void joinGame(String gameId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Atomically add unique User ID to the array in Firestore
        db.collection("public_games").document(gameId)
                .update("joinedPlayerIds", FieldValue.arrayUnion(currentUserId))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "You joined the game!", Toast.LENGTH_SHORT).show();
                    // The screen will refresh automatically in the Fragment logic
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Error joining", Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvSlots;
        Button btnJoin;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvGameTitle);
            tvTime = itemView.findViewById(R.id.tvGameTime);
            tvSlots = itemView.findViewById(R.id.tvSlots);
            btnJoin = itemView.findViewById(R.id.btnJoinGame);
        }
    }
}