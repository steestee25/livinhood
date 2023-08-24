package it.unimib.livinhood.data.source.report_user;

import android.util.Log;

import androidx.annotation.NonNull;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQueryBounds;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.CollectionReference;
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
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get report from a remote source using Retrofit.
 */
public class ReportUserRemoteDataSource extends BaseReportUserRemoteDataSource {
    private static final String TAG = ReportUserRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();
    private ListenerRegistration listenerRegistration;

    public ReportUserRemoteDataSource() {
    }

    @Override
    public void getReportUser(String user) {
        firestoreGetData.collection("reports").whereEqualTo("reportAuthor", user)
                .orderBy("creationDate", Query.Direction.DESCENDING).addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        return;
                    }

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        List<ReportUser> reportUserList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            ReportUser reportUser = FirestoreParser.parseReportUserFirestoreData(jsonString);
                            Log.d(TAG, "POSTUSER: " + reportUser);
                            reportUserList.add(reportUser);
                        }
                        reportUserCallback.onSuccessFromRemote(reportUserList);
                    }
                });
    }
}