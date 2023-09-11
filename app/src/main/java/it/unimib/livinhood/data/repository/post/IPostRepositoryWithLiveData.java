package it.unimib.livinhood.data.repository.post;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IPostRepositoryWithLiveData {

    MutableLiveData<Result> fetchPost(String topic, int page, long lastUpdate, String lat, String lon);

    void fetchPost(String topic, int page, String lat, String lon);

    MutableLiveData<Result> getDiscoverPost(String latitude, String longitude);

    MutableLiveData<Result> getAllPost();

    MutableLiveData<Result> fetchPostUseLocation(Double lat, Double lon);

}
