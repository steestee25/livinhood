package it.unimib.livinhood.data.repository.user;

import android.widget.ImageView;

import androidx.lifecycle.MutableLiveData;

import java.util.Map;
import java.util.Set;

import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.user.User;

public interface IUserRepository {
    MutableLiveData<Result> getUser(String email, String password, boolean isUserRegistered);
    MutableLiveData<Result> getGoogleUser(String idToken);
    MutableLiveData<Result> getUserPreferences(String idToken);
    MutableLiveData<Boolean> userUploadPOI(Map<String, Object> poiFirestore, ImageView chosenImage);
    MutableLiveData<Boolean> userUploadPost(Map<String, Object> postFirestore, ImageView chosenImage);
    MutableLiveData<Boolean> userUploadReport(Map<String, Object> reportFirestore, ImageView chosenImage);

    MutableLiveData<Result> logout();
    User getLoggedUser();
    void signUp(String email, String password);
    void signIn(String email, String password);
    void signInWithGoogle(String token);
    void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken);

    void saveUserData(Map<String, Object> userFirestore);

    MutableLiveData<Boolean> sendEmailToRestorePassowrd(String email);

    MutableLiveData<Boolean> updatePost(Map<String, Object> postFirestore);

    MutableLiveData<Boolean> userDeletePost(String postId, String url);
}
