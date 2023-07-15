package it.unimib.livinhood.data.repository.news;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.Result;

public interface INewsRepositoryWithLiveData {

    MutableLiveData<Result> fetchNews(String country, int page, long lastUpdate);

    void fetchNews(String country, int page);

    MutableLiveData<Result> getFavoriteNews(boolean firstLoading);

    void updateNews(News news);

    void deleteFavoriteNews();
}
