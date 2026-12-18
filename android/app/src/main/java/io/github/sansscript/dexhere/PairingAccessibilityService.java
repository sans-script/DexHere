package io.github.sansscript.dexhere;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Watches the Settings app (and no other app) for the specific pairing dialog Settings itself
 * draws when the user taps "Pair device with pairing code". Reads the
 * IP:port and 6-digit code straight off that dialog's text and pairs with them itself, in the
 * background, so nobody has to copy or type either one.
 *
 * Deliberately never starts any Activity of ours to do this: live testing showed that bringing
 * MainActivity to the foreground here covers/backgrounds Settings' dialog, which tears down its
 * ephemeral pairing session right as AutoPairWorker tries to connect (ECONNREFUSED). Running the
 * whole flow headless, through this service's own (application) Context, leaves that dialog alone
 * on screen until pairing has actually finished.
 *
 * Read-only as far as Settings' UI goes: this service never performs an action on it. Parsing is
 * restricted to the dialog's title and its Wi-Fi pairing-code and IP-address labels.
 */
public final class PairingAccessibilityService extends AccessibilityService {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AutoPairWorker.Logger toastLogger = (tag, text) -> {
        String prefix = "ok".equals(tag) ? "\u2713 " : "fail".equals(tag) ? "\u2717 " : "";
        mainHandler.post(() -> Toast.makeText(getApplicationContext(), prefix + text, Toast.LENGTH_LONG).show());
    };

    private String lastHandled = "";
    private volatile boolean pairing;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (pairing) return;
        if (event == null || event.getPackageName() == null
                || !"com.android.settings".contentEquals(event.getPackageName())) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        List<String> texts = new ArrayList<>();
        collectText(root, texts);
        // Settings is the only package this service can inspect, and pairing only proceeds from
        // the specific pairing dialog. A random six-digit value on another Settings screen is
        // never enough to trigger an ADB connection.
        PairingDetailsParser.Details details = PairingDetailsParser.parse(texts);
        if (details == null) {
            lastHandled = "";
            return;
        }

        // Keep only the endpoint to suppress duplicate accessibility events; never retain the
        // six-digit code after the one pairing attempt.
        String key = details.host + "/" + details.port;
        if (key.equals(lastHandled)) return;
        lastHandled = key;

        pairing = true;
        worker.execute(() -> {
            try {
                AutoPairWorker.run(getApplicationContext(), details.host, details.port, details.code, toastLogger);
            } finally {
                pairing = false;
            }
        });
    }

    private void collectText(AccessibilityNodeInfo node, List<String> out) {
        if (node == null) return;
        CharSequence t = node.getText();
        if (t != null && t.length() > 0) out.add(t.toString());
        int n = node.getChildCount();
        for (int i = 0; i < n; i++) {
            collectText(node.getChild(i), out);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
