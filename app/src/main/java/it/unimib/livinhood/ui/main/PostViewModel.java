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
    private MutableLiveData<Result> discoverPostListLiveData;
    private MutableLiveData<Result> postListLiveDataForMap;
    private MutableLiveData<Result> postListLiveDataUseLocation;

    public PostViewModel(IPostRepositoryWithLiveData iPostRepositoryWithLiveData) {
        this.postRepositoryWithLiveData = iPostRepositoryWithLiveData;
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
    public MutableLiveData<Result> getPost(String topic, long lastUpdate, String lat, String lon) {
       /* if (postListLiveData == null) {
            fetchPost(topic, lastUpdate);
        }*/
        fetchPost(topic, lastUpdate, lat, lon);

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return postListLiveData;
    }

    public MutableLiveData<Result> getPostUseLocation(Double lat, Double lon) {
       /* if (postListLiveData == null) {
            fetchPost(topic, lastUpdate);
        }*/
        fetchPostUseLocation(lat, lon);

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return postListLiveDataUseLocation;
    }

    public void fetchPost(String topic, String lat, String lon) {
        postRepositoryWithLiveData.fetchPost(topic, page, lat, lon);
    }

    public void fetchPostUseLocation(Double lat, Double lon) {
        postListLiveDataUseLocation = postRepositoryWithLiveData.fetchPostUseLocation(lat, lon);
    }

    /**
     * It uses the Repository to download the post list
     * and to associate it with the LiveData object.
     */
    private void fetchPost(String topic, long lastUpdate, String lat, String lon) {
        postListLiveData = postRepositoryWithLiveData.fetchPost(topic, page, lastUpdate, lat, lon);
    }

    /**
     * Returns the LiveData object associated with the
     * list of favorite news to the Fragment/Activity.
     *
     * @return The LiveData object associated with the list of favorite news.
     */
    public MutableLiveData<Result> getDiscoverPostLiveData(String latitude, String longitude) {
//        if (discoverPostListLiveData == null) {
//            getDiscoverPost(latitude, longitude);
//        }

        // esegue chiamata con nuove coordinate ogni volta che si sceglie un pointOfInterest
        getDiscoverPost(latitude, longitude);
        return discoverPostListLiveData;
    }

    /**
     * It uses the Repository to get the list of favorite news
     * and to associate it with the LiveData object.
     */
    private void getDiscoverPost(String latitude, String longitude) {
        discoverPostListLiveData = postRepositoryWithLiveData.getDiscoverPost(latitude, longitude);
    }

    /**
     * Returns the LiveData object associated with the
     * post list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the post list.
     */
    public MutableLiveData<Result> getAllPostLiveData() {
        getAllPost();
        return postListLiveDataForMap;
    }

    private void getAllPost() {
        postListLiveDataForMap = postRepositoryWithLiveData.getAllPost();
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
