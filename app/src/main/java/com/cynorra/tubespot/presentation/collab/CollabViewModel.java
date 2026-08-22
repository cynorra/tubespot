package com.cynorra.tubespot.presentation.collab;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.repository.FirebaseRepository;
import com.cynorra.tubespot.domain.model.User;

import java.util.ArrayList;
import java.util.List;

public class CollabViewModel extends ViewModel {
    private final MutableLiveData<List<User>> collabsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final FirebaseRepository repository = new FirebaseRepository();

    public LiveData<List<User>> getCollabsLiveData() {
        return collabsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    private List<User> allCollabs = new ArrayList<>();
    private String selectedInstrument = "Tümü";

    public void loadCollabs() {
        loadingLiveData.setValue(true);
        repository.fetchCollabs(
                users -> {
                    allCollabs = users != null ? users : new ArrayList<>();
                    loadingLiveData.postValue(false);
                    applyFilter();
                },
                error -> {
                    allCollabs = new ArrayList<>();
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error != null ? error.getMessage() : null);
                    collabsLiveData.postValue(new ArrayList<>());
                }
        );
    }

    public void filterByInstrument(String instrument) {
        this.selectedInstrument = instrument != null ? instrument : "Tümü";
        applyFilter();
    }

    private void applyFilter() {
        if (selectedInstrument == null || "Tümü".equalsIgnoreCase(selectedInstrument) || selectedInstrument.isEmpty()) {
            collabsLiveData.postValue(allCollabs);
            return;
        }

        List<User> filtered = new ArrayList<>();
        for (User user : allCollabs) {
            if (user.getInstrument() != null && user.getInstrument().toLowerCase(java.util.Locale.ROOT).contains(selectedInstrument.toLowerCase(java.util.Locale.ROOT))) {
                filtered.add(user);
            }
        }
        collabsLiveData.postValue(filtered);
    }
}
