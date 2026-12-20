package zero.latency;

import android.app.Activity;
import android.os.Bundle;

public final class SetupActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BootReceiver.runNow(this, () -> runOnUiThread(this::finish));
    }
}
