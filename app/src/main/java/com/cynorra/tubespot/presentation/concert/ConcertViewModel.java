package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.repository.FirebaseRepository;
import com.cynorra.tubespot.domain.model.Concert;

import java.util.ArrayList;
import java.util.List;

public class ConcertViewModel extends ViewModel {
    private final MutableLiveData<List<Concert>> concertsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private final FirebaseRepository repository = new FirebaseRepository();

    public LiveData<List<Concert>> getConcertsLiveData() {
        return concertsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadConcerts() {
        loadingLiveData.setValue(true);
        repository.fetchConcerts(
                concerts -> {
                    loadingLiveData.postValue(false);
                    concertsLiveData.postValue(concerts);
                },
                error -> {
                    loadingLiveData.postValue(false);
                    errorLiveData.postValue(error != null ? error.getMessage() : null);
                    concertsLiveData.postValue(new ArrayList<>());
                }
        );
    }
}
