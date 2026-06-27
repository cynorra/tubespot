package com.cynorra.tubespot.presentation.collab;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.model.User;
import java.util.ArrayList;
import java.util.List;

public class CollabViewModel extends ViewModel {
    private final MutableLiveData<List<User>> collabUsersLiveData = new MutableLiveData<>();

    public LiveData<List<User>> getCollabUsersLiveData() {
        return collabUsersLiveData;
    }

    public void loadCollabUsers() {
        // Mock data
        List<User> mockList = new ArrayList<>();
        collabUsersLiveData.setValue(mockList);
    }
}
