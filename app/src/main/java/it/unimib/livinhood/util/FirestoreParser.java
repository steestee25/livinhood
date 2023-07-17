package it.unimib.livinhood.util;

import android.util.Log;

import java.util.HashMap;

import it.unimib.livinhood.data.repository.post_user.PostUserRepository;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;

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
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(")"));

//                            post.setPublishedAtSeconds(publishedAtSeconds);
//                            post.setPublishedAtNanoSeconds(publishedAtNanoSeconds);

        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=")+7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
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

    public static PostUser parsePostUserFirestoreData(String jsonString) {
        String inputTmp = jsonString;

        PostUser postUser = new PostUser();

        /* ottiene area */
        HashMap<String, String> area = new HashMap<String, String>();

        String[] areaValues = inputTmp.substring(inputTmp.indexOf("area") + 16, inputTmp.indexOf("}")).split(", ");

        area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=") + 1));
        area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=") + 1));

//                            postUser.setArea(area);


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
        String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf(")"));

//                            postUser.setPublishedAtSeconds(publishedAtSeconds);
//                            postUser.setPublishedAtNanoSeconds(publishedAtNanoSeconds);

        /* ottiene geohash */
        inputTmp = inputTmp.substring(inputTmp.indexOf("geohash=")+7);
        String geohash = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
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
        String title = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        postUser.setTitle(title);


        /* ottiene postAuthorUsername */
        inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthorUsername=") + 18);
        String postAuthorUsername = inputTmp.substring(inputTmp.indexOf("=") + 1, inputTmp.indexOf("}"));
        postUser.setAuthorUsername(postAuthorUsername);

        return postUser;
    }
}
