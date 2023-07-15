package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostUserRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.Constants;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;


public class AccountFragment extends Fragment {

    private static final String TAG = AccountFragment.class.getSimpleName();

    private UserViewModel userViewModel;
    private PostUserViewModel postUserViewModel;

    DataEncryptionUtil dataEncryptionUtil;
    private TextView textViewUsername;

    private MaterialCardView cardViewRecyclerView;

    private MaterialCardView cardViewNoPost;
    private ImageView imageViewNoPost;

    private RecyclerView recyclerView;
    private PostUserRecyclerViewAdapter adapter;
    private List<PostUser> postList;


    public AccountFragment() {
        // Required empty public constructor
    }


    public static AccountFragment newInstance() {
        return new AccountFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IUserRepository userRepository = ServiceLocator.getInstance().
                getUserRepository(requireActivity().getApplication());
        userViewModel = new ViewModelProvider(
                requireActivity(),
                new UserViewModelFactory(userRepository)).get(UserViewModel.class);


        IPostUserRepositoryWithLiveData postUserRepositoryWithLiveData =
                ServiceLocator.getInstance().getPostUserRepository(
                        requireActivity().getApplication());

        if (postUserRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            postUserViewModel = new ViewModelProvider(
                    requireActivity(),
                    new PostUserViewModelFactory(postUserRepositoryWithLiveData)).get(PostUserViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        postList = new ArrayList<>();

        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_account, container, false);

//        textViewUsername.setText(getAuthorUsername());

        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardViewRecyclerView = view.findViewById(R.id.cardView_recycler_view);
        cardViewNoPost = view.findViewById(R.id.cardView_no_post);
        cardViewNoPost.setVisibility(View.GONE);

        //setupMenu(view);

        // TODO recuperare username
        /*String idToken = null;
        // recupero idToken
        try {
            idToken = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }*/

        textViewUsername = view.findViewById(R.id.text_username);
        textViewUsername.setText("mario");

        // fa comparire il simbolo delle impostazioni nella toolbar
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                // It adds the menu item in the toolbar
                menuInflater.inflate(R.menu.top_app_bar, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.settings) {
                    Log.d(TAG, "Settings menu item pressed");
                    Navigation.findNavController(view).navigate(
                            R.id.action_fragment_account_to_settingsFragment2);
                }
                if (menuItem.getItemId() == R.id.add) {
                    Log.d(TAG, "Add menu item pressed");
                    /*Navigation.findNavController(view).navigate(
                            R.id.action_fragment_account_to_addPostFragment);*/

                    BottomSheetFragment bottomSheetFragment = new BottomSheetFragment();
                    Bundle args = new Bundle();
                    args.putInt("imgAddPoi", R.drawable.ic_baseline_add_24);
                    args.putString("textAddPoi", getString(R.string.add_poi));
                    args.putInt("imgAddPost", R.drawable.ic_baseline_add_24);
                    args.putString("textAddPost", getString(R.string.add_post));
                    args.putInt("imgAddReport", R.drawable.ic_baseline_add_24);
                    args.putString("textAddReport", getString(R.string.add_report));
                    bottomSheetFragment.setArguments(args);
                    bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");
                }
                return false;
            }
            // Use getViewLifecycleOwner() to avoid that the listener
            // associated with a menu icon is called twice
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);


        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        postList = new ArrayList<>();

//        // Aggiungi le immagini alla lista
//        postList.add(new PostUser("Author 1", "Title 1", "Date 1"));
//        postList.add(new PostUser("Author 2", "Title 2", "Date 2"));
//        postList.add(new PostUser("Author 3", "Title 3", "Date 3"));
//        postList.add(new PostUser("Author 4", "Title 4", "Date 4"));
//        postList.add(new PostUser("Author 5", "Title 5", "Date 5"));
//        postList.add(new PostUser("Author 6", "Title 6", "Date 6"));
//        postList.add(new PostUser("Author 7", "Title 7", "Date 7"));
//        postList.add(new PostUser("Author 8", "Title 8", "Date 8"));
//        postList.add(new PostUser("Author 9", "Title 9", "Date 9"));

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

        SharedPreferencesUtil sharedPreferencesUtil =
                new SharedPreferencesUtil(requireActivity().getApplication());

//        boolean isFirstLoading = sharedPreferencesUtil.readBooleanData(Constants.SHARED_PREFERENCES_FILE_NAME,
//                Constants.SHARED_PREFERENCES_FIRST_LOADING);
        boolean isFirstLoading = true;

        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }

       String userId = getAuthorId();

        Log.d(TAG, "UserId: " + userId);

        // TODO mettere userid dinamico
        postUserViewModel.getPost(userId, Long.parseLong(lastUpdate)).observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                if (result.isSuccess()) {
                    postList.clear();
                    postList.addAll(((Result.PostUserResponseSuccess)result).getData().getPostList());
                    adapter.notifyDataSetChanged();
                    if (isFirstLoading) {
                        sharedPreferencesUtil.writeBooleanData(Constants.SHARED_PREFERENCES_FILE_NAME,
                                Constants.SHARED_PREFERENCES_FIRST_LOADING, false);
                    }
                    Log.d(TAG, "POSTLIST: " + postList);
                    if(postList.isEmpty()){
                        cardViewNoPost.setVisibility(View.VISIBLE);
                        cardViewRecyclerView.setVisibility(View.GONE);
                    }
                } else {
                    ErrorMessagesUtil errorMessagesUtil =
                            new ErrorMessagesUtil(requireActivity().getApplication());
                    Snackbar.make(view, errorMessagesUtil.
                                    getErrorMessage(((Result.Error)result).getMessage()),
                            Snackbar.LENGTH_SHORT).show();
                }
//                progressBar.setVisibility(View.GONE);
            }
        });
    }

    // read DataEncriptionUtil to obtain userId
    public String getAuthorId() {

        String idToken = null;

        // recupero idToken
        try {
            idToken = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        return idToken;
    }

    // read DataEncriptionUtil to obtain userId
    public String getAuthorUsername() {
        String username = null;

        // recupero idToken
        try {
            username = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, USERNAME);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        return username;
    }

}
