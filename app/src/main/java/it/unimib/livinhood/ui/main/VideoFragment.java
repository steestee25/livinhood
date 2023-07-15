package it.unimib.livinhood.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostUserRecyclerViewAdapter;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;

public class VideoFragment extends Fragment {

    private GridView gridView;
//    private ArrayList<Integer> imageList;

    private RecyclerView recyclerView;
    private PostUserRecyclerViewAdapter adapter;
    private List<PostUser> postList;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        postList = new ArrayList<>();

        // Aggiungi le immagini alla lista
        postList.add(new PostUser("Author 1", "Title 1", "Date 1"));
        postList.add(new PostUser("Author 2", "Title 2", "Date 2"));
        postList.add(new PostUser("Author 3", "Title 3", "Date 3"));
        postList.add(new PostUser("Author 4", "Title 4", "Date 4"));
        postList.add(new PostUser("Author 5", "Title 5", "Date 5"));
        postList.add(new PostUser("Author 6", "Title 6", "Date 6"));
        postList.add(new PostUser("Author 7", "Title 7", "Date 7"));
        postList.add(new PostUser("Author 8", "Title 8", "Date 8"));
        postList.add(new PostUser("Author 9", "Title 9", "Date 9"));

        adapter = new PostUserRecyclerViewAdapter(postList, requireActivity().getApplication(), new PostUserRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPostItemClick(PostUser post) {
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

//        adapter = new ImageAdapter(imageList);
//        recyclerView.setAdapter(adapter);
        return view;
    }



}
