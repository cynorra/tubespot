package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.Concert;

import java.util.List;

public class ConcertViewModel extends ViewModel {
    private MutableLiveData<List<Concert>> concertsLiveData = new MutableLiveData<>();

    private com.cynorra.tubespot.data.repository.FirebaseRepository repository;

    public ConcertViewModel() {
        repository = new com.cynorra.tubespot.data.repository.FirebaseRepository();
    }

    public LiveData<List<Concert>> getConcertsLiveData() {
        return concertsLiveData;
    }

    public void loadConcerts() {
        repository.fetchConcerts(
            concerts -> concertsLiveData.postValue(concerts),
            error -> {
                // Handle error or just post empty list
                concertsLiveData.postValue(new java.util.ArrayList<>());
            }
        );
    }
}
