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
    private static final String FILTER_ALL = "all";

    /** Stored instrument names (older profiles are Turkish) that each filter key should match. */
    private static final java.util.Map<String, String[]> INSTRUMENT_SYNONYMS = new java.util.HashMap<>();
    static {
        INSTRUMENT_SYNONYMS.put("guitar", new String[]{"gitar", "guitar"});
        INSTRUMENT_SYNONYMS.put("drums", new String[]{"bateri", "drum"});
        INSTRUMENT_SYNONYMS.put("vocal", new String[]{"vokal", "vocal", "singer"});
        INSTRUMENT_SYNONYMS.put("bass", new String[]{"bas"});
        INSTRUMENT_SYNONYMS.put("keys", new String[]{"klavye", "keyboard", "keys", "piano"});
        INSTRUMENT_SYNONYMS.put("producer", new String[]{"producer", "prodüktör"});
    }

    private String selectedInstrument = FILTER_ALL;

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
        this.selectedInstrument = instrument != null ? instrument : FILTER_ALL;
        applyFilter();
    }

    private void applyFilter() {
        String[] synonyms = INSTRUMENT_SYNONYMS.get(selectedInstrument);
        if (synonyms == null) {
            collabsLiveData.postValue(allCollabs);
            return;
        }

        List<User> filtered = new ArrayList<>();
        for (User user : allCollabs) {
            if (user.getInstrument() == null) {
                continue;
            }
            String instrument = user.getInstrument().toLowerCase(java.util.Locale.ROOT);
            for (String synonym : synonyms) {
                if (instrument.contains(synonym)) {
                    filtered.add(user);
                    break;
                }
            }
        }
        collabsLiveData.postValue(filtered);
    }
}
