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
        /*switch (topic) {
            case "Bicocca":
                centerTmp = new GeoLocation(45.515600, 9.210630);
                break;
            case "Brera":
                centerTmp = new GeoLocation(45.470371, 9.188100);
                break;
            case "Città Studi":
                centerTmp = new GeoLocation(45.477490, 9.228170);
                break;
            case "Duomo":
                centerTmp = new GeoLocation(45.4646014, 9.1894915);
                break;
            case "Garibaldi":
                centerTmp = new GeoLocation(45.482500, 9.191020);
                break;
            case "Isola":
                centerTmp = new GeoLocation(45.4875652, 9.1889721);
                break;
            case "Navigli":
                centerTmp = new GeoLocation(45.450176, 9.1708969);
                break;
            case "Naviglio Grande":
                centerTmp = new GeoLocation(45.4317152, 8.8999602);
                break;
            case "Porta Romana":
                centerTmp = new GeoLocation(45.4459571, 9.2148027);
                break;
            case "Porta Venezia":
                centerTmp = new GeoLocation(45.4742821, 9.2052265);
                break;
            case "San Siro":
                centerTmp = new GeoLocation(45.4782003, 9.123964);
                break;
        }*/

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

}
