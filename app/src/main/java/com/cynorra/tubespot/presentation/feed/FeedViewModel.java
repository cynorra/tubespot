package com.cynorra.tubespot.presentation.feed;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.domain.model.Post;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class FeedViewModel extends ViewModel {
    private MutableLiveData<List<Post>> postsLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> postSuccessLiveData = new MutableLiveData<>();

    public LiveData<List<Post>> getPostsLiveData() {
        return postsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }
    
    public LiveData<Boolean> getPostSuccessLiveData() {
        return postSuccessLiveData;
    }

    public void loadPosts(String userCountryCode) {
        loadingLiveData.setValue(true);
        FirebaseFirestore db = FirebaseManager.getInstance().getDb();
        
        // Fetch posts where countryCode == userCountryCode OR isAdmin == true
        // Since Firestore doesn't support logical OR well on different fields without a complex composite index, 
        // we can fetch recent posts and filter on client, or do two queries and merge them.
        // For simplicity and considering limits, we will do two queries and merge, then sort by timestamp.
        
        db.collection("posts")
            .whereEqualTo("countryCode", userCountryCode)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener(localSnaps -> {
                db.collection("posts")
                    .whereEqualTo("admin", true)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(20)
                    .get()
                    .addOnSuccessListener(adminSnaps -> {
                        List<Post> mergedPosts = new ArrayList<>();
                        List<String> seenIds = new ArrayList<>();
                        
                        for (DocumentSnapshot doc : adminSnaps) {
                            Post p = doc.toObject(Post.class);
                            if (p != null) {
                                p.setId(doc.getId());
                                mergedPosts.add(p);
                                seenIds.add(p.getId());
                            }
                        }
                        
                        for (DocumentSnapshot doc : localSnaps) {
                            if (!seenIds.contains(doc.getId())) {
                                Post p = doc.toObject(Post.class);
                                if (p != null) {
                                    p.setId(doc.getId());
                                    mergedPosts.add(p);
                                }
                            }
                        }
                        
                        // Sort merged by timestamp descending
                        mergedPosts.sort((p1, p2) -> {
                            if (p1.getTimestamp() == null) return 1;
                            if (p2.getTimestamp() == null) return -1;
                            return p2.getTimestamp().compareTo(p1.getTimestamp());
                        });
                        
                        loadingLiveData.setValue(false);
                        postsLiveData.setValue(mergedPosts);
                    })
                    .addOnFailureListener(e -> {
                        loadingLiveData.setValue(false);
                        errorLiveData.setValue(e.getMessage());
                    });
            })
            .addOnFailureListener(e -> {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(e.getMessage());
            });
    }

    public void createPost(Post post) {
        loadingLiveData.setValue(true);
        FirebaseManager.getInstance().getDb().collection("posts")
                .add(post)
                .addOnSuccessListener(documentReference -> {
                    loadingLiveData.setValue(false);
                    postSuccessLiveData.setValue(true);
                })
                .addOnFailureListener(e -> {
                    loadingLiveData.setValue(false);
                    errorLiveData.setValue(e.getMessage());
                });
    }
}
