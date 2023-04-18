package it.unimib.livinhood.ui.main;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import it.unimib.livinhood.R;

public class BottomSheetFragment extends BottomSheetDialogFragment {
    private ImageView imageViewAddPost;
    private TextView textViewAddPost;
    private ImageView imageViewAddReport;
    private TextView textViewAddReport;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
        //imageViewAddPost = view.findViewById(R.id.image_add_post);
        textViewAddPost = view.findViewById(R.id.text_add_post);
        //imageViewAddReport = view.findViewById(R.id.image_add_report);
        textViewAddReport = view.findViewById(R.id.text_add_report);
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

        return view;
    }
}
