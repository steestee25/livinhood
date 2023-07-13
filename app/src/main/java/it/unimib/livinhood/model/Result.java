package it.unimib.livinhood.model;

/**
 * Class that represents the result of an action that requires
 * the use of a Web Service or a local database.
 */
// classe astratta che rappresenta il risultato.
// Non voglio che venga istanziata (uso costruttore privato).
// Voglio che vengano inizializzate le classi Success o Error
public abstract class Result {
    private Result() {}

    // controllo se è istanza di Success o Error
    public boolean isSuccess() {
        if (this instanceof NewsResponseSuccess || this instanceof PostResponseSuccess || this instanceof UserResponseSuccess) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class NewsResponseSuccess extends Result {
        private final NewsResponse newsResponse;
        public NewsResponseSuccess(NewsResponse newsResponse) {
            this.newsResponse = newsResponse;
        }
        public NewsResponse getData() {
            return newsResponse;
        }
    }

    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class PostResponseSuccess extends Result {
        private final PostResponse postResponse;
        public PostResponseSuccess(PostResponse postResponse) {
            this.postResponse = postResponse;
        }
        public PostResponse getData() {
            return postResponse;
        }
    }


    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class UserResponseSuccess extends Result {
        private final User user;
        public UserResponseSuccess(User user) {
            this.user = user;
        }
        public User getData() {
            return user;
        }
    }

    /**
     * Class that represents an error occurred during the interaction
     * with a Web Service or a local database.
     */
    public static final class Error extends Result {
        private final String message;
        public Error(String message) {
            this.message = message;
        }
        public String getMessage() {
            return message;
        }
    }
}
