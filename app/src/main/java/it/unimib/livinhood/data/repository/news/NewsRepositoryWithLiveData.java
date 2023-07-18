package it.unimib.livinhood.data.repository.news;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.news.BaseFavoriteNewsDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsLocalDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsRemoteDataSource;
import it.unimib.livinhood.data.source.news.NewsCallback;
import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.model.news.NewsResponse;
import it.unimib.livinhood.model.Result;

/*
siccome NewsRepository...Data implementa NewsCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the news from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class NewsRepositoryWithLiveData implements INewsRepositoryWithLiveData, NewsCallback {

    private static final String TAG = NewsRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allNewsMutableLiveData;
    private final BaseNewsRemoteDataSource newsRemoteDataSource;
    private final BaseNewsLocalDataSource newsLocalDataSource;

    /*
     BaseNewsRemoteDataSource si occupa della chiamata all'API
     BaseNewsLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoriteNewsDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public NewsRepositoryWithLiveData(BaseNewsRemoteDataSource newsRemoteDataSource,
                                      BaseNewsLocalDataSource newsLocalDataSource
                                      ) {

        allNewsMutableLiveData = new MutableLiveData<>();
        this.newsRemoteDataSource = newsRemoteDataSource;
        this.newsLocalDataSource = newsLocalDataSource;
        // le DataSource settano la callback con il repository che mi ritrovo
        this.newsRemoteDataSource.setNewsCallback(this);
        this.newsLocalDataSource.setNewsCallback(this);
    }

    @Override
    public MutableLiveData<Result> fetchNews(String country, int page, long lastUpdate) {
        long currentTime = System.currentTimeMillis();

        // It gets the news from the Web Service if the last download
        // of the news has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            newsRemoteDataSource.getNews(country, page);
        } else {
            newsLocalDataSource.getNews();
        }
        return allNewsMutableLiveData;
    }

    public void fetchNews(String country, int page) {
        newsRemoteDataSource.getNews(country, page);
    }

    @Override
    public void onSuccessFromRemote(NewsApiResponse newsApiResponse, long lastUpdate) {
        newsLocalDataSource.insertNews(newsApiResponse);
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allNewsMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(NewsApiResponse newsApiResponse) {
        if (allNewsMutableLiveData.getValue() != null && allNewsMutableLiveData.getValue().isSuccess()) {
            List<News> newsList = ((Result.NewsResponseSuccess) allNewsMutableLiveData.getValue()).getData().getNewsList();
            newsList.addAll(newsApiResponse.getNewsList());
            newsApiResponse.setNewsList(newsList);
            Result.NewsResponseSuccess result = new Result.NewsResponseSuccess(newsApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allNewsMutableLiveData.postValue(result);
        } else {
            Result.NewsResponseSuccess result = new Result.NewsResponseSuccess(newsApiResponse);
            allNewsMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allNewsMutableLiveData.postValue(resultError);
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "News synchronized from remote");
    }

    @Override
    public void onSuccessDeletion() {

    }
}
