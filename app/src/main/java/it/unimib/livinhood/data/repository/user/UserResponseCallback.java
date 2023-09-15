package it.unimib.livinhood.data.repository.user;

import it.unimib.livinhood.model.user.User;

public interface UserResponseCallback {
    void onSuccessFromAuthentication(User user);
    void onFailureFromAuthentication(String message);
    void onSuccessFromRemoteDatabase(User user);
    void onSuccessFromGettingUserPreferences();
    void onSuccessFromUploadingUserPOI(Boolean isUploaded);
    void onFailureFromUploadingUserPOI(Boolean isUploaded);
    void onSuccessFromUploadingUserPost(Boolean isUploaded);
    void onFailureFromUploadingUserPost(Boolean isUploaded);
    void onSuccessFromUploadingUserReport(Boolean isUploaded);
    void onFailureFromUploadingUserReport(Boolean isUploaded);
    void onFailureFromRemoteDatabase(String message);
    void onSuccessLogout();

    void onSuccessFromSendingEmail(boolean hsaBeenSend);

    void onSuccessFromUpdatingUserPost(boolean hasBeenUpdated);

    void onFailureFromUpdatingUserPost(boolean hasBeenUpdated);

    void onSuccesFromDeletingPost(boolean hasBeenDeleted);
}
