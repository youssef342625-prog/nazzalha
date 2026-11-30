package com.nazzalha.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.ViewTreeObserver;
import android.widget.EditText;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// When the app comes to the front and the link box is empty, paste a copied link into it.
public class AutoPaste {
    private static String last = "";

    public static void attach(final EditText in) {
        in.getViewTreeObserver().addOnWindowFocusChangeListener(new ViewTreeObserver.OnWindowFocusChangeListener() {
            public void onWindowFocusChanged(boolean hasFocus) {
                if (hasFocus) paste(in);
            }
        });
    }

    private static void paste(EditText in) {
        try {
            if (in.getText().toString().trim().length() > 0) return;
            ClipboardManager cm = (ClipboardManager) in.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return;
            ClipData d = cm.getPrimaryClip();
            if (d == null || d.getItemCount() == 0 || d.getItemAt(0).getText() == null) return;
            Matcher m = Pattern.compile("https?://\\S+").matcher(d.getItemAt(0).getText().toString());
            if (!m.find()) return;
            String u = m.group();
            if (u.equals(last)) return;
            last = u;
            in.setText(u);
        } catch (Throwable ignored) {
        }
    }
}
