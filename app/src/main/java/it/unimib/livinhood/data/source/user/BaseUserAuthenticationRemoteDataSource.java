package it.unimib.livinhood.data.source.user;

import java.util.Map;

import it.unimib.livinhood.data.repository.user.UserResponseCallback;
import it.unimib.livinhood.model.user.User;

/**
 * Base class to manage the user authentication.
 */
public abstract class BaseUserAuthenticationRemoteDataSource {
    protected UserResponseCallback userResponseCallback;

    // callback per notificare il repository quando un'operazione è andata a termine
    public void setUserResponseCallback(UserResponseCallback userResponseCallback) {
        this.userResponseCallback = userResponseCallback;
    }

    // metodi da offrire all'esterno
    public abstract User getLoggedUser();
    public abstract void logout();
    public abstract void signUp(String email, String password);
    public abstract void signIn(String email, String password);
    // genera in automatica il profilo sul database
    public abstract void signInWithGoogle(String idToken);

    public abstract void sendEmailToRestorePassowrd(String email);
}
