package infosecadventures.allsafe.challenges;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import infosecadventures.allsafe.R;

public class NoteReceiver extends BroadcastReceiver {

    private static final String ACTION_PROCESS_NOTE =
            "infosecadventures.allsafe.action.PROCESS_NOTE";

    private static final String CHANNEL_ID = "ALLSAFE";

    private static final int NOTIFICATION_ID = 1;

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null
                || !ACTION_PROCESS_NOTE.equals(intent.getAction())) {
            return;
        }

        String note = intent.getStringExtra("note");

        if (note == null
                || note.trim().isEmpty()
                || note.length() > 5000) {
            return;
        }

        createNotificationChannel(context);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID);

        builder.setContentTitle("Notification from Allsafe");
        builder.setContentText("Your note has been received.");
        builder.setSmallIcon(R.mipmap.ic_launcher_round);
        builder.setAutoCancel(true);
        builder.setPriority(NotificationCompat.PRIORITY_HIGH);

        try {
            NotificationManagerCompat
                    .from(context)
                    .notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            // Notification permission is not granted.
        }
    }

    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "ALLSAFE_NOTIFICATION",
                    NotificationManager.IMPORTANCE_HIGH
            );

            NotificationManager manager =
                    (NotificationManager) context.getSystemService(
                            Context.NOTIFICATION_SERVICE
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}