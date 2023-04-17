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
    private ImageView imageView;
    private TextView textView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
        imageView = view.findViewById(R.id.bottom_sheet_image);
        textView = view.findViewById(R.id.bottom_sheet_text);

        Bundle bundle = getArguments();
        if (bundle != null) {
            int imageResourceId = bundle.getInt("imageResourceId");
            Drawable drawable = getResources().getDrawable(imageResourceId);
            imageView.setImageDrawable(drawable);

            String text = bundle.getString("text");
            textView.setText(text);
        }

        return view;
    }
}
