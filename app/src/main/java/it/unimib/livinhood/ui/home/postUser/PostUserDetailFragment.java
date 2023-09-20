package it.unimib.livinhood.ui.home.postUser;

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
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import it.unimib.livinhood.R;
import it.unimib.livinhood.databinding.FragmentPostDetailBinding;
import it.unimib.livinhood.databinding.FragmentPostUserDetailBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.ui.home.postDetail.BottomSheetPostDetailFragment;
import it.unimib.livinhood.ui.home.postDetail.PostDetailFragmentArgs;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;

/**
 * Fragment that shows the postUser content.
 */
public class PostUserDetailFragment extends Fragment {

    private static final String TAG = PostUserDetailFragment.class.getSimpleName();

    private String postDetailFragmentTitle = null;

    private FragmentPostUserDetailBinding fragmentPostUserDetailBinding;

    public PostUserDetailFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment.
     *
     * @return A new instance of fragment PostDetailFragment.
     */
    public static PostUserDetailFragment newInstance() {
        return new PostUserDetailFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        fragmentPostUserDetailBinding = FragmentPostUserDetailBinding.inflate(inflater, container, false);
        return fragmentPostUserDetailBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        PostUser postUser = PostUserDetailFragmentArgs.fromBundle(getArguments()).getPostUser();

        postDetailFragmentTitle = postUser.getTitle();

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


        //Log.d(TAG, String.valueOf(postUser.getAuthor()));

        Glide.with(fragmentPostUserDetailBinding.imageviewPost.getContext()).
                load(postUser.getUrlToImage()).
                placeholder(R.drawable.img_post).
                into(fragmentPostUserDetailBinding.imageviewPost);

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

        BottomSheetPostUserDetailFragment bottomSheetFragment = new BottomSheetPostUserDetailFragment();
        Bundle args = new Bundle();
        args.putString("textPostUserId", String.valueOf(postUser.getFirestoreID()));
        args.putString("textPostUserUrl", String.valueOf(postUser.getUrlToImage()));

        args.putString("textAuthorUsername", String.valueOf(postUser.getAuthorUsername()));

        args.putString("textLatitude", String.valueOf(postUser.getLatitude()));
        args.putString("textLongitude", String.valueOf(postUser.getLongitude()));

        args.putString("textTitle", String.valueOf(postUser.getTitle()));
        args.putString("textDescription", String.valueOf(postUser.getDescription()));

        args.putString("date", String.valueOf(postUser.getDate()));

        bottomSheetFragment.setArguments(args);
        bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");


        fragmentPostUserDetailBinding.extendedFabAreaViewDetails.setOnClickListener(v -> {
            bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        fragmentPostUserDetailBinding = null;
    }
}
