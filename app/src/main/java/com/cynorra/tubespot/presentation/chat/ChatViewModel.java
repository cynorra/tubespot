package com.cynorra.tubespot.presentation.chat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.repository.FirebaseRepository;
import com.cynorra.tubespot.domain.model.Message;
import com.cynorra.tubespot.util.AnalyticsUtil;
import com.cynorra.tubespot.util.ChatUtils;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class ChatViewModel extends AndroidViewModel {

    private final FirebaseRepository firebaseRepository = new FirebaseRepository();
    private final MutableLiveData<List<Message>> messagesLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private ListenerRegistration listenerRegistration;
    private String chatId;
    private String otherUserId;

    public ChatViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Message>> getMessagesLiveData() {
        return messagesLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public String getCurrentUserId() {
        return FirebaseManager.getInstance().getAuth().getCurrentUser() != null
                ? FirebaseManager.getInstance().getAuth().getCurrentUser().getUid() : null;
    }

    public void start(String otherUserId) {
        if (listenerRegistration != null) {
            return; // already listening
        }
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            errorLiveData.setValue(getApplication().getString(R.string.error_session_not_found));
            return;
        }
        this.otherUserId = otherUserId;
        this.chatId = ChatUtils.buildChatId(currentUserId, otherUserId);

        listenerRegistration = firebaseRepository.listenMessages(chatId, new FirebaseRepository.MessagesListener() {
            @Override
            public void onMessagesChanged(List<Message> messages) {
                messagesLiveData.setValue(messages);
            }

            @Override
            public void onError(Exception error) {
                errorLiveData.setValue(error.getMessage());
            }
        });
    }

    public void sendMessage(String text) {
        String currentUserId = getCurrentUserId();
        if (text == null || text.trim().isEmpty() || currentUserId == null || chatId == null || otherUserId == null) {
            return;
        }
        firebaseRepository.sendMessage(chatId, currentUserId, otherUserId, text.trim(),
                e -> errorLiveData.setValue(e.getMessage()));
        AnalyticsUtil.logEvent(getApplication(), AnalyticsUtil.EVENT_CHAT_MESSAGE_SENT);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
}
