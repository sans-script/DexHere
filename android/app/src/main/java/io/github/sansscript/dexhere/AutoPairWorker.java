package io.github.sansscript.dexhere;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import io.github.sansscript.dexhere.adb.AdbClient;
import io.github.sansscript.dexhere.adb.AdbInvalidPairingCodeException;
import io.github.sansscript.dexhere.adb.AdbKey;
import io.github.sansscript.dexhere.adb.AdbMdns;
import io.github.sansscript.dexhere.adb.AdbPairingClient;
import io.github.sansscript.dexhere.adb.PreferenceAdbKeyStore;

/**
 * The pair-then-start flow (SPAKE2 handshake, mDNS connect-port discovery, and starting DexServer
 * on this same tablet through its wireless-debugging service), shared by the manual code form and
 * PairingAccessibilityService's automatic path. It does not use a PC. Takes a plain Context, never
 * an Activity: live
 * testing confirmed that bringing MainActivity to the foreground while Settings' own "Pair device
 * with pairing code" dialog is still open kills that dialog's ephemeral pairing session right as
 * we try to use it (ECONNREFUSED), because covering/backgrounding it tears the session down. So
 * the automatic path must never start any Activity of ours until after pairing has succeeded.
 */
final class AutoPairWorker {
    private static final String TAG = "AutoPairWorker";
    // Android splits the ADB key comment on ASCII whitespace when displaying the paired name.
    // A nonbreaking space keeps the two words together in Wireless debugging settings.
    private static final String ADB_DEVICE_NAME = "Dex\u00a0Here";

    /** Mirrors MainActivity.logBlock's signature so a method reference to it can be passed as-is;
     *  PairingAccessibilityService instead adapts this to a Toast since it has no boot log. */
    interface Logger {
        void log(String tag, String text);
    }

    private AutoPairWorker() {
    }

    static void run(Context appContext, String host, int port, String code, Logger log) {
        log.log(null, appContext.getString(R.string.pair_pairing, host, port));
        AdbKey key = new AdbKey(new PreferenceAdbKeyStore(
                appContext.getSharedPreferences("dexhere_adbkey", Context.MODE_PRIVATE)), ADB_DEVICE_NAME);
        try {
            boolean ok;
            try (AdbPairingClient pairingClient = new AdbPairingClient(host, port, code, key)) {
                ok = pairingClient.start();
            }
            if (!ok) {
                log.log("fail", appContext.getString(R.string.pair_failed_handshake));
                return;
            }
        } catch (Exception e) {
            boolean badCode = e instanceof AdbInvalidPairingCodeException;
            Log.w(TAG, "pairing failed", e);
            log.log("fail", badCode ? appContext.getString(R.string.pair_bad_code)
                    : appContext.getString(R.string.pair_error, e.toString()));
            return;
        }
        log.log(null, appContext.getString(R.string.pair_paired, host));
        connectAndStart(appContext, host, key, log);
    }

    /** After pairing, finds the wireless-debugging connect port via mDNS and starts DexServer on
     *  the tablet through an authenticated ADB connection back to itself. */
    private static void connectAndStart(Context appContext, String host, AdbKey key, Logger log) {
        log.log(null, appContext.getString(R.string.pair_discovering));
        final Object lock = new Object();
        final int[] portHolder = {-1};
        AdbMdns mdns = new AdbMdns(appContext, AdbMdns.TLS_CONNECT, p -> {
            synchronized (lock) {
                if (p > 0 && portHolder[0] < 0) {
                    portHolder[0] = p;
                    lock.notifyAll();
                }
            }
            return kotlin.Unit.INSTANCE;
        });
        mdns.start();
        synchronized (lock) {
            if (portHolder[0] < 0) {
                try { lock.wait(8000); } catch (InterruptedException ignored) { }
            }
        }
        mdns.stop();
        int port = portHolder[0];
        if (port < 0) {
            log.log("fail", appContext.getString(R.string.pair_no_connect_port));
            return;
        }
        log.log(null, appContext.getString(R.string.pair_connecting, host, port));
        try (AdbClient client = new AdbClient(host, port, key)) {
            client.connect();
            String serverLog = "/data/local/tmp/dexhere-server.log";
            String cmd = "umask 077; : > " + serverLog + "; chmod 600 " + serverLog
                    + "; CLASSPATH=" + appContext.getApplicationInfo().sourceDir
                    + " nohup app_process / io.github.sansscript.dexhere.DexServer >" + serverLog
                    + " 2>&1 </dev/null & server_pid=$!; sleep 1; "
                    + "if kill -0 \"$server_pid\" 2>/dev/null; then echo DEXHERE_SERVER_STARTED; "
                    + "else cat " + serverLog + "; exit 1; fi";
            StringBuilder output = new StringBuilder();
            client.shellCommand(cmd, bytes -> {
                output.append(new String(bytes, StandardCharsets.UTF_8));
                return kotlin.Unit.INSTANCE;
            });
            if (!output.toString().contains("DEXHERE_SERVER_STARTED")) {
                throw new IOException("Local DeX server did not start: " + output.toString().trim());
            }

            long deadline = SystemClock.elapsedRealtime() + 5000;
            while (ServerProvider.server() == null && SystemClock.elapsedRealtime() < deadline) {
                try { Thread.sleep(100); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Interrupted while waiting for the local DeX server", e);
                }
            }
            if (ServerProvider.server() == null) {
                throw new IOException("The local DeX server started but did not attach to DeX Here");
            }

            // Attaching the privileged service only means setup is ready. The desktop is not
            // running until MainActivity obtains a real Samsung DeX display from s.start().
            log.log(null, appContext.getString(R.string.pair_opening_app));
            Intent openApp = new Intent(appContext, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            appContext.startActivity(openApp);
        } catch (Exception e) {
            Log.w(TAG, "connect/start failed", e);
            log.log("fail", appContext.getString(R.string.pair_connect_error, e.toString()));
        }
    }
}
