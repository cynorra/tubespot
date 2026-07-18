package com.cynorra.tubespot.presentation.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cynorra.tubespot.R;

import java.util.ArrayList;
import java.util.List;

public class TopArtistsAdapter extends RecyclerView.Adapter<TopArtistsAdapter.ArtistViewHolder> {

    private List<String> artists = new ArrayList<>();

    public void setArtists(List<String> artists) {
        this.artists = artists != null ? artists : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ArtistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_top_artist_chip, parent, false);
        return new ArtistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtistViewHolder holder, int position) {
        holder.textView.setText(artists.get(position));
    }

    @Override
    public int getItemCount() {
        return artists.size();
    }

    static class ArtistViewHolder extends RecyclerView.ViewHolder {
        final TextView textView;

        ArtistViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = (TextView) itemView;
        }
    }
}
