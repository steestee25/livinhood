package it.unimib.livinhood.util;

import android.util.Log;

import java.util.HashMap;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report_user.ReportUser;

public class FirestoreParser {
    private static final String TAG = FirestoreParser.class.getSimpleName();

    public static Post parsePostFirestoreData(String jsonString) {
        String inputTmp = jsonString;

        Post post = new Post();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

        post.setLatitude(area.get("Latitude"));
        post.setLongitude(area.get("Longitude"));

        /* ottiene image */
        inputTmp = inputTmp.substring(inputTmp.indexOf("image=") + 6);

        String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
        post.setUrlToImage(image);


        /* ottiene postAuthor */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthor=") + 10);
        String postAuthor = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        post.setAuthor(postAuthor);


        /* ottiene address */
        inputTmp = inputTmp.substring(inputTmp.indexOf("address=") + 7);

        HashMap<String, String> address = new HashMap<String, String>();

        String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
        address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=") + 1));
        address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=") + 1));
        address.put("City", addressValues[2].substring(addressValues[2].indexOf("=") + 1));

        inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=") + 11);
        String fullAddress = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        address.put("FullAddress", fullAddress);
//                            post.setAddress(address);

        /* ottiene timestamp */
        inputTmp = inputTmp.substring(inputTmp.indexOf("}") + 3);
        String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(") + 9, inputTmp.indexOf(", n"));
        inputTmp = inputTmp.substring(inputTmp.indexOf(","));
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("nanoseconds=") + 12, inputTmp.indexOf(")"));

        Long seconds = Long.parseLong(publishedAtSeconds);
        Integer nanoseconds = Integer.parseInt(publishedAtNanoSeconds);

        // Crea un oggetto Timestamp utilizzando i valori estratti
        java.sql.Timestamp timestamp = new java.sql.Timestamp(seconds * 1000);
        timestamp.setNanos(nanoseconds);

        // Converti il timestamp in un oggetto Date
        java.util.Date dateTmp = new java.util.Date(timestamp.getTime());
        String date = getDateToShow(dateTmp.toString());
        post.setDate(date);

        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=") + 7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        post.setGeohash(geohash);

        /* ottiene description */
        inputTmp = inputTmp.substring(inputTmp.indexOf("description=") + 11);
        String description = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        post.setDescription(description);


        /* ottiene likeCount */
        inputTmp = inputTmp.substring(inputTmp.indexOf("likeCount=") + 9);
        String likeCount = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
//                            post.setLikeCount(likeCount);


        /* ottiene postId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postId=") + 6);
        String postId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
//                            post.setPostId(postId);


        /* ottiene title */
        inputTmp = inputTmp.substring(inputTmp.indexOf("title=") + 5);
        String title = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        post.setTitle(title);


        /* ottiene postAuthorUsername */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthorUsername=") + 18);
        String postAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        post.setAuthorUsername(postAuthorUsername);

        return post;
    }

    private static String getDateToShow(String dateTmp) {
        String tmp = dateTmp.substring(4, 7);

        String date = null;

        String month = "";

        switch (tmp) {
            case "Jan":
                month = "01";
                break;
            case "Feb":
                month = "02";
                break;
            case "Mar":
                month = "03";
                break;
            case "Apr":
                month = "04";
                break;
            case "May":
                month = "05";
                break;
            case "Jun":
                month = "06";
                break;
            case "Jul":
                month = "07";
                break;
            case "Aug":
                month = "08";
                break;
            case "Sep":
                month = "09";
                break;
            case "Oct":
                month = "10";
                break;
            case "Nov":
                month = "11";
                break;
            case "Dec":
                month = "12";
                break;
        }

        tmp = dateTmp.substring(8, 10);
        String day = tmp;

        int startIndexYear = dateTmp.length() - 4;
        tmp = dateTmp.substring(startIndexYear);
        String year = tmp;

        tmp = dateTmp.substring(dateTmp.indexOf(":") - 2, dateTmp.indexOf(":") + 3);
        String hour = tmp.substring(0, tmp.indexOf(":"));
        String minutes = tmp.substring(tmp.indexOf(":") + 1);

        date = day + "/" + month + "/" + year + " - " + hour + ":" + minutes;

        return date;
    }

    public static PostUser parsePostUserFirestoreData(String jsonString) {
        String inputTmp = jsonString;

        PostUser postUser = new PostUser();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

        postUser.setLatitude(area.get("Latitude"));
        postUser.setLongitude(area.get("Longitude"));


        /* ottiene image */
        inputTmp = inputTmp.substring(inputTmp.indexOf("image=") + 6);

        String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
        postUser.setUrlToImage(image);


        /* ottiene postAuthor */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthor=") + 10);
        String postAuthor = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        postUser.setAuthor(postAuthor);


        /* ottiene address */
        inputTmp = inputTmp.substring(inputTmp.indexOf("address=") + 7);

        HashMap<String, String> address = new HashMap<String, String>();

        String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
        address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=") + 1));
        address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=") + 1));
        address.put("City", addressValues[2].substring(addressValues[2].indexOf("=") + 1));

        inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=") + 11);
        String fullAddress = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        address.put("FullAddress", fullAddress);
//                            postUser.setAddress(address);

        /* ottiene timestamp */
        inputTmp = inputTmp.substring(inputTmp.indexOf("}") + 3);
        String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(") + 9, inputTmp.indexOf(", n"));
        inputTmp = inputTmp.substring(inputTmp.indexOf(","));
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("nanoseconds=") + 12, inputTmp.indexOf(")"));

        Long seconds = Long.parseLong(publishedAtSeconds);
        Integer nanoseconds = Integer.parseInt(publishedAtNanoSeconds);

        // Crea un oggetto Timestamp utilizzando i valori estratti
        java.sql.Timestamp timestamp = new java.sql.Timestamp(seconds * 1000);
        timestamp.setNanos(nanoseconds);

        // Converti il timestamp in un oggetto Date
        java.util.Date dateTmp = new java.util.Date(timestamp.getTime());
        String date = getDateToShow(dateTmp.toString());
        postUser.setDate(date);


        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=") + 7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        postUser.setGeohash(geohash);

        /* ottiene description */
        inputTmp = inputTmp.substring(inputTmp.indexOf("description=") + 11);
        String description = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        postUser.setDescription(description);


        /* ottiene likeCount */
        inputTmp = inputTmp.substring(inputTmp.indexOf("likeCount=") + 9);
        String likeCount = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
//                            postUser.setLikeCount(likeCount);


        /* ottiene postId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postId=") + 6);
        String postId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
//                            postUser.setPostId(postId);


        /* ottiene title */
        inputTmp = inputTmp.substring(inputTmp.indexOf("title=") + 5);
        String title = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        postUser.setTitle(title);


        /* ottiene postAuthorUsername */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthorUsername=") + 18);
        String postAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        postUser.setAuthorUsername(postAuthorUsername);

        return postUser;
    }

    public static PointOfInterest parsePointOfInterestFirestoreData(String jsonString) {
        String inputTmp = jsonString;
        PointOfInterest pointOfInterest = new PointOfInterest();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

        pointOfInterest.setLatitude(area.get("Latitude"));
        pointOfInterest.setLongitude(area.get("Longitude"));


        /* ottiene image */
        inputTmp = inputTmp.substring(inputTmp.indexOf("image=") + 6);

        String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
        pointOfInterest.setUrlToImage(image);


        /* ottiene address */
        inputTmp = inputTmp.substring(inputTmp.indexOf("address=") + 7);

        HashMap<String, String> address = new HashMap<String, String>();

        String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
        address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=") + 1));
        address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=") + 1));
        address.put("City", addressValues[2].substring(addressValues[2].indexOf("=") + 1));

        inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=") + 11);
        String fullAddress = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        address.put("FullAddress", fullAddress);


        /* ottiene poiAuthorUsername */
        inputTmp = inputTmp.substring(inputTmp.indexOf("poiAuthorUsername=") + 17);
        String poiAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        pointOfInterest.setAuthorUsername(poiAuthorUsername);


        /* ottiene poiAuthor */
        inputTmp = inputTmp.substring(inputTmp.indexOf("poiAuthor=") + 9);
        String poiAuthor = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        pointOfInterest.setAuthor(poiAuthor);


        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=") + 7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        pointOfInterest.setGeohash(geohash);


        /* ottiene title */
        inputTmp = inputTmp.substring(inputTmp.indexOf("name=") + 4);
        String name = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        pointOfInterest.setName(name);


        /* ottiene description */
        inputTmp = inputTmp.substring(inputTmp.indexOf("description=") + 11);
        String description = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("poiId") - 2);
        pointOfInterest.setDescription(description);


        /* ottiene poiId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("poiId=") + 5);
        String postId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
//                            postUser.setPostId(postId);


        /* ottiene timestamp */
        inputTmp = inputTmp.substring(inputTmp.indexOf("creationDate=") + 12);
        String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(") + 9, inputTmp.indexOf(", n"));
        inputTmp = inputTmp.substring(inputTmp.indexOf(","));
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("nanoseconds=") + 12, inputTmp.indexOf(")"));

        Long seconds = Long.parseLong(publishedAtSeconds);
        Integer nanoseconds = Integer.parseInt(publishedAtNanoSeconds);

        // Crea un oggetto Timestamp utilizzando i valori estratti
        java.sql.Timestamp timestamp = new java.sql.Timestamp(seconds * 1000);
        timestamp.setNanos(nanoseconds);

        // Converti il timestamp in un oggetto Date
        java.util.Date dateTmp = new java.util.Date(timestamp.getTime());
        String date = getDateToShow(dateTmp.toString());
        pointOfInterest.setDate(date);


        return pointOfInterest;
    }

    public static String parseReportToGetNotificationIdFirestoreData(String jsonString) {
        String inputTmp = jsonString;

        /* ottiene notificationId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("notificationId") + 14);

        String notificationId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));

        return notificationId;
    }

    public static Report parseReportFirestoreData(String jsonString)  {
        String inputTmp = jsonString;
        Report report = new Report();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

        report.setLatitude(area.get("Latitude"));
        report.setLongitude(area.get("Longitude"));


        /* ottiene image */
        inputTmp = inputTmp.substring(inputTmp.indexOf("image=") + 6);

        String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
        report.setUrlToImage(image);


        /* ottiene address */
        inputTmp = inputTmp.substring(inputTmp.indexOf("address=") + 7);

        HashMap<String, String> address = new HashMap<String, String>();

        String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
        address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=") + 1));
        address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=") + 1));
        address.put("City", addressValues[2].substring(addressValues[2].indexOf("=") + 1));

        inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=") + 11);
        String fullAddress = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        address.put("FullAddress", fullAddress);


        /* ottiene reportId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportId=") + 8);
        String reportId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));


        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=") + 7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        report.setGeohash(geohash);


        /* ottiene title */
        inputTmp = inputTmp.substring(inputTmp.indexOf("name=") + 4);
        String name = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        report.setTitle(name);


        /* ottiene description */
        inputTmp = inputTmp.substring(inputTmp.indexOf("description=") + 11);
        String description = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("creationDate") - 2);
        report.setDescription(description);


        /* ottiene timestamp */
        inputTmp = inputTmp.substring(inputTmp.indexOf("creationDate=") + 12);
        String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(") + 9, inputTmp.indexOf(", n"));
        inputTmp = inputTmp.substring(inputTmp.indexOf(","));
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("nanoseconds=") + 12, inputTmp.indexOf(")"));

        Long seconds = Long.parseLong(publishedAtSeconds);
        Integer nanoseconds = Integer.parseInt(publishedAtNanoSeconds);

        // Crea un oggetto Timestamp utilizzando i valori estratti
        java.sql.Timestamp timestamp = new java.sql.Timestamp(seconds * 1000);
        timestamp.setNanos(nanoseconds);

        // Converti il timestamp in un oggetto Date
        java.util.Date dateTmp = new java.util.Date(timestamp.getTime());
        String date = getDateToShow(dateTmp.toString());
        report.setDate(date);

        /* ottiene reportAuthor */
        inputTmp = jsonString;
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportAuthor=") + 12);
        String reportAuthor = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        report.setAuthor(reportAuthor);


        /* ottiene reportAuthorUsername */
        inputTmp = jsonString;
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportAuthorUsername=") + 20);
        String poiAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        report.setAuthorUsername(poiAuthorUsername);

        return report;
    }

    public static ReportUser parseReportUserFirestoreData(String jsonString)  {
        String inputTmp = jsonString;
        ReportUser reportUser = new ReportUser();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

        reportUser.setLatitude(area.get("Latitude"));
        reportUser.setLongitude(area.get("Longitude"));


        /* ottiene image */
        inputTmp = inputTmp.substring(inputTmp.indexOf("image=") + 6);

        String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
        reportUser.setUrlToImage(image);


        /* ottiene address */
        inputTmp = inputTmp.substring(inputTmp.indexOf("address=") + 7);

        HashMap<String, String> address = new HashMap<String, String>();

        String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
        address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=") + 1));
        address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=") + 1));
        address.put("City", addressValues[2].substring(addressValues[2].indexOf("=") + 1));

        inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=") + 11);
        String fullAddress = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        address.put("FullAddress", fullAddress);


        /* ottiene reportId */
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportId=") + 8);
        String reportId = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));


        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=") + 7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        reportUser.setGeohash(geohash);


        /* ottiene title */
        inputTmp = inputTmp.substring(inputTmp.indexOf("name=") + 4);
        String name = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        reportUser.setTitle(name);


        /* ottiene description */
        inputTmp = inputTmp.substring(inputTmp.indexOf("description=") + 11);
        String description = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("creationDate") - 2);
        reportUser.setDescription(description);


        /* ottiene timestamp */
        inputTmp = inputTmp.substring(inputTmp.indexOf("creationDate=") + 12);
        String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(") + 9, inputTmp.indexOf(", n"));
        inputTmp = inputTmp.substring(inputTmp.indexOf(","));
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("nanoseconds=") + 12, inputTmp.indexOf(")"));

        Long seconds = Long.parseLong(publishedAtSeconds);
        Integer nanoseconds = Integer.parseInt(publishedAtNanoSeconds);

        // Crea un oggetto Timestamp utilizzando i valori estratti
        java.sql.Timestamp timestamp = new java.sql.Timestamp(seconds * 1000);
        timestamp.setNanos(nanoseconds);

        // Converti il timestamp in un oggetto Date
        java.util.Date dateTmp = new java.util.Date(timestamp.getTime());
        String date = getDateToShow(dateTmp.toString());
        reportUser.setDate(date);

        /* ottiene reportAuthor */
        inputTmp = jsonString;
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportAuthor=") + 12);
        String reportAuthor = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        reportUser.setAuthor(reportAuthor);


        /* ottiene reportAuthorUsername */
        inputTmp = jsonString;
        inputTmp = inputTmp.substring(inputTmp.indexOf("reportAuthorUsername=") + 20);
        String poiAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(","));
        reportUser.setAuthorUsername(poiAuthorUsername);

        return reportUser;
    }
}