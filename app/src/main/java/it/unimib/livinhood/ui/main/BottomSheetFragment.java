package it.unimib.livinhood.ui.main;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import it.unimib.livinhood.R;

public class BottomSheetFragment extends BottomSheetDialogFragment {
    private static final String TAG = BottomSheetFragment.class.getSimpleName();

    private ImageView imageViewAddPost;
    private TextView textViewAddPost;
    private CardView cardViewAddPost;

    private ImageView imageViewAddReport;
    private TextView textViewAddReport;
    private CardView cardViewAddReport;

    public BottomSheetFragment() {
        // Required empty public constructor
    }

    public static BottomSheetFragment newInstance() {
        return new BottomSheetFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //imageViewAddPost = view.findViewById(R.id.image_add_post);
        textViewAddPost = view.findViewById(R.id.text_author);
        //imageViewAddReport = view.findViewById(R.id.image_add_report);
        textViewAddReport = view.findViewById(R.id.text_title);
        Drawable drawable;

        Bundle bundle = getArguments();
        if (bundle != null) {
            /*int imgAddPost = bundle.getInt("imgAddPost");
            drawable = getResources().getDrawable(imgAddPost);
            imageViewAddPost.setImageDrawable(drawable);

            int imgAddReport = bundle.getInt("imgAddReport");
            drawable = getResources().getDrawable(imgAddReport);
            imageViewAddReport.setImageDrawable(drawable);*/

            String textAddPost = bundle.getString("textAddPost");
            textViewAddPost.setText(textAddPost);
            String textAddReport = bundle.getString("textAddReport");
            textViewAddReport.setText(textAddReport);
        }

        // TODO verificare se conviene usare live data per comunicare click
        cardViewAddPost = view.findViewById(R.id.cardview_bottom_sheet_author);
        cardViewAddPost.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_fragment_account_to_addPostFragment);
            dismiss();
        });

        cardViewAddReport = view.findViewById(R.id.cardview_bottom_sheet_post);
        cardViewAddReport.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_fragment_account_to_addReportFragment);
            dismiss();
        });

    }
}
