package it.unimib.livinhood.ui.discover;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.DiscoverPostRecyclerViewAdapter;
import it.unimib.livinhood.databinding.FragmentSearchHoodBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.main.PostViewModel;
import it.unimib.livinhood.util.ErrorMessagesUtil;


public class SearchHoodFragment extends Fragment {

    private static final String TAG = SearchHoodFragment.class.getSimpleName();

    private FragmentSearchHoodBinding fragmentSearchHoodBinding;
    private RecyclerView recyclerView;
    private DiscoverPostRecyclerViewAdapter adapter;
    private List<Post> postList;
    private PostViewModel postViewModel;

    public SearchHoodFragment() {
        // Required empty public constructor
    }

    public static SearchHoodFragment newInstance() {
        return new SearchHoodFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        postList = new ArrayList<>();
        postViewModel = new ViewModelProvider(requireActivity()).get(PostViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_search_hood, container, false);
        fragmentSearchHoodBinding = FragmentSearchHoodBinding.inflate(inflater, container, false);
        return fragmentSearchHoodBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PointOfInterest pointOfInterest = SearchHoodFragmentArgs.fromBundle(getArguments()).getPointOfInterest();

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(pointOfInterest.getName());

        recyclerView = view.findViewById(R.id.recyclerView_sh_post);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == android.R.id.home) {
                    Navigation.findNavController(requireView()).navigateUp();
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        NavBackStackEntry navBackStackEntry = Navigation.
                findNavController(view).getPreviousBackStackEntry();

        // Logic to highlight the correct tab in BottomNavigationView when the user
        // goes to SearchHoodFragment from a tab which is not DiscoverFragment
        if (navBackStackEntry != null &&
                navBackStackEntry.getDestination().getId() == R.id.fragment_discover) {
            ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_navigation)).
                    getMenu().findItem(R.id.fragment_discover).setChecked(true);
        }

        adapter = new DiscoverPostRecyclerViewAdapter(postList, requireActivity().getApplication(), new DiscoverPostRecyclerViewAdapter.OnItemClickListener() {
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

//        fragmentSearchHoodBinding.textviewShPointOfInterest.setText(pointOfInterest.getName());

        postViewModel.getDiscoverPostLiveData(pointOfInterest.getLatitude(), pointOfInterest.getLongitude()).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Post> fetchedPost = postResponse.getPostList();

                        postList.clear();
                        postList.addAll(fetchedPost);
                        adapter.notifyDataSetChanged();

                        if (postList.isEmpty()) {
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.VISIBLE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.GONE);
                        }else{
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.GONE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.VISIBLE);
                        }
                    } else {
                        ErrorMessagesUtil errorMessagesUtil =
                                new ErrorMessagesUtil(requireActivity().getApplication());
                        Snackbar.make(view, errorMessagesUtil.
                                        getErrorMessage(((Result.Error) result).getMessage()),
                                Snackbar.LENGTH_SHORT).show();
                        //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                    }
                });

    }
}