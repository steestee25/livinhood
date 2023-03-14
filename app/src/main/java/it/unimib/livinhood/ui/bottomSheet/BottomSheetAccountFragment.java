package it.unimib.livinhood.ui.bottomSheet;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import it.unimib.livinhood.R;
import it.unimib.livinhood.ui.welcome.LoginFragment;
import it.unimib.livinhood.ui.welcome.RegisterFragment;


public class BottomSheetAccountFragment extends BottomSheetDialogFragment {

    private static final String TAG = BottomSheetAccountFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    public BottomSheetAccountFragment() {
        // Required empty public constructor
    }

    public static BottomSheetAccountFragment newInstance() {
        return new BottomSheetAccountFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bottom_sheet_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}