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
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get post from a remote source using Retrofit.
 */
public class PostRemoteDataSource extends BasePostRemoteDataSource {
    private static final String TAG = PostRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();

    public PostRemoteDataSource() {
    }

    @Override
    public void getPost(String topic, int page) {
        GeoLocation centerTmp = null;

        // Find cities within 1km of Bicocca
        switch (topic) {
            case "Bicocca":
                centerTmp = new GeoLocation(45.515600, 9.210630);
                break;
            case "Duomo":
                centerTmp = new GeoLocation(45.4646014, 9.1894915);
                break;
            case "Isola":
                centerTmp = new GeoLocation(45.4782003, 9.123964);
                break;
        }

        final GeoLocation center = centerTmp;

        // cerca post all'interno di 1km di raggio da center
        final double radiusInM = 1 * 1000;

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
                        // Uso set perchè in automatico non aggiunge elementi duplicati
                        // Dichiarazione di un Set per tenere traccia degli oggetti unici (no duplicati)
                        Set<DocumentSnapshot> matchingDocsSet = new HashSet<>();

                        for (Task<QuerySnapshot> task : tasks) {
                            QuerySnapshot snap = task.getResult();
                            for (DocumentSnapshot doc : snap.getDocuments()) {
                                GeoPoint area = (GeoPoint) doc.get("area");

                                // We have to filter out a few false positives due to GeoHash
                                // accuracy, but most will match
                                GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                                double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);
                                if (distanceInM <= radiusInM) {
                                    matchingDocsSet.add(doc);
                                }
                            }
                        }

                        List<DocumentSnapshot> sortedDocs = new ArrayList<>(matchingDocsSet);

                        Collections.sort(sortedDocs, new Comparator<DocumentSnapshot>() {
                            @Override
                            public int compare(DocumentSnapshot doc1, DocumentSnapshot doc2) {
                                Date publishedAt1 = doc1.getTimestamp("publishedAt").toDate();
                                Date publishedAt2 = doc2.getTimestamp("publishedAt").toDate();

                                return publishedAt2.compareTo(publishedAt1); // Ordine decrescente
                            }
                        });

                        Log.d(TAG, "DIMENSIONE MATCHING DOCS: " + sortedDocs.size());

                        List<Post> postList = new ArrayList<>();

                        // matchingDocs contains the results
                        for (DocumentSnapshot document : sortedDocs) {
                            String jsonString = document.getData().toString();
                            Post post = FirestoreParser.parsePostFirestoreData(jsonString);

                            postList.add(post);
                        }

                        if(postCallback != null)
                            Log.d(TAG, postCallback.toString());
                        else
                            Log.d(TAG, "NULL");

                        postCallback.onSuccessFromRemote(postList);
                    }
                });
    }
}
