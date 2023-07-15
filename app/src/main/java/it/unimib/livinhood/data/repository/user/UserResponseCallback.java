package it.unimib.livinhood.data.repository.user;

import java.util.List;

import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.user.User;

public interface UserResponseCallback {
    void onSuccessFromAuthentication(User user);
    void onFailureFromAuthentication(String message);
    void onSuccessFromRemoteDatabase(User user);
    void onSuccessFromRemoteDatabase(List<News> newsList);
    void onSuccessFromGettingUserPreferences();
    void onSuccessFromUploadingUserPOI(Boolean isUploaded);
    void onFailureFromUploadingUserPOI(Boolean isUploaded);
    void onSuccessFromUploadingUserPost(Boolean isUploaded);
    void onFailureFromUploadingUserPost(Boolean isUploaded);
    void onFailureFromRemoteDatabase(String message);
    void onSuccessLogout();

}
