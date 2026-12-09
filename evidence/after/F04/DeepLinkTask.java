package infosecadventures.allsafe.challenges;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class DeepLinkTask extends AppCompatActivity {

    private static final String EXPECTED_SCHEME = "allsafe";
    private static final String EXPECTED_HOST = "infosecadventures";
    private static final String EXPECTED_PATH = "/congrats";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deep_link_task);

        View container = findViewById(R.id.container);
        container.setVisibility(View.GONE);

        Intent intent = getIntent();

        if (intent == null
                || !Intent.ACTION_VIEW.equals(intent.getAction())) {
            showInvalidLink();
            return;
        }

        Uri data = intent.getData();

        if (!isValidDeepLink(data)) {
            showInvalidLink();
            return;
        }

        String key = data.getQueryParameter("key");

        if (key == null || key.trim().isEmpty()) {
            SnackUtil.INSTANCE.simpleMessage(
                    this,
                    "No key provided!"
            );
            return;
        }

        if (key.equals(getString(R.string.key))) {
            container.setVisibility(View.VISIBLE);

            SnackUtil.INSTANCE.simpleMessage(
                    this,
                    "Good job, you did it!"
            );
        } else {
            SnackUtil.INSTANCE.simpleMessage(
                    this,
                    "Wrong key, try harder!"
            );
        }
    }

    private boolean isValidDeepLink(Uri data) {

        if (data == null) {
            return false;
        }

        return EXPECTED_SCHEME.equals(data.getScheme())
                && EXPECTED_HOST.equals(data.getHost())
                && EXPECTED_PATH.equals(data.getPath());
    }

    private void showInvalidLink() {
        SnackUtil.INSTANCE.simpleMessage(
                this,
                "Invalid or unauthorized deep link!"
        );
    }
}