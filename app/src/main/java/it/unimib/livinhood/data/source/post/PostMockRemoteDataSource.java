package it.unimib.livinhood.data.source.post;

import static it.unimib.livinhood.util.Constants.API_KEY_ERROR;
import static it.unimib.livinhood.util.Constants.NEWS_API_TEST_JSON_FILE;
import static it.unimib.livinhood.util.Constants.UNEXPECTED_ERROR;

import org.json.JSONException;

import java.io.IOException;

import it.unimib.livinhood.model.PostApiResponse;
import it.unimib.livinhood.util.JSONPostParserUtil;

/**
 * Class to get the news from a local JSON file to simulate the Web Service response.
 */
public class PostMockRemoteDataSource extends BasePostRemoteDataSource {

    private final JSONPostParserUtil jsonParserUtil;
    private final JSONPostParserUtil.JsonParserType jsonParserType;

    public PostMockRemoteDataSource(JSONPostParserUtil jsonPostParserUtil,
                                    JSONPostParserUtil.JsonParserType jsonParserType) {

        this.jsonParserUtil = jsonPostParserUtil;
        this.jsonParserType = jsonParserType;
    }

    // fa parsing del file JSON
    // il metodo da usare è definito in JSONParserUtil
    @Override
    public void getPost(String country, int page) {
        PostApiResponse postApiResponse = null;

        switch (jsonParserType) {
            case JSON_READER:
                try {
                    postApiResponse =
                            jsonParserUtil.parseJSONFileWithJsonReader(NEWS_API_TEST_JSON_FILE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case JSON_OBJECT_ARRAY:
                try {
                    postApiResponse = jsonParserUtil.parseJSONFileWithJSONObjectArray(NEWS_API_TEST_JSON_FILE);
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
                break;
            case GSON:
                try {
                    postApiResponse = jsonParserUtil.parseJSONFileWithGSon(NEWS_API_TEST_JSON_FILE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case JSON_ERROR:
                postCallback.onFailureFromRemote(new Exception(UNEXPECTED_ERROR));
                break;
        }

        if (postApiResponse != null) {
            postCallback.onSuccessFromRemote(postApiResponse, System.currentTimeMillis());
        } else {
            postCallback.onFailureFromRemote(new Exception(API_KEY_ERROR));
        }
    }

    @Override
    public void getPostAccount(String user) {

    }
}
