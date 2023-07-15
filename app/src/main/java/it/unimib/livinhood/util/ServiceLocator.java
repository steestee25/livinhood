package it.unimib.livinhood.util;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;

import android.app.Application;

import java.io.IOException;
import java.security.GeneralSecurityException;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.database.NewsRoomDatabase;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.data.database.PostUserRoomDatabase;
import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.news.NewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post.PostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.PostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.data.repository.user.UserRepository;
import it.unimib.livinhood.data.service.NewsApiService;
import it.unimib.livinhood.data.service.PostApiService;
import it.unimib.livinhood.data.source.news.BaseFavoriteNewsDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsLocalDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsRemoteDataSource;
import it.unimib.livinhood.data.source.news.FavoriteNewsDataSource;
import it.unimib.livinhood.data.source.news.NewsLocalDataSource;
import it.unimib.livinhood.data.source.news.NewsMockRemoteDataSource;
import it.unimib.livinhood.data.source.news.NewsRemoteDataSource;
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
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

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

    public PostApiService getPostApiService() {
        // Configurazione del client HTTP con log
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

        /*// Aggiunta dell'interceptor per i log delle richieste e risposte
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {
            @Override
            public void log(String message) {
                System.out.println(message);
            }
        });
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.addInterceptor(loggingInterceptor);*/

        Retrofit retrofit = new Retrofit.Builder().baseUrl(Constants.POST_FIRESTORE_API_URL).
                addConverterFactory(GsonConverterFactory.create()).client(httpClient.build()).build();
        return retrofit.create(PostApiService.class);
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
     * Returns an instance of PostRoomDatabase class to manage Room database.
     *
     * @param application Param for accessing the global application state.
     * @return An instance of PostRoomDatabase.
     */
    public PostUserRoomDatabase getPostUserDao(Application application) {
        return PostUserRoomDatabase.getDatabase(application);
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
        BaseFavoriteNewsDataSource favoriteNewsDataSource;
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

        try {
            favoriteNewsDataSource = new FavoriteNewsDataSource(dataEncryptionUtil.
                    readSecretDataWithEncryptedSharedPreferences(
                            ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN
                    )
            );
        } catch (GeneralSecurityException | IOException e) {
            return null;
        }

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 3 classi */
        return new NewsRepositoryWithLiveData(newsRemoteDataSource,
                newsLocalDataSource, favoriteNewsDataSource);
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
        BasePostUserRemoteDataSource favoritePostDataSource;
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(application);
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(application);

        if (debugMode) {
            JSONPostParserUtil jsonParserUtil = new JSONPostParserUtil(application);
            postRemoteDataSource =
                    new PostMockRemoteDataSource(jsonParserUtil, JSONPostParserUtil.JsonParserType.GSON);
        } else {
            postRemoteDataSource =
                    new PostRemoteDataSource(application.getString(R.string.news_api_key));
        }

        postLocalDataSource = new PostLocalDataSource(getPostDao(application),
                sharedPreferencesUtil, dataEncryptionUtil);

        try {
            favoritePostDataSource = new PostUserRemoteDataSource(dataEncryptionUtil.
                    readSecretDataWithEncryptedSharedPreferences(
                            ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN
                    )
            );
        } catch (GeneralSecurityException | IOException e) {
            return null;
        }

        /* quando viene richiesto un NewsRepository getNewsRepository(...), esso viene istanziato
           con le 3 classi */
        return new PostRepositoryWithLiveData(postRemoteDataSource,
                postLocalDataSource, favoritePostDataSource);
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
}
