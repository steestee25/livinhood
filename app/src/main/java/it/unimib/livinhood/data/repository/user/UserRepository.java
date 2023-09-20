package it.unimib.livinhood.data.repository.user;

import android.widget.ImageView;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.unimib.livinhood.data.source.post.BasePostLocalDataSource;
import it.unimib.livinhood.data.source.post.PostCallback;
import it.unimib.livinhood.data.source.user.BaseUserAuthenticationRemoteDataSource;
import it.unimib.livinhood.data.source.user.BaseUserDataRemoteDataSource;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.user.User;

/**
 * Repository class to get the user information.
 */
public class UserRepository implements IUserRepository, UserResponseCallback, PostCallback {

    private static final String TAG = UserRepository.class.getSimpleName();

    private final BaseUserAuthenticationRemoteDataSource userRemoteDataSource;
    private final BaseUserDataRemoteDataSource userDataRemoteDataSource;
    private final BasePostLocalDataSource postLocalDataSource;
    private final MutableLiveData<Result> userMutableLiveData;
    private final MutableLiveData<Boolean> userForgotPasswordMutableLiveData;
    private final MutableLiveData<Result> userFavoriteNewsMutableLiveData;
    private final MutableLiveData<Result> userPreferencesMutableLiveData;
    private final MutableLiveData<Boolean> userPOIMutableLiveData;
    private final MutableLiveData<Boolean> userPostMutableLiveData;
    private final MutableLiveData<Boolean> userReportMutableLiveData;
    private final MutableLiveData<Boolean> userUpdatePostMutableLiveData;
    private final MutableLiveData<Boolean> userDeletePostMutableLiveData;

    private final MutableLiveData<ArrayList> placesMutableLiveData;

    // i parametri sono le classi che può usare come sorgenti
    public UserRepository(BaseUserAuthenticationRemoteDataSource userRemoteDataSource,
                          BaseUserDataRemoteDataSource userDataRemoteDataSource,
                          BasePostLocalDataSource postLocalDataSource) {
        this.userRemoteDataSource = userRemoteDataSource;
        this.userDataRemoteDataSource = userDataRemoteDataSource;
        this.postLocalDataSource = postLocalDataSource;
        this.userMutableLiveData = new MutableLiveData<>();
        this.userForgotPasswordMutableLiveData = new MutableLiveData<>();
        this.userPreferencesMutableLiveData = new MutableLiveData<>();
        this.userPOIMutableLiveData = new MutableLiveData<Boolean>();
        this.userPostMutableLiveData = new MutableLiveData<Boolean>();
        this.userReportMutableLiveData = new MutableLiveData<Boolean>();
        this.userFavoriteNewsMutableLiveData = new MutableLiveData<>();
        this.placesMutableLiveData = new MutableLiveData<>();
        this.userUpdatePostMutableLiveData = new MutableLiveData<Boolean>();
        this.userDeletePostMutableLiveData = new MutableLiveData<Boolean>();

        this.userRemoteDataSource.setUserResponseCallback(this);
        this.userDataRemoteDataSource.setUserResponseCallback(this);
        this.postLocalDataSource.setPostCallback(this);

    }

    @Override
    public MutableLiveData<Result> getUser(String email, String password, boolean isUserRegistered) {
        // mi permette di capire se sono arrivato da LoginFragment o RegisterFragment
        if (isUserRegistered) {
            // se sono in LoginFragment faccio signIn
            signIn(email, password);
        } else {
            // se sono in RegisterFragment faccio signUp
            signUp(email, password);
        }
        return userMutableLiveData;
    }

    @Override
    public MutableLiveData<Result> getGoogleUser(String idToken) {
        signInWithGoogle(idToken);
        return userMutableLiveData;
    }

    @Override
    public MutableLiveData<Result> getUserPreferences(String idToken) {
        userDataRemoteDataSource.getUserPreferences(idToken);
        return userPreferencesMutableLiveData;
    }

    @Override
    public User getLoggedUser() {
        return userRemoteDataSource.getLoggedUser();
    }

    @Override
    public MutableLiveData<Result> logout() {
        userRemoteDataSource.logout();
        return userMutableLiveData;
    }

    @Override
    public MutableLiveData<Boolean> userUploadPOI(Map<String, Object> poiFirestore, ImageView chosenImage) {
        userDataRemoteDataSource.addPoi(poiFirestore, chosenImage);
        return userPOIMutableLiveData;
    }

    @Override
    public MutableLiveData<Boolean> userUploadPost(Map<String, Object> postFirestore, ImageView chosenImage) {
        userDataRemoteDataSource.addPost(postFirestore, chosenImage);
        return userPostMutableLiveData;
    }

    @Override
    public MutableLiveData<Boolean> userUploadReport(Map<String, Object> reportFirestore, ImageView chosenImage) {
        userDataRemoteDataSource.addReport(reportFirestore, chosenImage);
        return userReportMutableLiveData;
    }

    @Override
    public void signUp(String email, String password) {
        userRemoteDataSource.signUp(email, password);
    }

    @Override
    public void signIn(String email, String password) {
        userRemoteDataSource.signIn(email, password);
    }

    @Override
    public void signInWithGoogle(String token) {
        userRemoteDataSource.signInWithGoogle(token);
    }

    // salva preferenze PostPreferencesActivity
    @Override
    public void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken) {
        userDataRemoteDataSource.saveUserPreferences(favoriteCountry, favoriteTopics, idToken);
    }

    @Override
    public void saveUserData(Map<String, Object> userFirestore) {
        userDataRemoteDataSource.saveUserData(userFirestore);
    }

    @Override
    public MutableLiveData<Boolean> updatePost(Map<String, Object> postFirestore) {
        userDataRemoteDataSource.updatePost(postFirestore);
        return userUpdatePostMutableLiveData;
    }

    @Override
    public MutableLiveData<Boolean> userDeletePost(String postId, String url) {
        userDataRemoteDataSource.deletePost(postId, url);
        return userDeletePostMutableLiveData;
    }

    @Override
    public void onSuccessFromAuthentication(User user) {
        if (user != null) {
            userDataRemoteDataSource.saveUserData(user);
        }
    }

    @Override
    public void onFailureFromAuthentication(String message) {
        Result.Error result = new Result.Error(message);
        userMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromRemoteDatabase(User user) {
        Map<String, Object> userFirestore = new HashMap<>();
        userFirestore.put("email", user.getEmail());
        userFirestore.put("username", user.getUsername());
        userFirestore.put("userId", user.getIdToken());
        Timestamp dateTime = Timestamp.now();
        userFirestore.put("lastAccess", dateTime);

        saveUserData(userFirestore);


        Result.UserResponseSuccess result = new Result.UserResponseSuccess(user);
        userMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromGettingUserPreferences() {
        userPreferencesMutableLiveData.postValue(new Result.UserResponseSuccess(null));
    }

    @Override
    public void onSuccessFromUploadingUserPOI(Boolean isUploaded) {
//        Log.d(TAG, "onSuccessFromUploadingUserPOI: " + isUploaded);
        userPOIMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onFailureFromUploadingUserPOI(Boolean isUploaded) {
//        Log.d(TAG, "onFailureFromUploadingUserPOI: " + isUploaded);
        userPOIMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onFailureFromRemoteDatabase(String message) {
        Result.Error result = new Result.Error(message);
        userMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromUploadingUserPost(Boolean isUploaded) {
        userPostMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onFailureFromUploadingUserPost(Boolean isUploaded) {
        userPostMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onSuccessFromUploadingUserReport(Boolean isUploaded) {
        userReportMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onFailureFromUploadingUserReport(Boolean isUploaded) {
        userReportMutableLiveData.postValue(isUploaded);
    }

    @Override
    public void onSuccessLogout() {
        postLocalDataSource.deleteAll();
    }

    @Override
    public void onSuccessFromSendingEmail(boolean hsaBeenSend) {
        userForgotPasswordMutableLiveData.postValue(hsaBeenSend);
    }

    @Override
    public void onSuccessFromUpdatingUserPost(boolean hasBeenUpdated) {
        userUpdatePostMutableLiveData.postValue(hasBeenUpdated);
    }

    @Override
    public void onFailureFromUpdatingUserPost(boolean hasBeenUpdated) {
        userUpdatePostMutableLiveData.postValue(hasBeenUpdated);
    }

    @Override
    public void onSuccesFromDeletingPost(boolean hasBeenDeleted) {
        userDeletePostMutableLiveData.postValue(hasBeenDeleted);
    }

    @Override
    public MutableLiveData<Boolean> sendEmailToRestorePassowrd(String email) {
        userRemoteDataSource.sendEmailToRestorePassowrd(email);
        return userForgotPasswordMutableLiveData;
    }

    /* PostCallback methods */
    @Override
    public void onSuccessFromRemote(PostApiResponse postApiResponse, long lastUpdate) {

    }

    @Override
    public void onSuccessFromRemote(List<Post> postList) {

    }

    @Override
    public void onSuccessFromRemoteDiscoverPost(PostApiResponse postApiResponse, long lastUpdate) {

    }

    @Override
    public void onSuccessFromRemoteDiscoverPost(List<Post> postList) {

    }

    @Override
    public void onFailureFromRemoteDiscoverPost(Exception exception) {

    }

    @Override
    public void onSuccessFromRemoteAllPost(List<Post> postList) {

    }

    @Override
    public void onFailureFromRemoteAllPost(Exception exception) {

    }

    @Override
    public void onSuccessFromRemoteUseLocation(List<Post> postList) {

    }

    @Override
    public void onFailureFromRemote(Exception exception) {

    }

    @Override
    public void onSuccessFromLocal(PostApiResponse postApiResponse) {

    }

    @Override
    public void onFailureFromLocal(Exception exception) {

    }

    @Override
    public void onSuccessFromCloudReading(List<Post> postList) {

    }

    @Override
    public void onSuccessFromCloudWriting(Post post) {

    }

    @Override
    public void onFailureFromCloud(Exception exception) {

    }

    @Override
    public void onSuccessSynchronization() {

    }

    @Override
    public void onSuccessDeletion() {
        Result.UserResponseSuccess result = new Result.UserResponseSuccess(null);
        userMutableLiveData.postValue(result);
    }
}
