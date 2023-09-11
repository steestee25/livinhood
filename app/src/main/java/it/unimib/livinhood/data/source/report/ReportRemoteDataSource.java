package it.unimib.livinhood.data.source.report;

import android.util.Log;

import androidx.annotation.NonNull;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQueryBounds;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import it.unimib.livinhood.data.source.report.BaseReportRemoteDataSource;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get report from a remote source using Retrofit.
 */
public class ReportRemoteDataSource extends BaseReportRemoteDataSource {
    private static final String TAG = ReportRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();
    private ListenerRegistration listenerRegistration;

    public ReportRemoteDataSource() {
    }

    @Override
    public void getReport(String topic, int page, String lat, String lon) {
        // Find the center location based on the topic
        GeoLocation centerTmp = new GeoLocation(Double.parseDouble(lat), Double.parseDouble(lon));
        final GeoLocation center = centerTmp;

        // cerca report all'interno di 2km di raggio da center
        final double radiusInM = 2 * 1000;

        // Create a reference to the "reports" collection
        final Query query = firestoreGetData.collection("reports")
                .orderBy("creationDate", Query.Direction.DESCENDING);

        // Add the snapshot listener
        listenerRegistration = query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                List<Report> reportList = new ArrayList<>();

                // Iterate through the documents in the snapshot
                for (DocumentSnapshot document : snapshots) {
                    // Get the GeoPoint from the document
                    GeoPoint area = document.getGeoPoint("area");
                    GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                    double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);

                    // Check if the document is within the specified radius
                    if (distanceInM <= radiusInM) {
                        String jsonString = document.getData().toString();
                        Log.d(TAG, "onEvent: "+ jsonString);
                        Report report = FirestoreParser.parseReportFirestoreData(jsonString);
                        reportList.add(report);
                    }
                }

                Log.d(TAG, "DIMENSIONE MATCHING DOCS: " + reportList.size());

                if (reportCallback != null)
                    reportCallback.onSuccessFromRemote(reportList);
            }
        });
    }


    @Override
    public void getAllReport() {
        firestoreGetData.collection("reports")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        return;
                    }

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        List<Report> reportList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            //Report report = FirestoreParser.parseReportFirestoreData(jsonString);
                            //Log.d(TAG, "reports: " + report);
                            //reportList.add(report);
                        }
                        //reportCallback.onSuccessFromRemoteAllReport(reportList);
                    }
                });
    }

    @Override
    public void getDiscoverReport(String latitude, String longitude) {
        GeoLocation center =  new GeoLocation(Double.parseDouble(latitude), Double.parseDouble(longitude));

        // cerca post all'interno di 1km di raggio da center
        final double radiusInM = 1 * 1000;

        // Each item in 'bounds' represents a startAt/endAt pair. We have to issue
        // a separate query for each pair. There can be up to 9 pairs of bounds
        // depending on overlap, but in most cases there are 4.
        List<GeoQueryBounds> bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInM);
        final List<Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (GeoQueryBounds b : bounds) {
            Query q = firestoreGetData.collection("reports")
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

                                // Ordine decrescente in base alla data associata al post
                                return publishedAt2.compareTo(publishedAt1);
                            }
                        });

                        Log.d(TAG, "DIMENSIONE MATCHING DOCS: " + sortedDocs.size());

                        List<Report> reportList = new ArrayList<>();

                        // matchingDocs contains the results
                        for (DocumentSnapshot document : sortedDocs) {
                            String jsonString = document.getData().toString();
                            Report report = FirestoreParser.parseReportFirestoreData(jsonString);

                            reportList.add(report);
                        }

                        if(reportCallback != null)
                            Log.d(TAG, "NON NULL");
                        else
                            Log.d(TAG, "NULL");

                        reportCallback.onSuccessFromRemoteDiscoverReport(reportList);
                    }
                });
    }

    @Override
    public void getReportUseLocation(Double lat, Double lon) {
        // Find the center location based on the topic
        GeoLocation centerTmp = new GeoLocation(lat, lon);
        final GeoLocation center = centerTmp;

        // cerca post all'interno di 2km di raggio da center
        final double radiusInM = 2 * 1000;

        // Create a reference to the "posts" collection
        final Query query = firestoreGetData.collection("reports")
                .orderBy("creationDate", Query.Direction.DESCENDING);

        // Add the snapshot listener
        listenerRegistration = query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                List<Report> reportList = new ArrayList<>();

                // Iterate through the documents in the snapshot
                for (DocumentSnapshot document : snapshots) {
                    // Get the GeoPoint from the document
                    GeoPoint area = document.getGeoPoint("area");
                    GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                    double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);

                    // Check if the document is within the specified radius
                    if (distanceInM <= radiusInM) {
                        String jsonString = document.getData().toString();
                        Report report = FirestoreParser.parseReportFirestoreData(jsonString);
                        reportList.add(report);
                    }
                }

                Log.d(TAG, "DIMENSIONE MATCHING DOCS USE LOCATION: " + reportList.size());
                Log.d(TAG, "POSTLISTUSELOCATION: " + reportList);

                if (reportCallback != null)
                    reportCallback.onSuccessFromRemoteUseLocation(reportList);
            }
        });
    }

}
