package it.unimib.livinhood.ui.welcome;

import android.widget.ImageView;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Map;
import java.util.Set;

import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.user.User;

public class UserViewModel extends ViewModel {
    private static final String TAG = UserViewModel.class.getSimpleName();

    private final IUserRepository userRepository;
    private MutableLiveData<Result> userMutableLiveData;
    private MutableLiveData<Result> userFavoriteNewsMutableLiveData;
    private MutableLiveData<Result> userPreferencesMutableLiveData;
    private MutableLiveData<Boolean> userPOIMutableLiveData;
    private MutableLiveData<Boolean> userPostMutableLiveData;

    private boolean authenticationError;

    public UserViewModel(IUserRepository userRepository) {
        this.userRepository = userRepository;
        authenticationError = false;
    }

    public MutableLiveData<Result> getUserMutableLiveData(
            String email, String password, boolean isUserRegistered) {
        if (userMutableLiveData == null) {
            getUserData(email, password, isUserRegistered);
        }
        return userMutableLiveData;
    }

    public MutableLiveData<Result> getGoogleUserMutableLiveData(String token) {
        if (userMutableLiveData == null) {
            getUserData(token);
        }
        return userMutableLiveData;
    }

    public MutableLiveData<Result> getUserFavoriteNewsMutableLiveData(String idToken) {
        if (userFavoriteNewsMutableLiveData == null) {
            getUserFavoriteNews(idToken);
        }
        return userFavoriteNewsMutableLiveData;
    }

    // chiama metodo addPoi(passando poiFirestore e chosenImage)
    public MutableLiveData<Boolean> userUploadPOI(Map<String, Object> poiFirestore, ImageView chosenImage) {
        if (userPOIMutableLiveData == null) {
            addPoi(poiFirestore, chosenImage);
        }
        return userPOIMutableLiveData;
    }

    // chiama metodo addPost(passando postFirestore e chosenImage)
    public MutableLiveData<Boolean> userUploadPost(Map<String, Object> postFirestore, ImageView chosenImage) {
        if (userPostMutableLiveData == null) {
            addPost(postFirestore, chosenImage);
        }
        return userPostMutableLiveData;
    }

    public void saveUserPreferences(String favoriteCountry, Set<String> favoriteTopics, String idToken) {
        if (idToken != null) {
            userRepository.saveUserPreferences(favoriteCountry, favoriteTopics, idToken);
        }
    }

    public MutableLiveData<Result> getUserPreferences(String idToken) {
        if (idToken != null) {
            userPreferencesMutableLiveData = userRepository.getUserPreferences(idToken);
        }
        return userPreferencesMutableLiveData;
    }

    public User getLoggedUser() {
        return userRepository.getLoggedUser();
    }

    public MutableLiveData<Result> logout() {
        if (userMutableLiveData == null) {
            userMutableLiveData = userRepository.logout();
        } else {
            userRepository.logout();
        }

        return userMutableLiveData;
    }

    private void getUserFavoriteNews(String idToken) {
        userFavoriteNewsMutableLiveData = userRepository.getUserFavoriteNews(idToken);
    }

    public void getUser(String email, String password, boolean isUserRegistered) {
        userRepository.getUser(email, password, isUserRegistered);
    }

    public boolean isAuthenticationError() {
        return authenticationError;
    }

    public void setAuthenticationError(boolean authenticationError) {
        this.authenticationError = authenticationError;
    }

    private void getUserData(String email, String password, boolean isUserRegistered) {
        // invoca getUser di UserRepository per fare signIn o signUp
        userMutableLiveData = userRepository.getUser(email, password, isUserRegistered);
    }

    private void getUserData(String token) {
        userMutableLiveData = userRepository.getGoogleUser(token);
    }

    /**
     * Save user data on Firestore.
     *
     * @param userFirestore contains data to upload
     */
    public void saveUserData(Map<String, Object> userFirestore) {
        if (userFirestore.get("userId") != null) {
            userRepository.saveUserData(userFirestore);
        }
    }

    public void addPoi(Map<String, Object> poiFirestore, ImageView chosenImage) {
        // TODO aggiungere controlli se necessari
        userPOIMutableLiveData = userRepository.userUploadPOI(poiFirestore, chosenImage);
    }

    public void addPost(Map<String, Object> postFirestore, ImageView chosenImage) {
        // TODO aggiungere controlli se necessari
        userPostMutableLiveData = userRepository.userUploadPost(postFirestore, chosenImage);
    }
}
