package it.unimib.livinhood.data.source.post;

import android.util.Log;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get post from a remote source using Retrofit.
 */
public class PostRemoteDataSource extends BasePostRemoteDataSource {
    private static final String TAG = PostRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();
    private ListenerRegistration listenerRegistration;

    public PostRemoteDataSource() {
    }

    @Override
    public void getPost(String topic, int page, String lat, String lon) {
        // Find the center location based on the topic
        GeoLocation centerTmp = new GeoLocation(Double.parseDouble(lat), Double.parseDouble(lon));
        final GeoLocation center = centerTmp;

        // cerca post all'interno di 2km di raggio da center
        final double radiusInM = 2 * 1000;

        // Create a reference to the "posts" collection
        final Query query = firestoreGetData.collection("posts")
                .orderBy("publishedAt", Query.Direction.DESCENDING);

        // Add the snapshot listener
        listenerRegistration = query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                List<Post> postList = new ArrayList<>();

                // Iterate through the documents in the snapshot
                for (DocumentSnapshot document : snapshots) {
                    // Get the GeoPoint from the document
                    GeoPoint area = document.getGeoPoint("area");
                    GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                    double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);

                    // Check if the document is within the specified radius
                    if (distanceInM <= radiusInM) {
                        String jsonString = document.getData().toString();
                        Post post = FirestoreParser.parsePostFirestoreData(jsonString);
                        postList.add(post);
                    }
                }

                Log.d(TAG, "DIMENSIONE MATCHING DOCS: " + postList.size());

                if (postCallback != null)
                    postCallback.onSuccessFromRemote(postList);
            }
        });
    }


    @Override
    public void getAllPost() {
        firestoreGetData.collection("posts")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        return;
                    }

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        List<Post> postList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            Post post = FirestoreParser.parsePostFirestoreData(jsonString);
                            Log.d(TAG, "POSTUSER: " + post);
                            postList.add(post);
                        }
                        postCallback.onSuccessFromRemoteAllPost(postList);
                    }
                });
    }

    @Override
    public void getPostUseLocation(Double lat, Double lon) {
        // Find the center location based on the topic
        GeoLocation centerTmp = new GeoLocation(lat, lon);
        final GeoLocation center = centerTmp;

        // cerca post all'interno di 2km di raggio da center
        final double radiusInM = 2 * 1000;

        // Create a reference to the "posts" collection
        final Query query = firestoreGetData.collection("posts")
                .orderBy("publishedAt", Query.Direction.DESCENDING);

        // Add the snapshot listener
        listenerRegistration = query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                List<Post> postList = new ArrayList<>();

                // Iterate through the documents in the snapshot
                for (DocumentSnapshot document : snapshots) {
                    // Get the GeoPoint from the document
                    GeoPoint area = document.getGeoPoint("area");
                    GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                    double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);

                    // Check if the document is within the specified radius
                    if (distanceInM <= radiusInM) {
                        String jsonString = document.getData().toString();
                        Post post = FirestoreParser.parsePostFirestoreData(jsonString);
                        postList.add(post);
                    }
                }

                Log.d(TAG, "DIMENSIONE MATCHING DOCS USE LOCATION: " + postList.size());
                Log.d(TAG, "POSTLISTUSELOCATION: " + postList);

                if (postCallback != null)
                    postCallback.onSuccessFromRemoteUseLocation(postList);
            }
        });
    }


}
