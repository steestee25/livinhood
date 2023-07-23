package it.unimib.livinhood.data.source.point_of_interest;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.post_user.BasePostUserRemoteDataSource;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.util.FirestoreParser;

/**
 * Class to get the user post using Firestore.
 */
public class PointOfInterestRemoteDataSource extends BasePointOfInterestRemoteDataSource {

    private static final String TAG = PointOfInterestRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();

    public PointOfInterestRemoteDataSource() {
    }

    @Override
    public void getPointOfInterest(String query) {
        firestoreGetData.collection("pointOfInterests")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        return;
                    }

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        List<PointOfInterest> pointOfInterestList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            PointOfInterest pointOfInterest = FirestoreParser.parsePointOfInterestFirestoreData(jsonString);
                            Log.d(TAG, "POINTOFINTEREST: " + pointOfInterest);
                            pointOfInterestList.add(pointOfInterest);
                        }
                        pointOfInterestCallback.onSuccessFromRemote(pointOfInterestList);
                    }
                });
    }
}
