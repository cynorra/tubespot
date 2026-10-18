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
import java.util.ArrayList;
import java.util.List;

public class ConcertAdapter extends RecyclerView.Adapter<ConcertAdapter.ConcertViewHolder> {
    private List<Concert> concerts = new ArrayList<>();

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

        // Recycled holders keep the previous concert's "joined" look; reset it for this row.
        holder.btnCheckIn.setText(R.string.btn_checkin);
        holder.btnCheckIn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                holder.itemView.getContext().getColor(R.color.colorPrimary)));

        final boolean[] isCheckedIn = {false};
        holder.btnCheckIn.setOnClickListener(v -> {
            isCheckedIn[0] = !isCheckedIn[0];
            if (isCheckedIn[0]) {
                holder.btnCheckIn.setText(R.string.concert_going);
                holder.btnCheckIn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1DB954")));
                com.cynorra.tubespot.util.CustomToastUtil.showSuccess(v.getContext(), v.getContext().getString(R.string.concert_checked_in, concert.getName()));
            } else {
                holder.btnCheckIn.setText(R.string.btn_checkin);
                holder.btnCheckIn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(v.getContext().getColor(R.color.colorPrimary)));
            }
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
        Button btnCheckIn;

        public ConcertViewHolder(@NonNull View itemView) {
            super(itemView);
            ivConcertImage = itemView.findViewById(R.id.ivConcertImage);
            tvConcertName = itemView.findViewById(R.id.tvConcertName);
            tvConcertDetails = itemView.findViewById(R.id.tvConcertDetails);
            btnCheckIn = itemView.findViewById(R.id.btnCheckIn);
            MotionUtils.attachPressScale(itemView);
            if (btnCheckIn != null) MotionUtils.attachPressScale(btnCheckIn);
        }
    }
}
