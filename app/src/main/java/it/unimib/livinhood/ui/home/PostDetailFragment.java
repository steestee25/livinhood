package it.unimib.livinhood.ui.home;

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
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;

import it.unimib.livinhood.R;
import it.unimib.livinhood.databinding.FragmentPostDetailBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;

/**
 * Fragment that shows the post content.
 */
public class PostDetailFragment extends Fragment {

    private static final String TAG = PostDetailFragment.class.getSimpleName();

    private String postDetailFragmentTitle = null;

    private FragmentPostDetailBinding fragmentPostDetailBinding;

    public PostDetailFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment.
     *
     * @return A new instance of fragment PostDetailFragment.
     */
    public static PostDetailFragment newInstance() {
        return new PostDetailFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        fragmentPostDetailBinding = FragmentPostDetailBinding.inflate(inflater, container, false);
        return fragmentPostDetailBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Post post = PostDetailFragmentArgs.fromBundle(getArguments()).getPost();

        postDetailFragmentTitle = post.getTitle();

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(postDetailFragmentTitle);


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


        //Log.d(TAG, String.valueOf(post.getAuthor()));

        Glide.with(fragmentPostDetailBinding.imageviewPost.getContext()).
                load(post.getUrlToImage()).
                placeholder(R.drawable.img_news).
                into(fragmentPostDetailBinding.imageviewPost);

        /*fragmentPostDetailBinding.textviewPostTitle.setText(post.getTitle());
        fragmentPostDetailBinding.textviewPostContent.setText(post.getContent());*/
        NavBackStackEntry navBackStackEntry = Navigation.
                findNavController(view).getPreviousBackStackEntry();

        // Logic to highlight the correct tab in BottomNavigationView when the user
        // goes to PostDetailFragment from a tab which is neither CountryPostFragment
        // nor FavoritePostFragment
        if (navBackStackEntry != null &&
                navBackStackEntry.getDestination().getId() == R.id.fragment_home) {
            ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_navigation)).
                    getMenu().findItem(R.id.fragment_home).setChecked(true);
        } /*else if (navBackStackEntry != null &&
                navBackStackEntry.getDestination().getId() == R.id.fragment_favorite_post) {
            ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_navigation)).
                    getMenu().findItem(R.id.fragment_favorite_post).setChecked(true);
        }*/

        BottomSheetPostDetailFragment bottomSheetFragment = new BottomSheetPostDetailFragment();
        Bundle args = new Bundle();
        args.putString("textAuthorUsername", String.valueOf(post.getAuthorUsername()));

        args.putString("textLatitude", String.valueOf(post.getLatitude()));
        args.putString("textLongitude", String.valueOf(post.getLongitude()));

        args.putString("textTitle", String.valueOf(post.getTitle()));
        args.putString("textDescription", String.valueOf(post.getDescription()));
        bottomSheetFragment.setArguments(args);
        bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");


        fragmentPostDetailBinding.extendedFabAreaViewDetails.setOnClickListener(v -> {
            bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentPostDetailBinding = null;
    }
}
