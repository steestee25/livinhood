package it.unimib.livinhood.util;

import android.app.Application;
import android.util.JsonReader;
import android.util.JsonToken;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;

/**
 * Utility class to show different ways to parse a JSON file.
 */
public class JSONPostParserUtil {

    private static final String TAG = JSONPostParserUtil.class.getSimpleName();

    // enum con le varie tipologie di parsings
    public enum JsonParserType {
        JSON_READER,
        JSON_OBJECT_ARRAY,
        GSON,
        JSON_ERROR
    }

    ;

    private final Application application;

    private final String documentsParameter = "documents";
    private final String authorParameter = "postAuthor";
    private final String titleParameter = "title";
    private final String descriptionParameter = "description";
    private final String urlToImageParameter = "urlToImage";
    private final String publishedAtParameter = "publishedAt";


    // istanzio con Application perchè legge direttamente dal file JSON della cartella Assets
    public JSONPostParserUtil(Application application) {
        this.application = application;
    }

    /**
     * Returns a list of Post from a JSON file parsed using JsonReader class.
     * Doc can be read here: https://developer.android.com/reference/android/util/JsonReader
     *
     * @param fileName The JSON file to be parsed.
     * @return The PostApiResponse object associated with the JSON file content.
     * @throws IOException
     */
    public PostApiResponse parseJSONFileWithJsonReader(String fileName) throws IOException {
        InputStream inputStream = application.getAssets().open(fileName);
        JsonReader jsonReader = new JsonReader(new InputStreamReader(inputStream));
        PostApiResponse postApiResponse = new PostApiResponse();
        List<Post> postList = null;

        jsonReader.beginObject(); // Beginning of JSON root

        while (jsonReader.hasNext()) {
            String rootJSONParam = jsonReader.nextName();
            if (rootJSONParam.equals(documentsParameter)) {
                jsonReader.beginArray(); // Beginning of articles array
                postList = new ArrayList<>();
                while (jsonReader.hasNext()) {
                    jsonReader.beginObject(); // Beginning of article object
                    Post post = new Post();
                    while (jsonReader.hasNext()) {
                        String articleJSONParam = jsonReader.nextName();
                        if (jsonReader.peek() != JsonToken.NULL &&
                                articleJSONParam.equals(authorParameter)) {
                            String author = jsonReader.nextString();
                            post.setAuthor(author);
                        } else if (jsonReader.peek() != JsonToken.NULL &&
                                articleJSONParam.equals(titleParameter)) {
                            String title = jsonReader.nextString();
                            post.setTitle(title);
                        } else if (jsonReader.peek() != JsonToken.NULL &&
                                articleJSONParam.equals(descriptionParameter)) {
                            String description = jsonReader.nextString();
                            post.setDescription(description);
                        } else if (jsonReader.peek() != JsonToken.NULL &&
                                articleJSONParam.equals(urlToImageParameter)) {
                            String urlToImage = jsonReader.nextString();
                            post.setUrlToImage(urlToImage);
                        } else if (jsonReader.peek() != JsonToken.NULL &&
                                articleJSONParam.equals(publishedAtParameter)) {
                            String date = jsonReader.nextString();
                            post.setDate(date);
                        }  /*else if (articleJSONParam.equals(sourceParameter)) {
                            jsonReader.beginObject(); // Beginning of source object
                            while (jsonReader.hasNext()) {
                                String sourceJSONParam = jsonReader.nextName();
                                if (sourceJSONParam.equals(nameParameter)) {
                                    String source = jsonReader.nextString();
                                } else {
                                    jsonReader.skipValue();
                                }
                            }
                            jsonReader.endObject(); // End of source object
                        }*/ else {
                            jsonReader.skipValue();
                        }
                    }
                    jsonReader.endObject(); // End of article object
                    postList.add(post);
                }
                jsonReader.endArray(); // End of articles array
            }
        }
        jsonReader.endObject(); // End of JSON object

        postApiResponse.setPostList(postList);

        return postApiResponse;
    }

    /**
     * Returns a list of Post from a JSON file parsed using JSONObject and JSONReader classes.
     * Doc of JSONObject: https://developer.android.com/reference/org/json/JSONObject
     * Doc of JSONArray: https://developer.android.com/reference/org/json/JSONArray
     *
     * @param fileName The JSON file to be parsed.
     * @return The PostApiResponse object associated with the JSON file content.
     * @throws IOException
     * @throws JSONException
     */
    public PostApiResponse parseJSONFileWithJSONObjectArray(String fileName)
            throws IOException, JSONException {

        InputStream inputStream = application.getAssets().open(fileName);
        String content = IOUtils.toString(inputStream, StandardCharsets.UTF_8);

        JSONObject rootJSONObject = new JSONObject(content);

        PostApiResponse postApiResponse = new PostApiResponse();
        //postApiResponse.setStatus(rootJSONObject.getString(statusParameter));
        //postApiResponse.setTotalResults(rootJSONObject.getInt(totalResultsParameter));

        JSONArray articlesJSONArray = rootJSONObject.getJSONArray(documentsParameter);

        List<Post> postList = null;
        int articlesCount = articlesJSONArray.length();

        if (articlesCount > 0) {
            postList = new ArrayList<>();
            Post post;
            for (int i = 0; i < articlesCount; i++) {
                JSONObject articleJSONObject = articlesJSONArray.getJSONObject(i);
                post = new Post();
                post.setAuthor(articleJSONObject.getString(authorParameter));
                post.setTitle(articleJSONObject.getString(titleParameter));
                post.setDescription(articleJSONObject.getString(descriptionParameter));
                post.setUrlToImage(articleJSONObject.getString(urlToImageParameter));
                post.setDate(articleJSONObject.getString(publishedAtParameter));
                postList.add(post);
            }
        }
        postApiResponse.setPostList(postList);

        return postApiResponse;
    }

    /**
     * Returns a list of Post from a JSON file parsed using Gson.
     * Doc can be read here: https://github.com/google/gson
     *
     * @param fileName The JSON file to be parsed.
     * @return The PostApiResponse object associated with the JSON file content.
     * @throws IOException
     */
    public PostApiResponse parseJSONFileWithGSon(String fileName) throws IOException {
        InputStream inputStream = application.getAssets().open(fileName);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

        Gson gson = new Gson();
        JsonObject jsonObject = gson.fromJson(bufferedReader, JsonObject.class);
        JsonObject[] documents = gson.fromJson(jsonObject.get("documents"), JsonObject[].class);

        ArrayList<Post> postList = new ArrayList<>();

        Post post = null;

        for (JsonObject document : documents) {
            JsonObject fields = document.getAsJsonObject("fields");
            // Ottenere i valori dei campi specifici
            String image = fields.getAsJsonObject("image").getAsJsonPrimitive("stringValue").getAsString();
            JsonObject address = fields.getAsJsonObject("address").getAsJsonObject("mapValue").getAsJsonObject("fields");
            String fullAddress = address.getAsJsonObject("fullAddress").getAsJsonPrimitive("stringValue").getAsString();
            String city = address.getAsJsonObject("city").getAsJsonPrimitive("stringValue").getAsString();
            String number = address.getAsJsonObject("number").getAsJsonPrimitive("stringValue").getAsString();
            String addressValue = address.getAsJsonObject("address").getAsJsonPrimitive("stringValue").getAsString();
            String description = fields.getAsJsonObject("description").getAsJsonPrimitive("stringValue").getAsString();
            JsonObject area = fields.getAsJsonObject("area").getAsJsonObject("geoPointValue");
            double latitude = area.getAsJsonPrimitive("latitude").getAsDouble();
            double longitude = area.getAsJsonPrimitive("longitude").getAsDouble();
            String publishedAt = fields.getAsJsonObject("publishedAt").getAsJsonPrimitive("timestampValue").getAsString();
            String postId = fields.getAsJsonObject("postId").getAsJsonPrimitive("stringValue").getAsString();
            String postAuthor = fields.getAsJsonObject("postAuthor").getAsJsonPrimitive("stringValue").getAsString();
            String postCity = fields.getAsJsonObject("city").getAsJsonPrimitive("stringValue").getAsString();
            String title = fields.getAsJsonObject("title").getAsJsonPrimitive("stringValue").getAsString();
            int likeCount = fields.getAsJsonObject("likeCount").getAsJsonPrimitive("integerValue").getAsInt();

            // Stampa dei valori ottenuti
            System.out.println("Image: " + image);
            System.out.println("Full Address: " + fullAddress);
            System.out.println("City: " + city);
            System.out.println("Number: " + number);
            System.out.println("Address: " + addressValue);
            System.out.println("Description: " + description);
            System.out.println("Latitude: " + latitude);
            System.out.println("Longitude: " + longitude);
            System.out.println("Published At: " + publishedAt);
            System.out.println("Post ID: " + postId);
            System.out.println("Post Author: " + postAuthor);
            System.out.println("Post City: " + postCity);
            System.out.println("Title: " + title);
            System.out.println("Like Count: " + likeCount);

            post = new Post(postAuthor, title, description, image, publishedAt, null, false, true);
            postList.add(post);
        }
        //new Gson().fromJson(bufferedReader, PostApiResponse.class);
        return new PostApiResponse(null, 0, postList);
    }

}
