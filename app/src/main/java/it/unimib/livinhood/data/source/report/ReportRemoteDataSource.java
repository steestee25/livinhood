package it.unimib.livinhood.data.source.report;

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

import it.unimib.livinhood.data.source.report.BaseReportRemoteDataSource;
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

}
