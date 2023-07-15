package it.unimib.livinhood.data.repository.post;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;

public interface IPostRepositoryWithLiveData {

    MutableLiveData<Result> fetchPost(String country, int page, long lastUpdate);

    void fetchPost(String country, int page);

    MutableLiveData<Result> getUserPost(boolean firstLoading, String user);

    void updatePost(Post post);

    void deleteFavoritePost();
}
