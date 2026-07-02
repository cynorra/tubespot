package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.domain.model.Concert;

import java.util.List;

public class ConcertViewModel extends ViewModel {
    private MutableLiveData<List<Concert>> concertsLiveData = new MutableLiveData<>();

    public LiveData<List<Concert>> getConcertsLiveData() {
        return concertsLiveData;
    }

    public void loadConcerts() {
        // Fetch from Firebase (TODO: implement real fetch logic, currently returns empty)
        concertsLiveData.setValue(new java.util.ArrayList<>());
    }
}
