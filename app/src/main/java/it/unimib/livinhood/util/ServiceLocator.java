package it.unimib.livinhood.util;

import android.app.Application;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.database.NewsRoomDatabase;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.news.NewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.point_of_interest.IPointOfInterestRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.point_of_interest.PointOfInterestRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post.PostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.PostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.data.repository.user.UserRepository;
import it.unimib.livinhood.data.repository.weather.IWeatherRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.weather.WeatherRepositoryWithLiveData;
import it.unimib.livinhood.data.service.NewsApiService;
import it.unimib.livinhood.data.service.WeatherApiService;
import it.unimib.livinhood.data.source.news.BaseNewsLocalDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsRemoteDataSource;
import it.unimib.livinhood.data.source.news.NewsLocalDataSource;
import it.unimib.livinhood.data.source.news.NewsMockRemoteDataSource;
import it.unimib.livinhood.data.source.news.NewsRemoteDataSource;
import it.unimib.livinhood.data.source.point_of_interest.BasePointOfInterestLocalDataSource;
import it.unimib.livinhood.data.source.point_of_interest.BasePointOfInterestRemoteDataSource;
import it.unimib.livinhood.data.source.point_of_interest.PointOfInterestLocalDataSource;
import it.unimib.livinhood.data.source.point_of_interest.PointOfInterestRemoteDataSource;
import it.unimib.livinhood.data.source.post.BaseDiscoverPostRemoteDataSource;
import it.unimib.livinhood.data.source.post.DiscoverPostRemoteDataSource;
import it.unimib.livinhood.data.source.post_user.BasePostUserLocalDataSource;
import it.unimib.livinhood.data.source.post_user.BasePostUserRemoteDataSource;
import it.unimib.livinhood.data.source.post.BasePostLocalDataSource;
import it.unimib.livinhood.data.source.post.BasePostRemoteDataSource;
import it.unimib.livinhood.data.source.post_user.PostUserLocalDataSource;
import it.unimib.livinhood.data.source.post_user.PostUserRemoteDataSource;
import it.unimib.livinhood.data.source.post.PostLocalDataSource;
import it.unimib.livinhood.data.source.post.PostMockRemoteDataSource;
import it.unimib.livinhood.data.source.post.PostRemoteDataSource;
import it.unimib.livinhood.data.source.user.BaseUserAuthenticationRemoteDataSource;
import it.unimib.livinhood.data.source.user.BaseUserDataRemoteDataSource;
import it.unimib.livinhood.data.source.user.UserAuthenticationRemoteDataSource;
import it.unimib.livinhood.data.source.user.UserDataRemoteDataSource;
import it.unimib.livinhood.data.source.weather.BaseWeatherLocalDataSource;
import it.unimib.livinhood.data.source.weather.BaseWeatherRemoteDataSource;
import it.unimib.livinhood.data.source.weather.WeatherLocalDataSource;
import it.unimib.livinhood.data.source.weather.WeatherRemoteDataSource;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;


/**
 * Registry to provide the dependencies for the classes
 * used in the application.
 */
public class ServiceLocator {

    private static volatile ServiceLocator INSTANCE = null;

    private ServiceLocator() {
    }

    /**
     * Returns an instance of ServiceLocator class.
     *
     * @return An instance of ServiceLocator.
     */
    public static ServiceLocator getInstance() {
        if (INSTANCE == null) {
            synchronized (ServiceLocator.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ServiceLocator();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Returns an instance of NewsApiService class using Retrofit.
     *
     * @return an instance of NewsApiService.
     */
    public NewsApiService getNewsApiService() {
        Retrofit retrofit = new Retrofit.Builder().baseUrl(Constants.NEWS_API_BASE_URL).
                addConverterFactory(GsonConverterFactory.create()).build();
        return retrofit.create(NewsApiService.class);
    }

    /**
     * Returns an instance of NewsApiService class using Retrofit.
     *
     * @return an instance of NewsApiService.
     */
    public WeatherApiService getWeatherApiService() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        httpClient.addInterceptor(logging); // Aggiungi l'interceptor alle richieste HTTP

        Retrofit retrofit = new Retrofit.Builder().baseUrl(Constants.WEATHER_API_BASE_URL).
                addConverterFactory(GsonConverterFactory.create()).client(httpClient.build()).build();
        return retrofit.create(WeatherApiService.class);
    }

    /**
     * Returns an instance of NewsRoomDatabase class to manage Room database.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of NewsRoomDatabase.
     */
    public NewsRoomDatabase getNewsDao(Application application) {
        return NewsRoomDatabase.getDatabase(application);
    }

    /**
     * Returns an instance of PostRoomDatabase class to manage Room database.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of PostRoomDatabase.
     */
    public PostRoomDatabase getPostDao(Application application) {
        return PostRoomDatabase.getDatabase(application);
    }

    /**
     * Returns an instance of INewsRepositoryWithLiveData.
     *
     * @param application Param for accessing the global application state.
     * @param debugMode   Param to establish if the application is run in debug mode.
     * @return An instance of INewsRepositoryWithLiveData.
     */
    public INewsRepositoryWithLiveData getNewsRepository(Application application, boolean debugMode) {
        BaseNewsRemoteDataSource newsRemoteDataSource;
        BaseNewsLocalDataSource newsLocalDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        if (debugMode) {
            JSONParserUtil jsonParserUtil = new JSONParserUtil(application);
            newsRemoteDataSource =
                    new NewsMockRemoteDataSource(jsonParserUtil, JSONParserUtil.JsonParserType.GSON);
        } else {
            newsRemoteDataSource =
                    new NewsRemoteDataSource(application.getString(R.string.news_api_key));
        }

        newsLocalDataSource = new NewsLocalDataSource(getNewsDao(application),
                sharedPreferencesUtil, dataEncryptionUtil);


        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 3 classi */
        return new NewsRepositoryWithLiveData(newsRemoteDataSource,
                newsLocalDataSource);
    }

    /**
     * Returns an instance of INewsRepositoryWithLiveData.
     *
     * @param application Param for accessing the global application state.
     * @param debugMode   Param to establish if the application is run in debug mode.
     * @return An instance of INewsRepositoryWithLiveData.
     */
    public IPostRepositoryWithLiveData getPostRepository(Application application, boolean debugMode) {
        BasePostRemoteDataSource postRemoteDataSource;
        BasePostLocalDataSource postLocalDataSource;
        BaseDiscoverPostRemoteDataSource discoverPostDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        if (debugMode) {
            JSONPostParserUtil jsonParserUtil = new JSONPostParserUtil(application);
            postRemoteDataSource =
                    new PostMockRemoteDataSource(jsonParserUtil, JSONPostParserUtil.JsonParserType.GSON);
        } else {
            postRemoteDataSource =
                    new PostRemoteDataSource();
        }

        postLocalDataSource = new PostLocalDataSource(getPostDao(application),
                sharedPreferencesUtil, dataEncryptionUtil);

        discoverPostDataSource = new DiscoverPostRemoteDataSource();

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 3 classi */
        return new PostRepositoryWithLiveData(postRemoteDataSource,
                postLocalDataSource, discoverPostDataSource);
    }

    /**
     * Returns an instance of INewsRepositoryWithLiveData.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of INewsRepositoryWithLiveData.
     */
    public IPostUserRepositoryWithLiveData getPostUserRepository(Application application) {
        BasePostUserRemoteDataSource postRemoteDataSource;
        BasePostUserLocalDataSource postLocalDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        postRemoteDataSource =
                new PostUserRemoteDataSource(application.getString(R.string.news_api_key));

        postLocalDataSource = new PostUserLocalDataSource(getPostDao(application),
                sharedPreferencesUtil, dataEncryptionUtil);

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 2 classi */
        return new PostUserRepositoryWithLiveData(postRemoteDataSource, postLocalDataSource);
    }

    /**
     * Returns an instance of INewsRepositoryWithLiveData.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of INewsRepositoryWithLiveData.
     */
    public IPointOfInterestRepositoryWithLiveData getPointOfInterestRepository(Application application) {
        BasePointOfInterestRemoteDataSource pointOfInterestRemoteDataSource;
        BasePointOfInterestLocalDataSource pointOfInteresetLocalDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        pointOfInterestRemoteDataSource =
                new PointOfInterestRemoteDataSource();

        pointOfInteresetLocalDataSource = new PointOfInterestLocalDataSource(getPostDao(application),
                sharedPreferencesUtil, dataEncryptionUtil);

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 2 classi */
        return new PointOfInterestRepositoryWithLiveData(pointOfInterestRemoteDataSource, pointOfInteresetLocalDataSource);
    }

    /**
     * Creates an instance of IUserRepository.
     *
     * @return An instance of IUserRepository.
     */
    // stessa cosa fatta per le News viene fatta per User
    public IUserRepository getUserRepository(Application application) {
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);

        BaseUserAuthenticationRemoteDataSource userRemoteAuthenticationDataSource =
                new UserAuthenticationRemoteDataSource();

        BaseUserDataRemoteDataSource userDataRemoteDataSource =
                new UserDataRemoteDataSource(sharedPreferencesUtil);

        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        BaseNewsLocalDataSource newsLocalDataSource =
                new NewsLocalDataSource(getNewsDao(application), sharedPreferencesUtil,
                        dataEncryptionUtil);

        return new UserRepository(userRemoteAuthenticationDataSource,
                userDataRemoteDataSource, newsLocalDataSource);
    }

    /**
     * Returns an instance of INewsRepositoryWithLiveData.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of INewsRepositoryWithLiveData.
     */
    public IWeatherRepositoryWithLiveData getWeatherRepository(Application application) {
        BaseWeatherRemoteDataSource weatherRemoteDataSource;
        BaseWeatherLocalDataSource weatherLocalDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        weatherRemoteDataSource =
                new WeatherRemoteDataSource();

        weatherLocalDataSource = new WeatherLocalDataSource();

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 2 classi */
        return new WeatherRepositoryWithLiveData(weatherRemoteDataSource, weatherLocalDataSource);
    }

}
