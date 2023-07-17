package it.unimib.livinhood.data.source.post;

import android.util.Log;

import androidx.annotation.NonNull;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQueryBounds;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import it.unimib.livinhood.data.service.PostApiService;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.util.FirestoreParser;
import it.unimib.livinhood.util.ServiceLocator;

/**
 * Class to get news from a remote source using Retrofit.
 */
public class PostRemoteDataSource extends BasePostRemoteDataSource {
    private static final String TAG = PostRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();

    private final PostApiService postApiService;
    private final String apiKey;

    public PostRemoteDataSource(String apiKey) {
        this.apiKey = apiKey;

        // istanzio logica che mi serve per fare la chiamata con retrofit
        this.postApiService = ServiceLocator.getInstance().getPostApiService();
    }

    /*@Override
    public void getPost(String country, int page) {
        firestoreGetData.collection("posts").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();

                        *//*List<Post> postList = new ArrayList<>();
//                        List<PostTmp> postListTmp = new ArrayList<>();

                        for (DocumentSnapshot document : documents) {
                            String jsonString = document.getData().toString();
                            Post post = FirestoreParser.parsePostFirestoreData(jsonString);

                            postList.add(post);
                        }
                        getGeoHash();
                        postCallback.onSuccessFromRemote(postList);*//*
                    } else {
                        // Errore nella lettura dei documenti da Firestore
                    }
                });

    }*/

    @Override
    public void getPost(String country, int page) {
        GeoLocation centerTmp = null;

        // Find cities within 1km of Bicocca
        if (country.equals("Bicocca"))
            centerTmp = new GeoLocation(45.515600, 9.210630);
        else if(country.equals("Duomo"))
            centerTmp = new GeoLocation(45.4646014, 9.1894915);
        else if(country.equals("Isola"))
            centerTmp = new GeoLocation(45.4782003, 9.123964);

        final GeoLocation center = centerTmp;

        // cerca post all'interno di 1km di raggio da center
        final double radiusInM = 2 * 1000;

        // Each item in 'bounds' represents a startAt/endAt pair. We have to issue
        // a separate query for each pair. There can be up to 9 pairs of bounds
        // depending on overlap, but in most cases there are 4.
        List<GeoQueryBounds> bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInM);
        final List<Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (GeoQueryBounds b : bounds) {
            Query q = firestoreGetData.collection("posts")
                    .orderBy("geohash")
                    /*.startAt(b.startHash)
                    .endAt(b.endHash)*/;
            tasks.add(q.get());
        }

        // Collect all the query results together into a single list
        Tasks.whenAllComplete(tasks)
                .addOnCompleteListener(new OnCompleteListener<List<Task<?>>>() {
                    @Override
                    public void onComplete(@NonNull Task<List<Task<?>>> t) {
//                        List<DocumentSnapshot> matchingDocs = new ArrayList<>();

                        // Uso set perchè in automatico non aggiunge elementi duplicati
                        // Dichiarazione di un Set per tenere traccia degli oggetti unici (no duplicati)
                        Set<DocumentSnapshot> matchingDocsSet = new HashSet<>();

                        for (Task<QuerySnapshot> task : tasks) {
                            QuerySnapshot snap = task.getResult();
                            for (DocumentSnapshot doc : snap.getDocuments()) {
//                                Log.d(TAG, ""+doc.get("area"));

                                GeoPoint area = (GeoPoint) doc.get("area");
//                                Log.d(TAG, ""+area.getLatitude());

                                double lat = area.getLatitude();
                                double lng = area.getLongitude();

                                // We have to filter out a few false positives due to GeoHash
                                // accuracy, but most will match
                                GeoLocation docLocation = new GeoLocation(lat, lng);
                                double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);
                                if (distanceInM <= radiusInM) {
                                    matchingDocsSet.add(doc);
                                }
                            }
                        }

                        Log.d(TAG, "DIMENSIONE MATCHING DOCS: " + matchingDocsSet.size());

                        List<Post> postList = new ArrayList<>();

                        // matchingDocs contains the results
                        for (DocumentSnapshot document : matchingDocsSet) {
                            // Log.d(TAG, "Matching Document: " + document.getData());
                            // List<PostTmp> postListTmp = new ArrayList<>();

                            String jsonString = document.getData().toString();
                            Post post = FirestoreParser.parsePostFirestoreData(jsonString);

                            postList.add(post);
                        }
                        postCallback.onSuccessFromRemote(postList);

                        // matchingDocs contains the results
                        // ...
                    }
                });
    }

    private void getGeoHash() {
        // Find cities within 50km of London
        final GeoLocation center = new GeoLocation(45.5136567, 9.211345);
        // cerca post all'interno di 1km di raggio da center
        final double radiusInM = 10 * 1000;

        Log.d(TAG, "GETGEOHASH");

        // Each item in 'bounds' represents a startAt/endAt pair. We have to issue
        // a separate query for each pair. There can be up to 9 pairs of bounds
        // depending on overlap, but in most cases there are 4.
        List<GeoQueryBounds> bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInM);
        final List<Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (GeoQueryBounds b : bounds) {
            Query q = firestoreGetData.collection("posts")
                    .orderBy("geohash")
                    /*.startAt(b.startHash)
                    .endAt(b.endHash)*/;
            tasks.add(q.get());
        }

        // Collect all the query results together into a single list
        Tasks.whenAllComplete(tasks)
                .addOnCompleteListener(new OnCompleteListener<List<Task<?>>>() {
                    @Override
                    public void onComplete(@NonNull Task<List<Task<?>>> t) {
//                        List<DocumentSnapshot> matchingDocs = new ArrayList<>();

                        // Uso set perchè in automatico non aggiunge elementi duplicati
                        // Dichiarazione di un Set per tenere traccia degli oggetti unici (no duplicati)
                        Set<DocumentSnapshot> matchingDocsSet = new HashSet<>();

                        for (Task<QuerySnapshot> task : tasks) {
                            QuerySnapshot snap = task.getResult();
                            for (DocumentSnapshot doc : snap.getDocuments()) {
//                                Log.d(TAG, ""+doc.get("area"));

                                GeoPoint area = (GeoPoint) doc.get("area");
//                                Log.d(TAG, ""+area.getLatitude());

                                double lat = area.getLatitude();
                                double lng = area.getLongitude();

                                // We have to filter out a few false positives due to GeoHash
                                // accuracy, but most will match
                                GeoLocation docLocation = new GeoLocation(lat, lng);
                                double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);
                                if (distanceInM <= radiusInM) {
                                    matchingDocsSet.add(doc);
                                }
                            }
                        }

                        Log.d(TAG, "DIMENSIONE MATCHIN DOCS: " + matchingDocsSet.size());

                        // matchingDocs contains the results
                        for (DocumentSnapshot doc : matchingDocsSet) {
                            Log.d(TAG, "Matching Document: " + doc.getData());
                        }

                        // matchingDocs contains the results
                        // ...
                    }
                });
    }
}
