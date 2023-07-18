package it.unimib.livinhood.ui.main;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;

/**
 * ViewModel to manage the list of Post and the list of favorite Post.
 */
public class PostUserViewModel extends ViewModel {

    private static final String TAG = PostUserViewModel.class.getSimpleName();

    private final IPostUserRepositoryWithLiveData postUserRepositoryWithLiveData;
    private int page;
    private int currentResults;
    private int totalResults;
    private boolean isLoading;
    private boolean firstLoading;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> postUserListLiveData;

    public PostUserViewModel(IPostUserRepositoryWithLiveData iPostRepositoryWithLiveData) {
        this.postUserRepositoryWithLiveData = iPostRepositoryWithLiveData;
        this.page = 1;
        this.totalResults = 0;
        this.firstLoading = true;
    }

    /**
     * Returns the LiveData object associated with the
     * post list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the post list.
     */
    public MutableLiveData<Result> getPost(String user, long lastUpdate) {
        if (postUserListLiveData == null) {
            fetchPost(user, lastUpdate);
        }

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return postUserListLiveData;
    }

    /**
     * Returns the LiveData object associated with the
     * list of favorite post to the Fragment/Activity.
     *
     * @return The LiveData object associated with the list of favorite post.
     */
    public MutableLiveData<Result> getUserPostLiveData(boolean isFirstLoading, String user) {
        if (postUserListLiveData == null) {
            getUserPost(isFirstLoading, user);
        }
        return postUserListLiveData;
    }

    /**
     * Updates the post status.
     *
     * @param post The post to be updated.
     */
    public void updatePost(PostUser post) {
        postUserRepositoryWithLiveData.updatePostUser(post);
    }

    public void fetchPost(String user) {
        postUserRepositoryWithLiveData.fetchPostUser(user, page);
    }

    /**
     * It uses the Repository to download the post list
     * and to associate it with the LiveData object.
     */
    private void fetchPost(String user, long lastUpdate) {
        postUserListLiveData = postUserRepositoryWithLiveData.fetchPostUser(user, page, lastUpdate);
    }

    /**
     * It uses the Repository to get the list of favorite post
     * and to associate it with the LiveData object.
     */
    private void getUserPost(boolean firstLoading, String user) {
        postUserListLiveData = postUserRepositoryWithLiveData.getUserPost(firstLoading, user);
    }

    /**
     * Removes the post from the list of favorite post.
     *
     * @param post The post to be removed from the list of favorite post.
     */
    public void removeFromFavorite(PostUser post) {
        postUserRepositoryWithLiveData.updatePostUser(post);
    }

    /**
     * Clears the list of favorite post.
     */
    public void deleteAllFavoritePost() {
        postUserRepositoryWithLiveData.deleteFavoritePostUser();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public int getCurrentResults() {
        return currentResults;
    }

    public void setCurrentResults(int currentResults) {
        this.currentResults = currentResults;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    public boolean isFirstLoading() {
        return firstLoading;
    }

    public void setFirstLoading(boolean firstLoading) {
        this.firstLoading = firstLoading;
    }

    public MutableLiveData<Result> getPostUserResponseLiveData() {
        return postUserListLiveData;
    }
}
