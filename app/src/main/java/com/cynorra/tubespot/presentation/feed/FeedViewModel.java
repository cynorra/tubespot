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
        
        // Query posts without requiring complex multi-field composite indexes on Firestore.
        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Post> localPosts = new ArrayList<>();
                List<Post> allPosts = new ArrayList<>();
                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                    Post p = doc.toObject(Post.class);
                    if (p != null) {
                        p.setId(doc.getId());
                        allPosts.add(p);
                        if (p.isAdmin() || userCountryCode == null || userCountryCode.isEmpty() || userCountryCode.equalsIgnoreCase(p.getCountryCode())) {
                            localPosts.add(p);
                        }
                    }
                }
                loadingLiveData.setValue(false);
                // Auto Global fallback: never show an empty room if local market has < 3 posts
                postsLiveData.setValue(localPosts.size() >= 3 ? localPosts : allPosts);
            })
            .addOnFailureListener(e -> {
                // Fallback query in case timestamp ordering fails before any posts with timestamps are created
                db.collection("posts")
                    .limit(50)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Post> mergedPosts = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            Post p = doc.toObject(Post.class);
                            if (p != null) {
                                p.setId(doc.getId());
                                if (p.isAdmin() || userCountryCode == null || userCountryCode.isEmpty()
                                        || userCountryCode.equalsIgnoreCase(p.getCountryCode())) {
                                    mergedPosts.add(p);
                                }
                            }
                        }
                        loadingLiveData.setValue(false);
                        postsLiveData.setValue(mergedPosts);
                    })
                    .addOnFailureListener(err -> {
                        loadingLiveData.setValue(false);
                        errorLiveData.setValue(err.getMessage());
                    });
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
