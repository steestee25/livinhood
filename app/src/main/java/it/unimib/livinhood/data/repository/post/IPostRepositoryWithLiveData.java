package it.unimib.livinhood.data.repository.post;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IPostRepositoryWithLiveData {

    MutableLiveData<Result> fetchPost(String topic, int page, long lastUpdate);

    void fetchPost(String topic, int page);

    MutableLiveData<Result> getDiscoverPost(String latitude, String longitude);

    MutableLiveData<Result> getAllPost();
}
