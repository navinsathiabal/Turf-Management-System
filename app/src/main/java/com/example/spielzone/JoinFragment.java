package com.example.spielzone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class JoinFragment extends Fragment {

    private RecyclerView recyclerView;
    private GameAdapter adapter;
    private List<GameEvent> gameList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_join, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerView = view.findViewById(R.id.recycler_games);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        gameList = new ArrayList<>();
        adapter = new GameAdapter(getContext(), gameList);
        recyclerView.setAdapter(adapter);

        listenForGames();

        return view;
    }

    private void listenForGames() {
        // REAL-TIME LISTENER
        db.collection("public_games")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    if (value != null) {
                        gameList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            GameEvent game = doc.toObject(GameEvent.class);
                            if (game != null) {
                                game.setDocumentId(doc.getId());
                                gameList.add(game);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}