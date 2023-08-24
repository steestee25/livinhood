package it.unimib.livinhood.util;

/**
 * Utility class to save constants used by the app.
 */
public class Constants {

    // Constants for SharedPreferences
    public static final String SHARED_PREFERENCES_FILE_NAME = "it.unimib.livinhood.preferences";
    public static final String SHARED_PREFERENCES_CITY_OF_INTEREST = "city_of_interest";
    public static final String SHARED_PREFERENCES_TOPICS_OF_INTEREST = "topics_of_interest";
    public static final String SHARED_PREFERENCES_TOPIC_OF_INTEREST = "topic_of_interest";
    public static final String SHARED_PREFERENCES_HOOD_LATITUDE = "hood_latitude";
    public static final String SHARED_PREFERENCES_HOOD_LONGITUDE = "hood_longitude";
    public static final String SHARED_PREFERENCES_FIRST_LOADING = "first_loading";
    public static final String SHARED_PREFERENCES_POST_OR_REPORT_HOME = "post_or_report";

    // Constants for EncryptedSharedPreferences
    public static final String ENCRYPTED_SHARED_PREFERENCES_FILE_NAME = "it.unimib.livinhood.encrypted_preferences";
    public static final String USERNAME = "username";
    public static final String EMAIL_ADDRESS = "email_address";
    public static final String PASSWORD = "password";
    public static final String ID_TOKEN = "google_token";

    // Constants for encrypted files
    public static final String ENCRYPTED_DATA_FILE_NAME = "it.unimib.livinhood.encrypted_file.txt";

    // Constants for files contained in assets folder
    public static final String NEWS_API_TEST_JSON_FILE = "newsapi-test.json";
    public static final String POST_API_TEST_JSON_FILE = "postapi-test.json";
    public static final String HOODS_JSON_FILE = "hoods.json";

    // Constants for NewsApi (https://newsapi.org)
    public static final String WEATHER_API_BASE_URL = "https://api.open-meteo.com/v1/";

    // Constants for open-meteo.com
    public static final String TOP_HEADLINES_WEATHER_ENDPOINT = "forecast";
    public static final String TOP_HEADLINES_LATITUDE_PARAMETER = "latitude";
    public static final String TOP_HEADLINES_LONGITUDE_PARAMETER = "longitude";
    public static final String TOP_HEADLINES_DAILY_PARAMETER = "daily";
    public static final String TOP_HEADLINES_TIMEZONE_PARAMETER = "timezone";
    public static final String TOP_HEADLINES_START_DATE_PARAMETER = "start_date";
    public static final String TOP_HEADLINES_END_DATE_PARAMETER = "end_date";
    public static final String TOP_HEADLINES_CURRENT_WEATHER_PARAMETER = "current_weather";

    // Constants for sending notifications
    public static final String NOTIFICATION_API_BASE_URL = "https://fcm.googleapis.com/fcm/";
    public static final String NOTIFICATION_CONTENT = "application/json";
    public static final String NOTIFICATION_SERVER_API_KEY = "key=AAAALRWeOPc:APA91bFqaCe930T2RwKmWnryiUtYkoFICPlLbGqIqL6ITBhfVwRZ86QV-dN8puJdyd2nQX6Oieh_goimKuFP7qQgJho5fwGeB47lezlgtPX_cW14oHjkyJ2dWYtV4WKHNKBWTjBn_Mxf";

    // Constants for Firestore
    public static final String TOP_HEADLINES_ENDPOINT = "top-headlines";
    public static final int TOP_HEADLINES_PAGE_SIZE_VALUE = 10;

    // Constants for refresh rate of posts
    public static final String LAST_UPDATE = "last_update";
    public static final int FRESH_TIMEOUT = 60*60*1000; // 1 hour in milliseconds

    // Constants for Room database
    public static final String POST_DATABASE_NAME = "post_db";
    public static final int DATABASE_VERSION = 1;

    // Constants for managing errors
    public static final String RETROFIT_ERROR = "retrofit_error";
    public static final String API_KEY_ERROR = "api_key_error";
    public static final String UNEXPECTED_ERROR = "unexpected_error";
    public static final String INVALID_USER_ERROR = "invalidUserError";
    public static final String INVALID_CREDENTIALS_ERROR = "invalidCredentials";
    public static final String USER_COLLISION_ERROR = "userCollisionError";
    public static final String WEAK_PASSWORD_ERROR = "passwordIsWeak";

    public static final int MINIMUM_PASSWORD_LENGTH = 6;

    // Constants for Firebase Realtime Database
    public static final String FIREBASE_REALTIME_DATABASE = "https://livinhood-e6dab-default-rtdb.europe-west1.firebasedatabase.app/";
    public static final String SERVER_CLIENT_ID = "193636219127-s3sae0q4b22tcbpml9n9rs2q5fveo46l.apps.googleusercontent.com";
    public static final String FIREBASE_USERS_COLLECTION = "users";
}

