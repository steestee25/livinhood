package it.unimib.livinhood.data.source.news;

import static it.unimib.livinhood.util.Constants.API_KEY_ERROR;
import static it.unimib.livinhood.util.Constants.RETROFIT_ERROR;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_PAGE_SIZE_VALUE;

import androidx.annotation.NonNull;

import it.unimib.livinhood.data.service.NewsApiService;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.util.ServiceLocator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Class to get news from a remote source using Retrofit.
 */
public class NewsRemoteDataSource extends BaseNewsRemoteDataSource {

    private final NewsApiService newsApiService;
    private final String apiKey;

    public NewsRemoteDataSource(String apiKey) {
        this.apiKey = apiKey;

        // istanzio logica che mi serve per fare la chiamata con retrofit
        this.newsApiService = ServiceLocator.getInstance().getNewsApiService();
    }

    @Override
    public void getNews(String country, int page) {
        Call<NewsApiResponse> newsResponseCall = newsApiService.getNews(country,
                TOP_HEADLINES_PAGE_SIZE_VALUE, page, apiKey);

        // Retrofit, usando enqueue, fa chiamata a nuovo thread in background
        newsResponseCall.enqueue(new Callback<NewsApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<NewsApiResponse> call,
                                   @NonNull Response<NewsApiResponse> response) {

                if (response.body() != null && response.isSuccessful() &&
                        !response.body().getStatus().equals("error")) {
                    // ho accesso a callback perchè NewsRemoteDataSource estende BaseNewsRemoteDataSource
                    // e, essendo, newsCallback dichiarata protected,posso accedervi
                    newsCallback.onSuccessFromRemote(response.body(), System.currentTimeMillis());

                } else {
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    newsCallback.onFailureFromRemote(new Exception(API_KEY_ERROR));
                }
            }

            // se fallisce proprio la chiamata
            @Override
            public void onFailure(@NonNull Call<NewsApiResponse> call, @NonNull Throwable t) {
                newsCallback.onFailureFromRemote(new Exception(RETROFIT_ERROR));
            }
        });
    }
}
