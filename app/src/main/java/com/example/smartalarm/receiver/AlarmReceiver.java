package com.example.smartalarm.receiver;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.smartalarm.AlarmRingingActivity;
import com.example.smartalarm.service.AlarmService;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Khởi động lại các báo thức sau khi reboot
            restoreAlarms(context);
        } else {
            // Báo thức đã đến
            int alarmId = intent.getIntExtra("alarm_id", -1);

            // Khởi động activity báo thức
            Intent alarmIntent = new Intent(context, AlarmRingingActivity.class);
            alarmIntent.putExtra("alarm_id", alarmId);
            alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(alarmIntent);

            // Khởi động service để phát nhạc
            Intent serviceIntent = new Intent(context, AlarmService.class);
            serviceIntent.putExtra("alarm_id", alarmId);
            context.startForegroundService(serviceIntent);
        }
    }

    private void restoreAlarms(Context context) {
        // TODO: Restore all active alarms from database
        // This would be implemented to restore alarms after device reboot
    }
}
