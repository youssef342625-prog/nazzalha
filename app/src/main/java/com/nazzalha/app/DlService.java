package com.nazzalha.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

// Keeps the app alive with a notification while downloads run, so they continue if the app is closed.
public class DlService extends Service {
    static volatile boolean running = false;
    static volatile String last = "";
    static final int ID = 4402;

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        try {
            startForeground(ID, build(this, "جاري التحميل..."));
            running = true;
        } catch (Throwable t) {
            running = false;
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        super.onDestroy();
    }

    static Notification build(Context c, String text) {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel("dl", "التحميل", NotificationManager.IMPORTANCE_LOW));
            b = new Notification.Builder(c, "dl");
        } else {
            b = new Notification.Builder(c);
        }
        Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        PendingIntent pi = PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        b.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("نزّلها")
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi);
        return b.build();
    }

    static void start(Context c) {
        try {
            if (running) return;
            Intent i = new Intent(c, DlService.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Throwable ignored) {
        }
    }

    static void progress(Context c, String s) {
        last = s;
        if (!running) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.notify(ID, build(c, s));
        } catch (Throwable ignored) {
        }
    }

    static void stop(Context c) {
        try {
            c.stopService(new Intent(c, DlService.class));
            running = false;
            if (last.startsWith("تم") || last.startsWith("فشل")) {
              NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
                Notification.Builder b;
                if (Build.VERSION.SDK_INT >= 26) {
                    nm.createNotificationChannel(new NotificationChannel("dl", "التحميل", NotificationManager.IMPORTANCE_LOW));
                    b = new Notification.Builder(c, "dl");
                } else {
                    b = new Notification.Builder(c);
                }
                Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
                PendingIntent pi = PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                String t = last.length() > 90 ? last.substring(0, 90) : last;
                b.setSmallIcon(android.R.drawable.stat_sys_download_done)
                        .setContentTitle("نزّلها")
                        .setContentText(t)
                        .setAutoCancel(true)
                        .setContentIntent(pi);
                nm.notify(4403, b.build());
            }
        } catch (Throwable ignored) {
        }
    }
}
