package com.cynorra.tubespot.presentation.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;

import com.cynorra.tubespot.domain.model.User;
import com.google.android.material.imageview.ShapeableImageView;

public class ProfileFragment extends Fragment {
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        ShapeableImageView ivProfilePicture = view.findViewById(R.id.ivProfilePicture);
        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvRoleTitle = view.findViewById(R.id.tvRoleTitle);
        View rvTopArtists = view.findViewById(R.id.rvTopArtists);

        // Hide recycler view for MVP mock, just show basic data
        if(rvTopArtists != null) {
            rvTopArtists.setVisibility(View.GONE);
        }

        com.google.firebase.auth.FirebaseUser currentUser = com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (currentUser == null) {
            tvProfileName.setText("Kullanıcı");
            return;
        }
        String currentUserId = currentUser.getUid();
        com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb().collection("users").document(currentUserId)
            .get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    String photoUrl = documentSnapshot.getString("photoUrl");
                    String role = documentSnapshot.getString("role");
                    String instrument = documentSnapshot.getString("instrument");

                    tvProfileName.setText(name != null ? name : "Kullanıcı");
                    tvRoleTitle.setText((role != null ? role : "Listener") + " • " + (instrument != null ? instrument : "Yok"));

                    if (photoUrl != null && !photoUrl.isEmpty() && getContext() != null) {
                        Glide.with(this)
                                .load(photoUrl)
                                .into(ivProfilePicture);
                    }
                }
            });
    }
}
