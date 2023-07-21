package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_PAGE_SIZE_VALUE;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostRecyclerViewAdapter;
import it.unimib.livinhood.adapter.PostUserRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserResponse;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;

public class VideoFragment extends Fragment {

    private static final String TAG = VideoFragment.class.getSimpleName();

    private GridView gridView;
//    private ArrayList<Integer> imageList;

    private RecyclerView recyclerView;
    private PostRecyclerViewAdapter adapter;
    private List<Post> postList;
    private PostViewModel postViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        postList = new ArrayList<>();
        postViewModel = new ViewModelProvider(requireActivity()).get(PostViewModel.class);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        // Aggiungi le immagini alla lista
//        postList.add(new Post("Author 1", "Title 1", "Date 1"));
//        postList.add(new Post("Author 2", "Title 2", "Date 2"));
//        postList.add(new Post("Author 3", "Title 3", "Date 3"));
//        postList.add(new Post("Author 4", "Title 4", "Date 4"));
//        postList.add(new Post("Author 5", "Title 5", "Date 5"));
//        postList.add(new Post("Author 6", "Title 6", "Date 6"));
//        postList.add(new Post("Author 7", "Title 7", "Date 7"));
//        postList.add(new Post("Author 8", "Title 8", "Date 8"));
//        postList.add(new Post("Author 9", "Title 9", "Date 9"));

        adapter = new PostRecyclerViewAdapter(postList, requireActivity().getApplication(), new PostRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPostItemClick(Post post) {
                Snackbar snackbar = Snackbar
                        .make(getView(), post.getTitle(), Snackbar.LENGTH_LONG);
                snackbar.show();
            }

            @Override
            public void onFavoriteButtonPressed(int position) {
                // Azioni da eseguire quando viene premuto il pulsante Preferiti
            }
        });

        recyclerView.setAdapter(adapter);

        if (postViewModel != null)
            Log.d(TAG, "VIDEO: " + postViewModel.toString());
        else
            Log.d(TAG, "ERRORE");

        //"45.5136567", "9.211345"
        //"45.4640967" "9.191925"
        postViewModel.getDiscoverPostLiveData("45.5136567", "9.211345").observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Post> fetchedPost = postResponse.getPostList();

                        postList.clear();
                        postList.addAll(fetchedPost);
                        adapter.notifyDataSetChanged();
                    } else {
                        ErrorMessagesUtil errorMessagesUtil =
                                new ErrorMessagesUtil(requireActivity().getApplication());
                        Snackbar.make(view, errorMessagesUtil.
                                        getErrorMessage(((Result.Error) result).getMessage()),
                                Snackbar.LENGTH_SHORT).show();
                        //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                    }
                });


//        adapter = new ImageAdapter(imageList);
//        recyclerView.setAdapter(adapter);
    }


}
