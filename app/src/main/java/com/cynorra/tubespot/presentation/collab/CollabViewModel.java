package com.cynorra.tubespot.presentation.collab;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.User;

import java.util.List;

public class CollabViewModel extends ViewModel {
    private MutableLiveData<List<User>> collabsLiveData = new MutableLiveData<>();

    private com.cynorra.tubespot.data.repository.FirebaseRepository repository;

    public CollabViewModel() {
        repository = new com.cynorra.tubespot.data.repository.FirebaseRepository();
    }

    public LiveData<List<User>> getCollabsLiveData() {
        return collabsLiveData;
    }

    public void loadCollabs() {
        repository.fetchCollabs(
            users -> collabsLiveData.postValue(users),
            error -> {
                // Handle error or just post empty list
                collabsLiveData.postValue(new java.util.ArrayList<>());
            }
        );
    }
}
