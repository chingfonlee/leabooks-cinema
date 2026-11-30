package com.leabook.cinema;

import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebView;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(LocalVideoLibraryPlugin.class);
        super.onCreate(savedInstanceState);

        // Keep 86-inch display awake while reading/autoplaying
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        applyImmersiveMode();
        ensureWebViewFocus();
    }

    @Override
    public void onResume() {
        super.onResume();
        ensureWebViewFocus();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyImmersiveMode();
            ensureWebViewFocus();
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();

        // Intercept D-Pad arrows natively and forward directly to JS so Android WebView's
        // built-in spatial navigation / ViewRootImpl focusSearch never fights with JS focus.
        String arrowKey = null;
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP) arrowKey = "ArrowUp";
        else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) arrowKey = "ArrowDown";
        else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) arrowKey = "ArrowLeft";
        else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) arrowKey = "ArrowRight";

        if (arrowKey != null) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                WebView webView = getBridge() != null ? getBridge().getWebView() : null;
                if (webView != null) {
                    final String js =
                        "window.dispatchEvent(new KeyboardEvent('keydown', {key:'"
                        + arrowKey
                        + "',code:'"
                        + arrowKey
                        + "',bubbles:true,cancelable:true}));";
                    webView.evaluateJavascript(js, null);
                }
            }
            return true;
        }

        // Normalize Android TV / whiteboard remote OK (DPAD_CENTER) to ENTER for WebView
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER) {
            KeyEvent mapped = new KeyEvent(
                event.getDownTime(),
                event.getEventTime(),
                event.getAction(),
                KeyEvent.KEYCODE_ENTER,
                event.getRepeatCount(),
                event.getMetaState(),
                event.getDeviceId(),
                event.getScanCode(),
                event.getFlags(),
                event.getSource()
            );
            return super.dispatchKeyEvent(mapped);
        }
        return super.dispatchKeyEvent(event);
    }

    private void ensureWebViewFocus() {
        if (getBridge() != null && getBridge().getWebView() != null) {
            WebView webView = getBridge().getWebView();
            webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
            webView.setFocusable(true);
            webView.setFocusableInTouchMode(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                webView.setDefaultFocusHighlightEnabled(false);
            }
            webView.requestFocus();
        }
    }

    private void applyImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.hide(WindowInsetsCompat.Type.systemBars());
            controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }
}
