package infosecadventures.allsafe.challenges;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.widget.Toast;

public class RecorderService extends Service {

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Toast.makeText(
                this,
                "Secure demo service started!",
                Toast.LENGTH_SHORT
        ).show();

        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {

        Toast.makeText(
                this,
                "Secure demo service stopped!",
                Toast.LENGTH_SHORT
        ).show();

        super.onDestroy();
    }
}