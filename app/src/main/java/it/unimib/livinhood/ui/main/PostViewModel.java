package it.unimib.livinhood.ui.main;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;

/**
 * ViewModel to manage the list of Post and the list of favorite Post.
 */
public class PostViewModel extends ViewModel {

    private static final String TAG = PostViewModel.class.getSimpleName();

    private final IPostRepositoryWithLiveData postRepositoryWithLiveData;
    private int page;
    private int currentResults;
    private int totalResults;
    private boolean isLoading;
    private boolean firstLoading;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> postListLiveData;
    private MutableLiveData<Result> userPostListLiveData;

    public PostViewModel(IPostRepositoryWithLiveData iPostRepositoryWithLiveData) {
        this.postRepositoryWithLiveData = iPostRepositoryWithLiveData;
        this.page = 1;
        this.totalResults = 0;
        this.firstLoading = true;
    }

    /**
     * Returns the LiveData object associated with the
     * post list to the Fragment/Activity.
     * @return The LiveData object associated with the post list.
     */
    public MutableLiveData<Result> getPost(String country, long lastUpdate) {
        if (postListLiveData == null) {
            fetchPost(country, lastUpdate);
        }

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return postListLiveData;
    }

    /**
     * Returns the LiveData object associated with the
     * list of favorite post to the Fragment/Activity.
     * @return The LiveData object associated with the list of favorite post.
     */
    public MutableLiveData<Result> getUserPostLiveData(boolean isFirstLoading, String user) {
        if (userPostListLiveData == null) {
            getUserPost(isFirstLoading, user);
        }
        return userPostListLiveData;
    }

    /**
     * Updates the post status.
     * @param post The post to be updated.
     */
    public void updatePost(Post post) {
        postRepositoryWithLiveData.updatePost(post);
    }

    public void fetchPost(String country) {
        postRepositoryWithLiveData.fetchPost(country, page);
    }

    /**
     * It uses the Repository to download the post list
     * and to associate it with the LiveData object.
     */
    private void fetchPost(String country, long lastUpdate) {
        postListLiveData = postRepositoryWithLiveData.fetchPost(country, page, lastUpdate);
    }

    /**
     * It uses the Repository to get the list of favorite post
     * and to associate it with the LiveData object.
     */
    private void getUserPost(boolean firstLoading, String user) {
        userPostListLiveData = postRepositoryWithLiveData.getUserPost(firstLoading, user);
    }

    /**
     * Removes the post from the list of favorite post.
     * @param post The post to be removed from the list of favorite post.
     */
    public void removeFromFavorite(Post post) {
        postRepositoryWithLiveData.updatePost(post);
    }

    /**
     * Clears the list of favorite post.
     */
    public void deleteAllFavoritePost() {
        postRepositoryWithLiveData.deleteFavoritePost();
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

    public MutableLiveData<Result> getPostResponseLiveData() {
        return postListLiveData;
    }
}
