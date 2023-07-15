package it.unimib.livinhood.data.service;

import it.unimib.livinhood.model.post.PostApiResponse;
import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Interface for Service to get news from the Web Service.
 */
public interface PostApiService {
    @GET("projects/livinhood-e6dab/databases/(default)/documents/posts")
    Call<PostApiResponse> getPost();
}
