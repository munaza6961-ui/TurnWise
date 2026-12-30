package com.example.turnwise;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class QueueDialogs {

    /** Shows the add form (existing == null) or the edit form. Runs onSaved after saving. */
    public static void showForm(Context ctx, @Nullable QueueItem existing, Runnable onSaved) {
        if (!UserStore.isDoctor()
                || (existing != null && !existing.isOwnedBy(UserStore.name))) {
            Toast.makeText(ctx, R.string.a3_msg_doctor_only, Toast.LENGTH_SHORT).show();
            return;
        }
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_queue_form, null);

        TextInputLayout tilName = view.findViewById(R.id.tilName);
        TextInputLayout tilWaiting = view.findViewById(R.id.tilWaiting);
        TextInputLayout tilAvg = view.findViewById(R.id.tilAvg);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etWaiting = view.findViewById(R.id.etWaiting);
        TextInputEditText etAvg = view.findViewById(R.id.etAvg);
        MaterialSwitch swOpen = view.findViewById(R.id.swOpen);

        if (existing != null) {
            etName.setText(existing.getName());
            etWaiting.setText(String.valueOf(existing.getWaiting()));
            etAvg.setText(String.valueOf(existing.getAvgMinutes()));
            swOpen.setChecked(existing.isOpen());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setTitle(existing == null ? R.string.a3_add_queue : R.string.a3_edit_queue)
                .setView(view)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.a3_save, null)
                .create();

        // set the click here so the dialog stays open when validation fails
        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    tilName.setError(null);
                    tilWaiting.setError(null);
                    tilAvg.setError(null);

                    String name = textOf(etName).trim();
                    int waiting = parseInt(etWaiting);
                    int avg = parseInt(etAvg);

                    if (name.isEmpty()) {
                        tilName.setError(ctx.getString(R.string.a3_err_name));
                        return;
                    }
                    if (waiting < 0) {
                        tilWaiting.setError(ctx.getString(R.string.a3_err_number));
                        return;
                    }
                    if (avg < 1) {
                        tilAvg.setError(ctx.getString(R.string.a3_err_avg));
                        return;
                    }

                    DbHelper db = DbHelper.getInstance(ctx);
                    if (existing == null) {
                        db.insertQueue(name, waiting, avg, swOpen.isChecked());
                    } else {
                        if (existing.getOwnerName().isEmpty()) {
                            existing.setOwnerName(UserStore.name);
                        }
                        existing.setName(name);
                        existing.setWaiting(waiting);
                        existing.setAvgMinutes(avg);
                        existing.setOpen(swOpen.isChecked());
                        db.updateQueue(existing);
                    }

                    Toast.makeText(ctx,
                            existing == null ? R.string.a3_msg_added : R.string.a3_msg_updated,
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    onSaved.run();
                }));

        dialog.show();
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private static int parseInt(TextInputEditText editText) {
        try {
            return Integer.parseInt(textOf(editText).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}