package com.cynorra.tubespot.presentation.match;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.model.Match;
import java.util.ArrayList;
import java.util.List;

public class MatchViewModel extends ViewModel {
    private final MutableLiveData<List<Match>> matchesLiveData = new MutableLiveData<>();

    public LiveData<List<Match>> getMatchesLiveData() {
        return matchesLiveData;
    }

    public void loadMatches() {
        // Mock data for Match
        List<Match> mockList = new ArrayList<>();
        matchesLiveData.setValue(mockList);
    }
}
