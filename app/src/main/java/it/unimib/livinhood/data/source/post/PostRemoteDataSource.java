package it.unimib.livinhood.data.source.post;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.unimib.livinhood.data.service.PostApiService;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.util.ServiceLocator;

/**
 * Class to get news from a remote source using Retrofit.
 */
public class PostRemoteDataSource extends BasePostRemoteDataSource {
    private static final String TAG = PostRemoteDataSource.class.getSimpleName();

    private final FirebaseFirestore firestoreGetData = FirebaseFirestore.getInstance();

    private final PostApiService postApiService;
    private final String apiKey;

    public PostRemoteDataSource(String apiKey) {
        this.apiKey = apiKey;

        // istanzio logica che mi serve per fare la chiamata con retrofit
        this.postApiService = ServiceLocator.getInstance().getPostApiService();
    }

    @Override
    public void getPost(String country, int page) {
        firestoreGetData.collection("posts").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();

                        List<Post> postList = new ArrayList<>();
//                        List<PostTmp> postListTmp = new ArrayList<>();

                        for (DocumentSnapshot document : documents) {
                            String jsonString = document.getData().toString();

                            String inputTmp = jsonString;

                            Post post = new Post();

                            /* ottiene area */
                            HashMap<String, String> area = new HashMap<String, String>();

                            String[] areaValues = inputTmp.substring(inputTmp.indexOf("area")+16, inputTmp.indexOf("}")).split(", ");

                            area.put("Latitude", areaValues[0].substring(areaValues[0].indexOf("=")+1));
                            area.put("Longitude", areaValues[1].substring(areaValues[1].indexOf("=")+1));

//                            post.setArea(area);


                            /* ottiene image */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("image=")+6);

                            String image = inputTmp.substring(inputTmp.indexOf("h"), inputTmp.indexOf(","));
                            post.setUrlToImage(image);


                            /* ottiene postAuthor */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("postAuthor=")+10);
                            String postAuthor = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
                            post.setAuthor(postAuthor);


                            /* ottiene address */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("address=")+7);

                            HashMap<String, String> address = new HashMap<String, String>();

                            String[] addressValues = inputTmp.substring(inputTmp.indexOf("{"), inputTmp.indexOf("fullAddress")).split(", ");
                            address.put("Number", addressValues[0].substring(addressValues[0].indexOf("=")+1));
                            address.put("Address", addressValues[1].substring(addressValues[1].indexOf("=")+1));
                            address.put("City", addressValues[2].substring(addressValues[2].indexOf("=")+1));

                            inputTmp = inputTmp.substring(inputTmp.indexOf("fullAddress=")+11);
                            String fullAddress = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf("}"));
                            address.put("FullAddress", fullAddress);
//                            post.setAddress(address);

                            /* ottiene timestamp */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("}")+3);
                            String publishedAtSeconds = inputTmp.substring(inputTmp.indexOf("(")+9, inputTmp.indexOf(", n"));
                            inputTmp = inputTmp.substring(inputTmp.indexOf(","));
                            String publishedAtNanoSeconds = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(")"));

//                            post.setPublishedAtSeconds(publishedAtSeconds);
//                            post.setPublishedAtNanoSeconds(publishedAtNanoSeconds);

                            /* ottiene description */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("description=")+11);
                            String description = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
                            post.setDescription(description);


                            /* ottiene likeCount */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("likeCount=")+9);
                            String likeCount = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
//                            post.setLikeCount(likeCount);


                            /* ottiene postId */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("postId=")+6);
                            String postId = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf(","));
//                            post.setPostId(postId);


                            /* ottiene title */
                            inputTmp = inputTmp.substring(inputTmp.indexOf("title=")+5);
                            String title = inputTmp.substring(inputTmp.indexOf("=")+1, inputTmp.indexOf("}"));
                            post.setTitle(title);

                            postList.add(post);
                        }
                        postCallback.onSuccessFromRemote(postList);

                        // Chiamare il metodo onSuccessFromRemote del postCallback
                        //postCallback.onSuccessFromRemote(postList);
                    } else {
                        // Errore nella lettura dei documenti da Firestore
                    }
                });

        /*FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("posts")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Log.d(TAG, "Posts");
                                Log.d(TAG, document.getId() + " => " + document.getData());
                            }
                        } else {
                            Log.w(TAG, "Error getting documents.", task.getException());
                        }
                    }
                });*/

        /*Call<PostApiResponse> postResponseCall = postApiService.getPost(country,
                TOP_HEADLINES_PAGE_SIZE_VALUE, page, apiKey);
*/

        /*Call<PostApiResponse> postResponseCall = postApiService.getPost();

        Log.d(TAG, "AAAAAAAAAA" + postResponseCall.toString());

        // Retrofit, usando enqueue, fa chiamata a nuovo thread in background
        postResponseCall.enqueue(new Callback<PostApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<PostApiResponse> call,
                                   @NonNull Response<PostApiResponse> response) {

                Log.d(TAG, call.request().toString());
                Log.d(TAG, String.valueOf(response.body()));

                if (response.body() != null && response.isSuccessful() *//*&&
                        !response.body().getStatus().equals("error")*//*) {
                    // ho accesso a callback perchè NewsRemoteDataSource estende BaseNewsRemoteDataSource
                    // e, essendo, newsCallback dichiarata protected,posso accedervi
                    Log.d(TAG, String.valueOf(response.body()));
                    postCallback.onSuccessFromRemote(response.body(), System.currentTimeMillis());

                } else {
                    Log.d(TAG, "!!!ERRORE!!!");
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    postCallback.onFailureFromRemote(new Exception(API_KEY_ERROR));
                }
            }

            // se fallisce proprio la chiamata
            @Override
            public void onFailure(@NonNull Call<PostApiResponse> call, @NonNull Throwable t) {
                postCallback.onFailureFromRemote(new Exception(RETROFIT_ERROR));
            }
        });*/
    }
}
