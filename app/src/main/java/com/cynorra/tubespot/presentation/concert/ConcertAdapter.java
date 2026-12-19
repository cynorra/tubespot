package com.cynorra.tubespot.presentation.concert;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.Concert;
import com.cynorra.tubespot.util.MotionUtils;
import com.cynorra.tubespot.util.ConcertCheckInManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConcertAdapter extends RecyclerView.Adapter<ConcertAdapter.ConcertViewHolder> {
    public interface OnCheckInClickListener {
        void onCheckInClick(Concert concert, ConcertCheckInManager.Stats stats);
    }

    private List<Concert> concerts = new ArrayList<>();
    private Map<String, ConcertCheckInManager.Stats> stats = new HashMap<>();
    private OnCheckInClickListener checkInListener;

    public void setOnCheckInClickListener(OnCheckInClickListener l) {
        this.checkInListener = l;
    }

    public List<Concert> getConcerts() {
        return concerts;
    }

    public void setStats(Map<String, ConcertCheckInManager.Stats> stats) {
        this.stats = stats != null ? stats : new HashMap<>();
        notifyDataSetChanged();
    }

    public void setConcerts(List<Concert> concerts) {
        this.concerts = concerts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConcertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_concert, parent, false);
        return new ConcertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConcertViewHolder holder, int position) {
        Concert concert = concerts.get(position);
        holder.tvConcertName.setText(concert.getName());
        
        String details = (concert.getArtistName() != null && !concert.getArtistName().isEmpty() ? concert.getArtistName() + " • " : "")
                + concert.getDate() + (concert.getVenue() != null && !concert.getVenue().isEmpty() ? "\n" + concert.getVenue() : "");
        holder.tvConcertDetails.setText(details);

        if (concert.getImageUrl() != null && !concert.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(concert.getImageUrl())
                    .into(holder.ivConcertImage);
        }

        android.content.Context ctx = holder.itemView.getContext();
        ConcertCheckInManager.Stats st = stats.get(concert.getId());
        boolean mine = st != null && st.myVibe != null;

        if (st != null && st.count > 0) {
            int top = st.topVibeIndex();
            String emoji = top >= 0 ? ConcertCheckInManager.VIBE_EMOJI[top] + " " : "";
            holder.tvVibeStats.setText(emoji + ctx.getResources().getQuantityString(
                    R.plurals.concert_checked_in_count, st.count, st.count));
            holder.tvVibeStats.setVisibility(View.VISIBLE);
        } else {
            holder.tvVibeStats.setVisibility(View.GONE);
        }

        // Recycled holders keep the previous concert's look; always set both states explicitly.
        if (mine) {
            int vi = ConcertCheckInManager.vibeIndex(st.myVibe);
            String emoji = vi >= 0 ? " " + ConcertCheckInManager.VIBE_EMOJI[vi] : "";
            holder.btnCheckIn.setText(ctx.getString(R.string.concert_going) + emoji);
            holder.btnCheckIn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#1DB954")));
        } else {
            holder.btnCheckIn.setText(R.string.btn_checkin);
            holder.btnCheckIn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ctx.getColor(R.color.colorPrimary)));
        }

        final ConcertCheckInManager.Stats clickStats = st;
        holder.btnCheckIn.setOnClickListener(v -> {
            if (checkInListener != null) checkInListener.onCheckInClick(concert, clickStats);
        });
    }

    @Override
    public int getItemCount() {
        return concerts.size();
    }

    static class ConcertViewHolder extends RecyclerView.ViewHolder {
        ImageView ivConcertImage;
        TextView tvConcertName;
        TextView tvConcertDetails;
        TextView tvVibeStats;
        Button btnCheckIn;

        public ConcertViewHolder(@NonNull View itemView) {
            super(itemView);
            ivConcertImage = itemView.findViewById(R.id.ivConcertImage);
            tvConcertName = itemView.findViewById(R.id.tvConcertName);
            tvConcertDetails = itemView.findViewById(R.id.tvConcertDetails);
            tvVibeStats = itemView.findViewById(R.id.tvVibeStats);
            btnCheckIn = itemView.findViewById(R.id.btnCheckIn);
            MotionUtils.attachPressScale(itemView);
            if (btnCheckIn != null) MotionUtils.attachPressScale(btnCheckIn);
        }
    }
}
