package com.example.appsuckhoe.receiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.appsuckhoe.R;

public class SleepReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Tạo thông báo khi đến giờ đi ngủ
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        "sleepReminderChannel",
                        "Sleep Reminder",
                        NotificationManager.IMPORTANCE_HIGH
                );
                notificationManager.createNotificationChannel(channel);
            }

            Notification notification = new NotificationCompat.Builder(context, "sleepReminderChannel")
                    .setContentTitle("Đến giờ đi ngủ")
                    .setContentText("Đây là thông báo nhắc nhở đi ngủ đúng giờ.")
                    .setSmallIcon(R.drawable.ic_launcher_foreground) // Thử icon mặc định để test trước
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .build();

            notificationManager.notify(1, notification);
        }
    }

}


