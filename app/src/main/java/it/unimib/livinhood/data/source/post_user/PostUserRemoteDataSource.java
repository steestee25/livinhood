package it.unimib.livinhood.data.source.post_user;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get the user post using Firestore.
 */
public class PostUserRemoteDataSource extends BasePostUserRemoteDataSource {

    private static final String TAG = PostUserRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();
    private final String idToken;

    public PostUserRemoteDataSource(String idToken) {
        this.idToken = idToken;
    }

    @Override
    public void getPostUser(String user) {
        firestoreGetData.collection("posts").whereEqualTo("postAuthor", user)
                .orderBy("publishedAt", Query.Direction.DESCENDING).addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        return;
                    }

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        List<PostUser> postList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            PostUser postUser = FirestoreParser.parsePostUserFirestoreData(jsonString);
                            Log.d(TAG, "POSTUSER: " + postUser);
                            postList.add(postUser);
                        }
                        postUserCallback.onSuccessFromRemote(postList);
                    }
                });
    }

    @Override
    public void synchronizeUserPost(List<Post> notSynchronizedPostList) {
        /*databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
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
            });*/
    }

/*    @Override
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
    }*/
}
