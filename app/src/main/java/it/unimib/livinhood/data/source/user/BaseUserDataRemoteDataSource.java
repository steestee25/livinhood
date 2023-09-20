package it.unimib.livinhood.data.source.user;

import android.widget.ImageView;

import java.util.Map;
import java.util.Set;

import it.unimib.livinhood.data.repository.user.UserResponseCallback;
import it.unimib.livinhood.model.user.User;

/**
 * Base class to get the user data from a remote source.
 */
// classe astratta per scrivere dati utente su struttura remota (Firebase Realtime Database)
public abstract class BaseUserDataRemoteDataSource {
    protected UserResponseCallback userResponseCallback;

    public void setUserResponseCallback(UserResponseCallback userResponseCallback) {
        this.userResponseCallback = userResponseCallback;
    }

    // salvo dati utente
    public abstract void saveUserData(User user);
    // ottengo preferenze dell'utente
    public abstract void getUserPreferences(String idToken);
    // salvo preferenze dell'utente
    public abstract void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken);
    public abstract void saveUserData(Map<String, Object> userFirestore);

    public abstract void addPoi(Map<String, Object> poiFirestore, ImageView chosenImage);

    public abstract void addPost(Map<String, Object> postFirestore, ImageView chosenImage);

    public abstract void addReport(Map<String, Object> reportFirestore, ImageView chosenImage);

    public abstract void updatePost(Map<String, Object> postFirestore);

    public abstract void deletePost(String postId, String url);
}
