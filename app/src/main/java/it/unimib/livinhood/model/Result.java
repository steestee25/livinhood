package it.unimib.livinhood.model;

import it.unimib.livinhood.model.point_of_interest.PointOfInterestResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.post_user.PostUserResponse;
import it.unimib.livinhood.model.report.ReportResponse;
import it.unimib.livinhood.model.report_user.ReportUserResponse;
import it.unimib.livinhood.model.user.User;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherResponse;

/**
 * Class that represents the result of an action that requires
 * the use of a Web Service or a local database.
 */
// classe astratta che rappresenta il risultato.
// Non voglio che venga istanziata (uso costruttore privato).
// Voglio che vengano inizializzate le classi Success o Error
public abstract class Result {
    private Result() {
    }

    // controllo se è istanza di Success o Error
    public boolean isSuccess() {
        if (this instanceof PointOfInterestResponseSuccess || this instanceof PostResponseSuccess ||
                this instanceof PostUserResponseSuccess || this instanceof ReportResponseSuccess ||
                this instanceof ReportUserResponseSuccess ||
                this instanceof UserResponseSuccess || this instanceof WeatherResponseSuccess) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class PointOfInterestResponseSuccess extends Result {
        private final PointOfInterestResponse pointOfInterestResponse;

        public PointOfInterestResponseSuccess(PointOfInterestResponse pointOfInterestResponse) {
            this.pointOfInterestResponse = pointOfInterestResponse;
        }

        public PointOfInterestResponse getData() {
            return pointOfInterestResponse;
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
    public static final class PostUserResponseSuccess extends Result {
        private final PostUserResponse postUserResponse;

        public PostUserResponseSuccess(PostUserResponse postUserResponse) {
            this.postUserResponse = postUserResponse;
        }

        public PostUserResponse getData() {
            return postUserResponse;
        }
    }

    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class ReportResponseSuccess extends Result {
        private final ReportResponse reportResponse;

        public ReportResponseSuccess(ReportResponse reportResponse) {
            this.reportResponse = reportResponse;
        }

        public ReportResponse getData() {
            return reportResponse;
        }
    }

    /**
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class ReportUserResponseSuccess extends Result {
        private final ReportUserResponse reportUserResponse;

        public ReportUserResponseSuccess(ReportUserResponse reportUserResponse) {
            this.reportUserResponse = reportUserResponse;
        }

        public ReportUserResponse getData() {
            return reportUserResponse;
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
     * Class that represents a successful action during the interaction
     * with a Web Service or a local database.
     */
    public static final class WeatherResponseSuccess extends Result {
        private final WeatherResponse weatherResponse;

        public WeatherResponseSuccess(WeatherResponse weatherResponse) {
            this.weatherResponse = weatherResponse;
        }

        public WeatherResponse getData() {
            return weatherResponse;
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
