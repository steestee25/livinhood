package it.unimib.livinhood.ui.discover;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import it.unimib.livinhood.R;


public class SearchHoodFragment extends Fragment {

    private static final String TAG = SearchHoodFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    public SearchHoodFragment() {
        // Required empty public constructor
    }

    public static SearchHoodFragment newInstance() {
        return new SearchHoodFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_search_hood, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}