package it.unimib.livinhood.data.source.user;

import static it.unimib.livinhood.util.Constants.FIREBASE_REALTIME_DATABASE;
import static it.unimib.livinhood.util.Constants.FIREBASE_USERS_COLLECTION;
import static it.unimib.livinhood.util.Constants.NOTIFICATION_CONTENT;
import static it.unimib.livinhood.util.Constants.NOTIFICATION_SERVER_API_KEY;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_CITY_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LATITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LONGITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPICS_OF_INTEREST;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.JsonObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import it.unimib.livinhood.data.service.SendNotificationApiService;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.user.User;
import it.unimib.livinhood.util.FirestoreParser;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Class that gets the user information using Firebase Realtime Database.
 */
public class UserDataRemoteDataSource extends BaseUserDataRemoteDataSource {

    private static final String TAG = UserDataRemoteDataSource.class.getSimpleName();

    private final DatabaseReference databaseReference;
    FirebaseFirestore db;
    private final SharedPreferencesUtil sharedPreferencesUtil;

    private final StorageReference storageRef;

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();
    private ListenerRegistration listenerRegistration;

    SendNotificationApiService notificationApiService;

    private String collectionName = null;
    private String imageUrl = null;

    public UserDataRemoteDataSource(SharedPreferencesUtil sharedPreferencesUtil) {
        // ho un riferimento a database su Realtime Database (interagisco con esso)
        // passo indirizzo db (FIREBASE_REALTIME_DATABASE) se non sceglo America come location
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance(FIREBASE_REALTIME_DATABASE);
        databaseReference = firebaseDatabase.getReference().getRef();
        db = FirebaseFirestore.getInstance();
        this.sharedPreferencesUtil = sharedPreferencesUtil;

        FirebaseStorage storage = FirebaseStorage.getInstance();
        // Create a storage reference from app
        storageRef = storage.getReference();

        notificationApiService = ServiceLocator.getInstance().getNotificationApiService();

    }

    @Override
    public void saveUserData(User user) {
        // FIREBASE_USERS_COLLECTION = nome collection
        // child(user.getIdToken()). crea un nuovo record
        /* aggiungo listener con addListenerForSingleValueEvent se voglio avere un listener
        che mi notifichi che l'operazione è andata a buon fine oppure no */
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(user.getIdToken()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // controllo se esiste il record
                // senza il controllo andrei a sovrascrivere le vecchie info
                if (snapshot.exists()) {
                    Log.d(TAG, "User already present in Firebase Realtime Database");
                    userResponseCallback.onSuccessFromRemoteDatabase(user);
                } else {
                    Log.d(TAG, "User not present in Firebase Realtime Database");
                    databaseReference.child(FIREBASE_USERS_COLLECTION).child(user.getIdToken()).setValue(user)
                            .addOnSuccessListener(aVoid -> userResponseCallback.onSuccessFromRemoteDatabase(user))
                            .addOnFailureListener(e -> userResponseCallback.onFailureFromRemoteDatabase(e.getLocalizedMessage()));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                userResponseCallback.onFailureFromRemoteDatabase(error.getMessage());
            }
        });
    }

    @Override
    public void saveUserData(Map<String, Object> userFirestore) {
        // Add a new document with a generated ID
        db.collection("users")
                .document(String.valueOf(userFirestore.get("userId")))  // <== Specify the Doc ID here
                .set(userFirestore)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "User data successfully saved!"))
                .addOnFailureListener(e -> Log.w(TAG, "Error saving user data", e));
    }

    private void getNotificationId(final NotificationIdCallback callback) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                            callback.onNotificationIdReceived(null); // Gestisci il fallimento restituendo null
                        } else {
                            // Get new FCM registration token
                            String token = task.getResult();
                            Log.d(TAG, "onComplete: " + token);
                            callback.onNotificationIdReceived(token); // Restituisci il token di successo
                        }
                    }
                });
    }

    @Override
    public void addPoi(Map<String, Object> poiFirestore, ImageView chosenImage) {
        collectionName = "pointOfInterests";

//        Log.d(TAG, "addPoi: PRIMAURL");

        // upload image of the pointOfInterest
        imageUrl = uploadImage(chosenImage, collectionName);

//        Log.d(TAG, "addPoi: DOPOURL"+imageUrl);

        if (imageUrl != null) {
            checkIfPOIExists(poiFirestore.get("geohash").toString(), "poi", new POICheckCallback() {
                @Override
                public void onPOIChecked(boolean exists) {
                    if (!exists) {
                        DocumentReference newPOIRef = db.collection(collectionName).document();

                        poiFirestore.put("image", imageUrl);
                        poiFirestore.put("poiId", newPOIRef.getId());


                        newPOIRef.set(poiFirestore)
                                .addOnSuccessListener(aVoid -> userResponseCallback.onSuccessFromUploadingUserPOI(true))
                                .addOnFailureListener(e -> userResponseCallback.onFailureFromUploadingUserPOI(false));
                    } else {
                        userResponseCallback.onFailureFromUploadingUserPOI(false);
                    }
                }
            });
        } else {
//            Log.d(TAG, "addPoi: FALSE");
            userResponseCallback.onSuccessFromUploadingUserPOI(false);
        }
    }

    @Override
    public void addPost(Map<String, Object> postFirestore, ImageView chosenImage) {
        collectionName = "posts";

        // upload image of the pointOfInterest
        imageUrl = uploadImage(chosenImage, collectionName);

        if (imageUrl != null) {
            checkIfPOIExists(postFirestore.get("geohash").toString(), "post", new POICheckCallback() {
                @Override
                public void onPOIChecked(boolean exists) {
                    if (exists) {
                        DocumentReference newPostRef = db.collection(collectionName).document();

                        postFirestore.put("image", imageUrl);
                        postFirestore.put("postId", newPostRef.getId());


                        newPostRef.set(postFirestore)
                                .addOnSuccessListener(aVoid -> userResponseCallback.onSuccessFromUploadingUserPost(true))
                                .addOnFailureListener(e -> userResponseCallback.onFailureFromUploadingUserPost(false));
                    } else {
                        userResponseCallback.onFailureFromUploadingUserPost(false);
                    }
                }
            });
        }
    }

    @Override
    public void addReport(Map<String, Object> reportFirestore, ImageView chosenImage) {
        collectionName = "reports";

        // upload image of the pointOfInterest
        imageUrl = uploadImage(chosenImage, collectionName);

        if (imageUrl != null) {
            checkIfPOIExists(reportFirestore.get("geohash").toString(), "report", new POICheckCallback() {
                @Override
                public void onPOIChecked(boolean exists) {
                    if (exists) {
                        // Add a new document with a generated ID
                        DocumentReference newReportRef = db.collection(collectionName).document();

                        reportFirestore.put("image", imageUrl);
                        reportFirestore.put("reportId", newReportRef.getId());

                        Log.d(TAG, "addReport: " + imageUrl);

                        GeoPoint area = (GeoPoint) reportFirestore.get("area");

                        Double lat = area.getLatitude();
                        Double lon = area.getLongitude();


                        newReportRef.set(reportFirestore)
                                .addOnSuccessListener(aVoid -> {
                                    userResponseCallback.onSuccessFromUploadingUserReport(true);

                                    // Retrieve notification IDs asynchronously
                                    getNotificationIds(lat, lon, new NotificationIdsCallback() {
                                        @Override
                                        public void onNotificationIdsReady(List<String> notificationIds) {
                                            if (notificationIds != null) {
                                                Log.d(TAG, "onNotificationIdsReady: " + notificationIds);

                                                for (String notificationId : notificationIds) {
                                                    Log.d(TAG, "dentro for: " + notificationId);
                                                    sendNotification(notificationId, reportFirestore.get("name").toString(), reportFirestore.get("description").toString());
                                                }
                                            }
                                        }
                                    });


                                })
                                .addOnFailureListener(e -> userResponseCallback.onFailureFromUploadingUserReport(false));
                    } else {
                        userResponseCallback.onFailureFromUploadingUserReport(false);
                    }
                }
            });
        }
    }

    public interface POICheckCallback {
        void onPOIChecked(boolean exists);
    }

    private void checkIfPOIExists(String geohash, String type, POICheckCallback callback) {
        firestoreGetData.collection("pointOfInterests")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        // Errore nella lettura dei documenti da Firestore qui
                        callback.onPOIChecked(false);
                        return;
                    }

                    boolean tmp = false;

                    // Se queryDocumentSnapshots non è nullo, itera sui documenti della collezione
                    if (queryDocumentSnapshots != null) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String jsonString = document.getData().toString();
                            Log.d(TAG, jsonString);
                            Log.d(TAG, "checkIfPOIExists: geohash " + geohash.substring(0, 6));
                            if (type.equals("poi")){
                                if (jsonString.contains(geohash)) {
                                    tmp = true;
                                    break; // Possiamo uscire dal ciclo se troviamo un match
                                }
                            }else {
                                if (jsonString.contains(geohash.substring(0, 6))) {
                                    tmp = true;
                                    break; // Possiamo uscire dal ciclo se troviamo un match
                                }
                            }

                        }
                    }

                    callback.onPOIChecked(tmp);
                    Log.d(TAG, "checkIfPOIExists TMP: " + tmp);
                });
    }

    @Override
    public void updatePost(Map<String, Object> postFirestore) {
        Log.d(TAG, "updatePost: " + postFirestore.get("id"));
        DocumentReference userRef = db.collection("posts").document((String) postFirestore.get("id"));

        userRef
                .update("title", postFirestore.get("title"), "description", postFirestore.get("description"))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        userResponseCallback.onSuccessFromUpdatingUserPost(true);
                        Log.d(TAG, "DocumentSnapshot successfully updated!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        userResponseCallback.onFailureFromUpdatingUserPost(true);
                        Log.w(TAG, "Error updating document", e);
                    }
                });
    }

    @Override
    public void deletePost(String postId, String url) {
        db.collection("posts").document(postId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        deleteImage(url);
                        userResponseCallback.onSuccesFromDeletingPost(true);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        userResponseCallback.onSuccesFromDeletingPost(false);
                    }
                });

    }

    private void deleteImage(String url) {
        String img = url.substring(url.indexOf("2F") + 2, url.indexOf(".jpg"));
        Log.d(TAG, "deleteImage: " + img);

        FirebaseStorage storage = FirebaseStorage.getInstance();

        // Create a storage reference from our app
        StorageReference storageRef = storage.getReference();

        // Create a reference to the file to delete
        StorageReference desertRef = storageRef.child("posts/" + img + ".jpg");

        // Delete the file
        desertRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception exception) {
            }
        });
    }

    private void getNotificationIds(Double lat, Double lon, NotificationIdsCallback callback) {
        // Find the center location based on the topic
        GeoLocation centerTmp = new GeoLocation(lat, lon);
        final GeoLocation center = centerTmp;

        // cerca post all'interno di 2km di raggio da center
        final double radiusInM = 2 * 1000;

        // Create a reference to the "posts" collection
        final Query query = firestoreGetData.collection("users");

        Set<String> notificationIdSet = new HashSet<>();

        // Add the snapshot listener
        listenerRegistration = query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                // Iterate through the documents in the snapshot
                for (DocumentSnapshot document : snapshots) {
                    // Get the GeoPoint from the document
                    GeoPoint area = document.getGeoPoint("area");
                    if (area != null) {
                        GeoLocation docLocation = new GeoLocation(area.getLatitude(), area.getLongitude());
                        double distanceInM = GeoFireUtils.getDistanceBetween(docLocation, center);

                        // Check if the document is within the specified radius
                        if (distanceInM <= radiusInM) {
                            String jsonString = document.getData().toString();
//                            Log.d(TAG, "onEvent: "+jsonString);
                            String notificationId = FirestoreParser.parseReportToGetNotificationIdFirestoreData(jsonString);
                            Log.d(TAG, "onEvent: " + notificationId);
                            notificationIdSet.add(notificationId);
                        }

                    }
                }
                // Notify the callback with the list of notification IDs
                callback.onNotificationIdsReady(new ArrayList<>(notificationIdSet));
            }
        });
    }

    private void sendNotification(String notificationId, String reportName, String reportDescription) {
        // Creazione del corpo della richiesta con i dettagli della notifica
        JsonObject notificationBody = new JsonObject();
        //notificationBody.addProperty("to", "f5F0hr3xSOqCg48nyhHxcF:APA91bHZLSJZcu7sPoFKjRFsz9LM6zXjbTZ89GmnNU2WwBbA7SfcHpLYXKgtSQlMNw5IC-TOGxqjSRpVRy0dNQ53R9AKAKt8VU2a5veo_wNYIP31Bl2-AsTm-0_9ZEY0uJwpgDSHqYoq");
        notificationBody.addProperty("to", notificationId);

        JsonObject notification = new JsonObject();
        notification.addProperty("title", reportName);
        notification.addProperty("body", reportDescription);
        notification.addProperty("image", imageUrl);

        notificationBody.add("notification", notification);

        // Effettua la chiamata POST utilizzando Retrofit
        Call<RequestBody> notificationResponseCall = notificationApiService.postNotification(notificationBody,
                NOTIFICATION_CONTENT,
                NOTIFICATION_SERVER_API_KEY);

        // Esegue la chiamata in un thread di background
        notificationResponseCall.enqueue(new Callback<RequestBody>() {
            @Override
            public void onResponse(@NonNull Call<RequestBody> call, @NonNull Response<RequestBody> response) {
                Log.d(TAG, "Response Code: " + response.code());

                if (response.isSuccessful()) {
                    Log.d(TAG, "onResponse: " + response.isSuccessful());
                } else {
                    try {
                        Log.d(TAG, "onResponse Error: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    // Gestisci errori se la risposta non è come previsto
                }
            }

            @Override
            public void onFailure(Call<RequestBody> call, Throwable t) {

            }
        });
    }

    private String uploadImage(ImageView chosenImage, String collectionName) {
        // generate an imageId
        String imageId = UUID.randomUUID().toString();

        // Create a reference to 'pointOfInterests/{imageId}.jpg'
        StorageReference imageRef = storageRef.child(collectionName + "/" + imageId + ".jpg");

        String tmp = null;

        // Get the data from an ImageView as bytes
        if (chosenImage != null) {
            Log.d(TAG, "uploadImage: OK");
            chosenImage.setDrawingCacheEnabled(true);
            chosenImage.buildDrawingCache();
            Bitmap bitmap = ((BitmapDrawable) chosenImage.getDrawable()).getBitmap();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
            byte[] dataImage = baos.toByteArray();

            AtomicReference<Boolean> isUploaded = new AtomicReference<>(false);

            UploadTask uploadTask = imageRef.putBytes(dataImage);
            uploadTask.addOnFailureListener(exception -> {
                // Handle unsuccessful uploads
            }).addOnSuccessListener(taskSnapshot -> isUploaded.set(true));

            tmp = "https://firebasestorage.googleapis.com/v0/b/livinhood-e6dab.appspot.com/o/" + collectionName + "%2F" + imageId + ".jpg?alt=media&token=210e6820-cf72-4e32-a241-d52d1c3bf123";
        }

        return tmp;
    }

    @Override
    public void getUserPreferences(String idToken) {
        /*databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_CITY_OF_INTEREST).get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String countryOfInterest = task.getResult().getValue(String.class);
                        sharedPreferencesUtil.writeStringData(
                                SHARED_PREFERENCES_FILE_NAME,
                                SHARED_PREFERENCES_CITY_OF_INTEREST,
                                countryOfInterest);

                        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                                child(SHARED_PREFERENCES_TOPICS_OF_INTEREST).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<DataSnapshot> task) {
                                        if (task.isSuccessful()) {
                                            List<String> favoriteTopics = new ArrayList<>();
                                            for (DataSnapshot ds : task.getResult().getChildren()) {
                                                String favoriteTopic = ds.getValue(String.class);
                                                favoriteTopics.add(favoriteTopic);
                                            }

                                            if (favoriteTopics.size() > 0) {
                                                Set<String> favoriteNewsSet = new HashSet<>(favoriteTopics);
                                                favoriteNewsSet.addAll(favoriteTopics);

                                                sharedPreferencesUtil.writeStringSetData(
                                                        SHARED_PREFERENCES_FILE_NAME,
                                                        SHARED_PREFERENCES_TOPICS_OF_INTEREST,
                                                        favoriteNewsSet);
                                            }
                                            userResponseCallback.onSuccessFromGettingUserPreferences();
                                        }
                                    }
                                });
                    }
                });*/

        // Utilizzo di Firestore per scaricare dati
        db.collection("users").document(idToken).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();

                    // Recupero del campo "cityOfInterest" dal documento
                    String countryOfInterest = document.getString("cityOfInterest");

                    // Salvataggio nel tuo SharedPreferences
                    sharedPreferencesUtil.writeStringData(
                            SHARED_PREFERENCES_FILE_NAME,
                            SHARED_PREFERENCES_CITY_OF_INTEREST,
                            countryOfInterest
                    );

                    // Recupero della lista "topicsOfInterest" dal documento
                    List<String> favoriteTopics = (List<String>) document.get("topicsOfInterest");

                    // Verifica e salvataggio della lista nei tuoi SharedPreferences
                    if (favoriteTopics != null && !favoriteTopics.isEmpty()) {
                        Set<String> favoriteNewsSet = new HashSet<>(favoriteTopics);
                        sharedPreferencesUtil.writeStringSetData(
                                SHARED_PREFERENCES_FILE_NAME,
                                SHARED_PREFERENCES_TOPICS_OF_INTEREST,
                                favoriteNewsSet
                        );
                    }

                    // Chiamata alla callback di successo
                    userResponseCallback.onSuccessFromGettingUserPreferences();
                } else {
                    // Gestione dell'errore, ad esempio stampando un log
                    Log.e(TAG, "Errore nel recupero dei dati da Firestore", task.getException());
                }
            }
        });

    }

    @Override
    public void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken) {

        // con SHARED_PREFERENCES_COUNTRY_OF_INTEREST indico il nome da dare alla collection su firebase
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_CITY_OF_INTEREST).setValue(favoriteCountry);

        // firebase non supporta direttamente un set o un array ma ha bisogno di una lista
        // quindi converto in Arraylist dichiarandone una nuova e passando come argomento il set      
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_TOPICS_OF_INTEREST).setValue(new ArrayList<>(favoriteTopics));

        Double lat = Double.parseDouble(sharedPreferencesUtil.readStringData(SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LATITUDE));
        Double lng = Double.parseDouble(sharedPreferencesUtil.readStringData(SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LONGITUDE));

        GeoPoint area = new GeoPoint(lat, lng);

        DocumentReference userRef = db.collection("users").document(idToken);

        userRef
                .update("area", area, "cityOfInterest", favoriteCountry, "cityHoodOfInterest", new ArrayList<>(favoriteTopics))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "DocumentSnapshot successfully updated!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error updating document", e);
                    }
                });

        getNotificationId(new NotificationIdCallback() {
            @Override
            public void onNotificationIdReceived(String notificationId) {
                if (notificationId != null) {
                    userRef
                            .update("notificationId", notificationId)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void aVoid) {
                                    Log.d(TAG, "DocumentSnapshot successfully updated!");
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Log.w(TAG, "Error updating document", e);
                                }
                            });
                }
            }
        });
    }

    public interface NotificationIdCallback {
        void onNotificationIdReceived(String notificationId);
    }

    // Add a callback interface to handle the notification IDs
    public interface NotificationIdsCallback {
        void onNotificationIdsReady(List<String> notificationIds);
    }

}

