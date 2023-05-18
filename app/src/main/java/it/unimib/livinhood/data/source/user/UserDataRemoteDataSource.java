package it.unimib.livinhood.data.source.user;

import static it.unimib.livinhood.util.Constants.FIREBASE_FAVORITE_NEWS_COLLECTION;
import static it.unimib.livinhood.util.Constants.FIREBASE_REALTIME_DATABASE;
import static it.unimib.livinhood.util.Constants.FIREBASE_USERS_COLLECTION;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_COUNTRY_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPICS_OF_INTEREST;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import it.unimib.livinhood.model.News;
import it.unimib.livinhood.model.User;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class that gets the user information using Firebase Realtime Database.
 */
public class UserDataRemoteDataSource extends BaseUserDataRemoteDataSource {

    private static final String TAG = UserDataRemoteDataSource.class.getSimpleName();

    private final DatabaseReference databaseReference;
    FirebaseFirestore db = null;
    private final SharedPreferencesUtil sharedPreferencesUtil;

    private StorageReference storageRef = null;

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
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void aVoid) {
                                    userResponseCallback.onSuccessFromRemoteDatabase(user);
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    userResponseCallback.onFailureFromRemoteDatabase(e.getLocalizedMessage());
                                }
                            });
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
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "User data successfully saved!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error saving user data", e);
                    }
                });
    }

    @Override
    public void addPoi(Map<String, Object> poiFirestore, ImageView chosenImage) {
        collectionName = "pointOfInterests";

        // upload image of the pointOfInterest
        // TODO mettere observer che ottiene link alla immagine
        imageUrl = uploadImage(chosenImage, collectionName);

        // Add a new document with a generated ID
        DocumentReference newPOIRef = db.collection(collectionName).document();

        poiFirestore.put("image", imageUrl);
        poiFirestore.put("poiId", newPOIRef.getId());

        // TODO controllare se esiste già poi uguale (controllare se coordinate area sono le stesse) e ritornare oggetto/risultato

        newPOIRef.set(poiFirestore)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "POI successfully created!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error creating POI", e);
                    }
                });
    }

    @Override
    public void addPost(Map<String, Object> postFirestore, ImageView chosenImage) {
        collectionName = "posts";

        // upload image of the pointOfInterest
        // TODO mettere observer che ottiene link alla immagine
        imageUrl = uploadImage(chosenImage, collectionName);

        // Add a new document with a generated ID
        DocumentReference newPostRef = db.collection(collectionName).document();

        postFirestore.put("image", imageUrl);
        postFirestore.put("postId", newPostRef.getId());

        // TODO controllare se esiste già post uguale (controllare se coordinate area sono le stesse) e ritornare oggetto/risultato
        // TODO ottenere POI relativo al post

        newPostRef.set(postFirestore)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "Post successfully created!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error creating POI", e);
                    }
                });
    }

    private String uploadImage(ImageView chosenImage, String collectionName) {
        // generate an imageId
        String imageId = UUID.randomUUID().toString();

        // Create a reference to 'pointOfInterests/{imageId}.jpg'
        StorageReference pointOfInterestsRef = storageRef.child(collectionName+"/" + imageId + ".jpg");

        // Get the data from an ImageView as bytes
        chosenImage.setDrawingCacheEnabled(true);
        chosenImage.buildDrawingCache();
        Bitmap bitmap = ((BitmapDrawable) chosenImage.getDrawable()).getBitmap();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] dataImage = baos.toByteArray();

        AtomicReference<Boolean> isUploaded = new AtomicReference<>(false);

        UploadTask uploadTask = pointOfInterestsRef.putBytes(dataImage);
        uploadTask.addOnFailureListener(exception -> {
            // Handle unsuccessful uploads
        }).addOnSuccessListener(taskSnapshot -> {
            isUploaded.set(true);
        });

        String tmp = "https://firebasestorage.googleapis.com/v0/b/livinhood-e6dab.appspot.com/o/" + collectionName + "%2F" + imageId + ".jpg?alt=media&token=210e6820-cf72-4e32-a241-d52d1c3bf123";
        // TODO implementare controllo
        /*if (isUploaded.get() == true) {
            tmp = "https://firebasestorage.googleapis.com/v0/b/livinhood-e6dab.appspot.com/o/" + collectionName + "%2F" + imageId + ".jpg?alt=media&token=210e6820-cf72-4e32-a241-d52d1c3bf123";
        }
        */
        return tmp;
    }


    @Override
    public void getUserFavoriteNews(String idToken) {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(FIREBASE_FAVORITE_NEWS_COLLECTION).get().addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.d(TAG, "Error getting data", task.getException());
                        userResponseCallback.onFailureFromRemoteDatabase(task.getException().getLocalizedMessage());
                    } else {
                        Log.d(TAG, "Successful read: " + task.getResult().getValue());

                        List<News> newsList = new ArrayList<>();
                        for (DataSnapshot ds : task.getResult().getChildren()) {
                            News news = ds.getValue(News.class);
                            newsList.add(news);
                        }

                        userResponseCallback.onSuccessFromRemoteDatabase(newsList);
                    }
                });
    }

    @Override
    public void getUserPreferences(String idToken) {
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_COUNTRY_OF_INTEREST).get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String countryOfInterest = task.getResult().getValue(String.class);
                        sharedPreferencesUtil.writeStringData(
                                SHARED_PREFERENCES_FILE_NAME,
                                SHARED_PREFERENCES_COUNTRY_OF_INTEREST,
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
                });
    }

    @Override
    public void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken) {
        //TODO Add listeners to manage error cases

        // con SHARED_PREFERENCES_COUNTRY_OF_INTEREST indico il nome da dare alla collection su firebase
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_COUNTRY_OF_INTEREST).setValue(favoriteCountry);

        // firebase non supporta direttamente un set o un array ma ha bisogno di una lista
        // quindi converto in Arraylist dichiarandone una nuova e passando come argomento il set      
        databaseReference.child(FIREBASE_USERS_COLLECTION).child(idToken).
                child(SHARED_PREFERENCES_TOPICS_OF_INTEREST).setValue(new ArrayList<>(favoriteTopics));
    }
}
