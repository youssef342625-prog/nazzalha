package com.nazzalha.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public class UpdateJob extends JobService {
    @Override
    public boolean onStartJob(final JobParameters params) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    String[] r = UpdateGate.latest();
                    if (r != null) {
                        int remote = Integer.parseInt(r[1]);
                        SharedPreferences sp = getSharedPreferences("upd", Context.MODE_PRIVATE);
                        if (remote > UpdateGate.localCode(UpdateJob.this) && sp.getInt("notified", 0) < remote) {
                            notifyUpdate(r[0]);
                            sp.edit().putInt("notified", remote).apply();
                        }
                    }
                } catch (Throwable ignored) {
                }
                jobFinished(params, false);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }

    private void notifyUpdate(String name) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent i = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent pi = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("updates", "التحديثات", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(this, "updates");
        } else {
            b = new Notification.Builder(this);
        }
        b.setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("نزّلها: في تحديث جديد")
                .setContentText("النسخة v" + name + " جاهزة. افتح التطبيق وحدّث.")
                .setContentIntent(pi)
                .setAutoCancel(true);
        nm.notify(4401, b.build());
    }
}
