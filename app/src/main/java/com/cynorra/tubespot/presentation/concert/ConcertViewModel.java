package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.model.Concert;
import java.util.ArrayList;
import java.util.List;

public class ConcertViewModel extends ViewModel {
    private final MutableLiveData<List<Concert>> concertsLiveData = new MutableLiveData<>();

    public LiveData<List<Concert>> getConcertsLiveData() {
        return concertsLiveData;
    }

    public void loadConcerts() {
        // Mock data
        List<Concert> mockList = new ArrayList<>();
        concertsLiveData.setValue(mockList);
    }
}
