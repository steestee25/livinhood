package it.unimib.livinhood.data.source.news;

import java.util.List;

import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.news.NewsApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BaseNewsLocalDataSource {

    protected NewsCallback newsCallback;

    public void setNewsCallback(NewsCallback newsCallback) {
        this.newsCallback = newsCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getNews();
    public abstract void getFavoriteNews();
    public abstract void updateNews(News news);
    public abstract void deleteFavoriteNews();
    public abstract void insertNews(NewsApiResponse newsApiResponse);
    public abstract void insertNews(List<News> newsList);
    public abstract void deleteAll();
}
