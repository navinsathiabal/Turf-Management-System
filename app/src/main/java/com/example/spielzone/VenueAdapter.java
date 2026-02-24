package com.example.spielzone;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class VenueAdapter extends RecyclerView.Adapter<VenueAdapter.VenueViewHolder> {

    private Context context;
    private List<Venue> venueList;

    // Constructor
    public VenueAdapter(Context context, List<Venue> venueList) {
        this.context = context;
        this.venueList = venueList;
    }

    @NonNull
    @Override
    public VenueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This tells the adapter which layout XML to use for each item
        View view = LayoutInflater.from(context).inflate(R.layout.item_venue, parent, false);
        return new VenueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VenueViewHolder holder, int position) {
        Venue venue = venueList.get(position);

        holder.tvName.setText(venue.getName());
        holder.tvSport.setText(venue.getSport());
        holder.tvPrice.setText("Rs. " + venue.getPrice() + "/hr");

        Glide.with(context)
                .load(venue.getImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imgVenue);

        // NEW: Handle Click
        holder.itemView.setOnClickListener(v -> {
            // Create an Intent to start the Booking Activity
            android.content.Intent intent = new android.content.Intent(context, BookingActivity.class);

            // Pass the Venue data to the next screen
            intent.putExtra("venueId", venue.getDocumentId());
            intent.putExtra("venueName", venue.getName());
            intent.putExtra("venuePrice", venue.getPrice());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return venueList.size();
    }

    // This inner class holds the UI elements for ONE item
    public static class VenueViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSport, tvPrice;
        ImageView imgVenue;

        public VenueViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvVenueName);
            tvSport = itemView.findViewById(R.id.tvSportType);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            imgVenue = itemView.findViewById(R.id.imgVenue);
        }
    }
    // Helper method to update the list dynamically
    public void updateList(List<Venue> newList) {
        this.venueList = newList;
        notifyDataSetChanged(); // Refreshes the UI instantly
    }
}