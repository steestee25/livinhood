package it.unimib.livinhood.data.source.post_user;

import android.util.Log;

import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get the user favorite news using Firebase Realtime Database.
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
                .orderBy("publishedAt", Query.Direction.DESCENDING).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();

                        List<PostUser> postList = new ArrayList<>();
//                        List<PostTmp> postListTmp = new ArrayList<>();
                        Log.d(TAG, "GETPOSTACCOUNT");
                        for (DocumentSnapshot document : documents) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            PostUser postUser = FirestoreParser.parsePostUserFirestoreData(jsonString);

                            postList.add(postUser);
                        }
                        postUserCallback.onSuccessFromRemote(postList);
                    } else {
                        // Errore nella lettura dei documenti da Firestore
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
