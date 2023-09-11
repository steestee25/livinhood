package it.unimib.livinhood.ui.settings;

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
import it.unimib.livinhood.adapter.ReportUserRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.report_user.IReportUserRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.ui.main.PostUserViewModel;
import it.unimib.livinhood.ui.main.PostUserViewModelFactory;
import it.unimib.livinhood.ui.main.ReportUserViewModel;
import it.unimib.livinhood.ui.main.ReportUserViewModelFactory;
import it.unimib.livinhood.util.Constants;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;


public class PublishedReportsFragment extends Fragment {

    private static final String TAG = PublishedReportsFragment.class.getSimpleName();

    private ReportUserViewModel reportUserViewModel;

    DataEncryptionUtil dataEncryptionUtil;

    private MaterialCardView cardViewRecyclerView;

    private MaterialCardView cardViewNoPost;

    private RecyclerView recyclerView;
    private ReportUserRecyclerViewAdapter adapter;
    private List<ReportUser> reportList;


    public PublishedReportsFragment() {
        // Required empty public constructor
    }


    public static PublishedReportsFragment newInstance() {
        return new PublishedReportsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IReportUserRepositoryWithLiveData reportUserRepositoryWithLiveData =
                ServiceLocator.getInstance().getReportUserRepository(
                        requireActivity().getApplication());

        if (reportUserRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            reportUserViewModel = new ViewModelProvider(
                    requireActivity(),
                    new ReportUserViewModelFactory(reportUserRepositoryWithLiveData)).get(ReportUserViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        reportList = new ArrayList<>();

        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_published_reports, container, false);

        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardViewRecyclerView = view.findViewById(R.id.cardView_recycler_view);
        cardViewNoPost = view.findViewById(R.id.cardView_no_report);
        cardViewNoPost.setVisibility(View.GONE);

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

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        adapter = new ReportUserRecyclerViewAdapter(reportList, requireActivity().getApplication(), new ReportUserRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onReportUserItemClick(ReportUser report) {
                Snackbar snackbar = Snackbar
                        .make(getView(), report.getTitle(), Snackbar.LENGTH_LONG);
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

        TextView textViewNumberOfPost = view.findViewById(R.id.text_view_number_of_posts);

        reportUserViewModel.getReportUser(userId, Long.parseLong(lastUpdate)).observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                if (result.isSuccess()) {
                    reportList.clear();
                    reportList.addAll(((Result.ReportUserResponseSuccess) result).getData().getReportUserList());
                    adapter.notifyDataSetChanged();

                    if (isFirstLoading) {
                        sharedPreferencesUtil.writeBooleanData(Constants.SHARED_PREFERENCES_FILE_NAME,
                                Constants.SHARED_PREFERENCES_FIRST_LOADING, false);
                    }
                    Log.d(TAG, "POSTLIST: " + reportList);
                    if (reportList.isEmpty()) {
                        cardViewNoPost.setVisibility(View.VISIBLE);
                        cardViewRecyclerView.setVisibility(View.GONE);
                    }
                } else {
                    ErrorMessagesUtil errorMessagesUtil =
                            new ErrorMessagesUtil(requireActivity().getApplication());
                    Snackbar.make(view, errorMessagesUtil.
                                    getErrorMessage(((Result.Error) result).getMessage()),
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
