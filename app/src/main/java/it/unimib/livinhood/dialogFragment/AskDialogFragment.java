package it.unimib.livinhood.dialogFragment;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import it.unimib.livinhood.R;


public class AskDialogFragment extends DialogFragment {

    private OnDialogResultListener mListener;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Bundle args = getArguments();
        String message = args != null ? args.getString("message") : "";

        return new MaterialAlertDialogBuilder(requireContext())
                .setMessage(message)
                .setPositiveButton(R.string.ask_dialog_confirm, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        if (mListener != null) {
                            mListener.onDialogPositiveClick(); // Passa il risultato al fragment padre
                        }
                    }
                })
                .setNegativeButton(R.string.ask_dialog_cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        if (mListener != null) {
                            mListener.onDialogNegativeClick(); // Passa il risultato al fragment padre
                        }
                    }
                })
                .create();
    }

    // Collega il listener quando il dialog viene attaccato all'activity
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof OnDialogResultListener) {
            mListener = (OnDialogResultListener) parentFragment;
        } else {
            throw new ClassCastException(parentFragment.toString()
                    + " deve implementare OnDialogResultListener");
        }
    }
}