package com.cynorra.tubespot.presentation.collab;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.User;

import java.util.List;

public class CollabViewModel extends ViewModel {
    private MutableLiveData<List<User>> collabsLiveData = new MutableLiveData<>();

    public LiveData<List<User>> getCollabsLiveData() {
        return collabsLiveData;
    }

    public void loadCollabs() {
        // Fetch from Firebase (TODO: implement real fetch logic, currently returns empty)
        collabsLiveData.setValue(new java.util.ArrayList<>());
    }
}
