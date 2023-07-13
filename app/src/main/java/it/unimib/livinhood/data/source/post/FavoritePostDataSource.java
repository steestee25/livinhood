package it.unimib.livinhood.data.source.post;

import static it.unimib.livinhood.util.Constants.FIREBASE_FAVORITE_NEWS_COLLECTION;
import static it.unimib.livinhood.util.Constants.FIREBASE_REALTIME_DATABASE;
import static it.unimib.livinhood.util.Constants.FIREBASE_USERS_COLLECTION;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Class to get the user favorite news using Firebase Realtime Database.
 */
public class FavoritePostDataSource extends BaseFavoritePostDataSource {

    private static final String TAG = FavoritePostDataSource.class.getSimpleName();

    private final DatabaseReference databaseReference;
    private final String idToken;

    public FavoritePostDataSource(String idToken) {
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance(FIREBASE_REALTIME_DATABASE);
        databaseReference = firebaseDatabase.getReference().getRef();
        this.idToken = idToken;
    }

    @Override
    public void getFavoritePost() {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
            child(FIREBASE_FAVORITE_NEWS_COLLECTION).get().addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.d(TAG, "Error getting data", task.getException());
                }
                else {
                    Log.d(TAG, "Successful read: " + task.getResult().getValue());

                    List<Post> postList = new ArrayList<>();
                    // ottengo tutti i figli di un certo elemento
                    for(DataSnapshot ds : task.getResult().getChildren()) {
                        Post post = ds.getValue(Post.class);
                        post.setSynchronized(true);
                        postList.add(post);
                    }

                    /* notifica per avvisare che è stata caricata la lista e, quindi, può essere
                       aggiornata la schermata dei preferiti */
                    postCallback.onSuccessFromCloudReading(postList);
                }
            });
    }

    @Override
    public void addFavoritePost(Post news) {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
            // String.valueOf(news.hashCode()) va a scrivere nella collection relativa a quella news
            // altrimenti uso push() dell'sdk che genera in automatico una chiave
            child(FIREBASE_FAVORITE_NEWS_COLLECTION).child(String.valueOf(news.hashCode())).setValue(news)
            .addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void aVoid) {
                    news.setSynchronized(true);
                    postCallback.onSuccessFromCloudWriting(news);
                }
            })
            .addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    postCallback.onFailureFromCloud(e);
                }
            });
    }

    @Override
    public void synchronizeFavoritePost(List<Post> notSynchronizedPostList) {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
            child(FIREBASE_FAVORITE_NEWS_COLLECTION).get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<Post> postList = new ArrayList<>();
                    for (DataSnapshot ds : task.getResult().getChildren()) {
                        Post post = ds.getValue(Post.class);
                        post.setSynchronized(true);
                        postList.add(post);
                    }

                    postList.addAll(notSynchronizedPostList);

                    for (Post post : postList) {
                        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                            child(FIREBASE_FAVORITE_NEWS_COLLECTION).
                            child(String.valueOf(post.hashCode())).setValue(post).addOnSuccessListener(
                                    new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            post.setSynchronized(true);
                                        }
                                    }
                            );
                    }
                }
            });
    }

    @Override
    public void deleteFavoritePost(Post post) {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
            child(FIREBASE_FAVORITE_NEWS_COLLECTION).child(String.valueOf(post.hashCode())).
            removeValue().addOnSuccessListener(aVoid -> {
                    post.setSynchronized(false);
                postCallback.onSuccessFromCloudWriting(post);
            }).addOnFailureListener(e -> {
                postCallback.onFailureFromCloud(e);
            });
    }

    @Override
    public void deleteAllFavoritePost() {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
            child(FIREBASE_FAVORITE_NEWS_COLLECTION).removeValue().addOnSuccessListener(aVoid -> {
                postCallback.onSuccessFromCloudWriting(null);
            }).addOnFailureListener(e -> {
                postCallback.onFailureFromCloud(e);
            });
    }
}
