package it.unimib.livinhood.data.source.point_of_interest;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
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
    public void getPointOfInterest() {
        firestoreGetData.collection("pointOfInterests")
//                .orderBy("publishedAt", Query.Direction.DESCENDING).get()
                .get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();

                        List<PointOfInterest> pointOfInterestList = new ArrayList<>();
//                        List<PostTmp> postListTmp = new ArrayList<>();
                        Log.d(TAG, "POINTOFINTEREST");
                        for (DocumentSnapshot document : documents) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            PointOfInterest pointOfInterest = FirestoreParser.parsePointOfInterestFirestoreData(jsonString);

                            pointOfInterestList.add(pointOfInterest);
                        }
                        pointOfInterestCallback.onSuccessFromRemote(pointOfInterestList);
                    } else {
                        // Errore nella lettura dei documenti da Firestore
                    }
                });
    }
}
