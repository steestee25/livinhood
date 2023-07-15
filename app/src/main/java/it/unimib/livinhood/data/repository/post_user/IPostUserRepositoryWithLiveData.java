package it.unimib.livinhood.data.repository.post_user;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;

public interface IPostUserRepositoryWithLiveData {

    MutableLiveData<Result> fetchPostUser(String user, int page, long lastUpdate);

    void fetchPostUser(String user, int page);

    MutableLiveData<Result> getUserPost(boolean firstLoading, String user);

    void updatePostUser(PostUser post);
    void deleteFavoritePostUser();

}
