package infosecadventures.allsafe.challenges;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import infosecadventures.allsafe.R;

public class InsecureService extends Fragment {

    private boolean serviceStarted = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_insecure_service,
                container,
                false
        );

        Button startButton = view.findViewById(R.id.start);
        Button stopButton = view.findViewById(R.id.stop);

        startButton.setEnabled(true);
        stopButton.setEnabled(false);

        startButton.setOnClickListener(v -> {

            if (serviceStarted) {
                return;
            }

            Intent intent = new Intent(
                    requireContext(),
                    RecorderService.class
            );

            requireContext().startService(intent);

            serviceStarted = true;
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
        });

        stopButton.setOnClickListener(v -> {

            if (!serviceStarted) {
                return;
            }

            Intent intent = new Intent(
                    requireContext(),
                    RecorderService.class
            );

            requireContext().stopService(intent);

            serviceStarted = false;
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        });

        return view;
    }

    @Override
    public void onDestroyView() {

        if (serviceStarted && isAdded()) {
            requireContext().stopService(
                    new Intent(
                            requireContext(),
                            RecorderService.class
                    )
            );

            serviceStarted = false;
        }

        super.onDestroyView();
    }
}