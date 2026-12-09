package infosecadventures.allsafe.challenges;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class InsecureBroadcastReceiver extends Fragment {

    private static final String ACTION_PROCESS_NOTE =
            "infosecadventures.allsafe.action.PROCESS_NOTE";

    private TextInputEditText note;

    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        notificationPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {
                            if (isGranted) {
                                sendNoteBroadcast();
                            } else if (isAdded()) {
                                SnackUtil.INSTANCE.simpleMessage(
                                        requireActivity(),
                                        "Notification permission denied."
                                );
                            }
                        }
                );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_insecure_broadcast_receiver,
                container,
                false
        );

        note = view.findViewById(R.id.note);
        Button save = view.findViewById(R.id.save);

        save.setOnClickListener(v -> {

            String noteText = note.getText() != null
                    ? note.getText().toString().trim()
                    : "";

            if (noteText.isEmpty()) {
                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "The note field can't be empty!"
                );
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(
                            requireContext(),
                            Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED) {

                notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );

                return;
            }

            sendNoteBroadcast();
        });

        return view;
    }

    private void sendNoteBroadcast() {

        if (!isAdded() || note == null) {
            return;
        }

        String noteText = note.getText() != null
                ? note.getText().toString().trim()
                : "";

        if (noteText.isEmpty()) {
            return;
        }

        Intent intent = new Intent(
                requireContext(),
                NoteReceiver.class
        );

        intent.setAction(ACTION_PROCESS_NOTE);
        intent.putExtra("note", noteText);

        requireContext().sendBroadcast(intent);

        SnackUtil.INSTANCE.simpleMessage(
                requireActivity(),
                "Saving note..."
        );
    }
}