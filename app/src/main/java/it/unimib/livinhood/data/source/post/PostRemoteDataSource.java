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
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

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

    @Override
    public void getPost(String country, int page) {
        firestoreGetData.collection("posts").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();

                        List<Post> postList = new ArrayList<>();
//                        List<PostTmp> postListTmp = new ArrayList<>();

                        for (DocumentSnapshot document : documents) {
                            String jsonString = document.getData().toString();
                            Post post = FirestoreParser.parsePostFirestoreData(jsonString);

                            postList.add(post);
                        }
                        getGeoHash();
                        postCallback.onSuccessFromRemote(postList);
                    } else {
                        // Errore nella lettura dei documenti da Firestore
                    }
                });

        /*FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("posts")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Log.d(TAG, "Posts");
                                Log.d(TAG, document.getId() + " => " + document.getData());
                            }
                        } else {
                            Log.w(TAG, "Error getting documents.", task.getException());
                        }
                    }
                });*/

        /*Call<PostApiResponse> postResponseCall = postApiService.getPost(country,
                TOP_HEADLINES_PAGE_SIZE_VALUE, page, apiKey);
*/

        /*Call<PostApiResponse> postResponseCall = postApiService.getPost();

        Log.d(TAG, "AAAAAAAAAA" + postResponseCall.toString());

        // Retrofit, usando enqueue, fa chiamata a nuovo thread in background
        postResponseCall.enqueue(new Callback<PostApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<PostApiResponse> call,
                                   @NonNull Response<PostApiResponse> response) {

                Log.d(TAG, call.request().toString());
                Log.d(TAG, String.valueOf(response.body()));

                if (response.body() != null && response.isSuccessful() *//*&&
                        !response.body().getStatus().equals("error")*//*) {
                    // ho accesso a callback perchè NewsRemoteDataSource estende BaseNewsRemoteDataSource
                    // e, essendo, newsCallback dichiarata protected,posso accedervi
                    Log.d(TAG, String.valueOf(response.body()));
                    postCallback.onSuccessFromRemote(response.body(), System.currentTimeMillis());

                } else {
                    Log.d(TAG, "!!!ERRORE!!!");
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    postCallback.onFailureFromRemote(new Exception(API_KEY_ERROR));
                }
            }

            // se fallisce proprio la chiamata
            @Override
            public void onFailure(@NonNull Call<PostApiResponse> call, @NonNull Throwable t) {
                postCallback.onFailureFromRemote(new Exception(RETROFIT_ERROR));
            }
        });*/
    }

    private void getGeoHash() {
        // Find cities within 50km of London
        final GeoLocation center = new GeoLocation(45.5136567, 9.211345);
        final double radiusInM = 50 * 1000;

        Log.d(TAG, "GETGEOHASH");

        // Each item in 'bounds' represents a startAt/endAt pair. We have to issue
        // a separate query for each pair. There can be up to 9 pairs of bounds
        // depending on overlap, but in most cases there are 4.
        List<GeoQueryBounds> bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInM);
        final List<Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (GeoQueryBounds b : bounds) {
            Query q = firestoreGetData.collection("posts")
                    .orderBy("geohash")
                    .startAt(b.startHash)
                    .endAt(b.endHash);

            tasks.add(q.get());
        }

        // Collect all the query results together into a single list
        /*Tasks.whenAllComplete(tasks)
                .addOnCompleteListener(new OnCompleteListener<List<Task<?>>>() {
                    @Override
                    public void onComplete(@NonNull Task<List<Task<?>>> t) {
                        List<DocumentSnapshot> matchingDocs = new ArrayList<>();

                        for (Task<QuerySnapshot> task : tasks) {
                            QuerySnapshot snap = task.getResult();
                            for (DocumentSnapshot doc : snap.getDocuments()) {
                                double lat = doc.getDouble("lat");
                                double lng = doc.getDouble("lng");

                                // We have to filter out a few false positives due to GeoHash
                                // accuracy, but most will match
                                GeoLocation docLocation = new GeoLocation(lat, lng);
                                double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);
                                if (distanceInM <= radiusInM) {
                                    matchingDocs.add(doc);
                                }
                            }
                        }

                        for (DocumentSnapshot mD : matchingDocs) {
                            Log.d(TAG, ""+mD);
                        }
                        // matchingDocs contains the results
                        // ...
                    }
                });*/
    }
}
