package zero.latency;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

public final class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "ZeroLatency";
    private static final String INSTALL_DIR = "/data/adb/zero-latency";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        PendingResult pendingResult = goAsync();
        runNow(context, pendingResult::finish);
    }

    static void runNow(Context context, Runnable onFinished) {
        Context appContext = context.getApplicationContext();
        new Thread(() -> {
            try {
                File binary = new File(appContext.getFilesDir(), "latency-fixer");
                try (InputStream input = appContext.getAssets().open("latency-fixer");
                     FileOutputStream output = new FileOutputStream(binary)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                }

                String installedBinary = INSTALL_DIR + "/latency-fixer";
                String logFile = INSTALL_DIR + "/latency-fixer.log";
                String command = "mkdir -p " + INSTALL_DIR
                        + " && cp " + shellQuote(binary.getAbsolutePath()) + " " + installedBinary
                        + " && chmod 700 " + installedBinary
                        + " && " + installedBinary + " >> " + logFile + " 2>&1";
                Process process = new ProcessBuilder("su", "-c", command)
                        .redirectOutput(new File("/dev/null"))
                        .redirectError(new File("/dev/null"))
                        .start();
                process.getOutputStream().close();
                if (!process.waitFor(30, TimeUnit.SECONDS)) {
                    process.destroy();
                    Log.e(TAG, "Timed out applying boot tweaks");
                } else if (process.exitValue() != 0) {
                    Log.e(TAG, "Root command failed with exit code " + process.exitValue());
                }
            } catch (Exception e) {
                Log.e(TAG, "Unable to apply boot tweaks", e);
            } finally {
                onFinished.run();
            }
        }, "zero-latency-boot").start();
    }

    private static String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
