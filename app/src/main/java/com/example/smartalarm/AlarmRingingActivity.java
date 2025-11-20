package com.example.smartalarm;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.example.smartalarm.database.AlarmDatabase;
import com.example.smartalarm.database.AlarmEntity;
import com.example.smartalarm.fragment.MathGameFragment;
import com.example.smartalarm.service.AlarmService;
import com.example.smartalarm.utils.AlarmUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AlarmRingingActivity extends AppCompatActivity {

    private static final String TAG = "AlarmRingingActivity";
    private TextView tvAlarmTime;
    private TextView tvAlarmLabel;
    private Button btnSnooze;
    private Button btnDismiss;

    private int alarmId;
    private AlarmEntity currentAlarm;
    private AlarmDatabase database;
    private ExecutorService executorService;
    private boolean isAlarmLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupWindow();
        setContentView(R.layout.activity_alarm_ringing);

        database = AlarmDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();

        alarmId = getIntent().getIntExtra("alarm_id", -1);
        Log.d(TAG, "Alarm ID: " + alarmId);

        initViews();
        loadAlarmData();
    }

    private void setupWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            keyguardManager.requestDismissKeyguard(this, null);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    private void initViews() {
        tvAlarmTime = findViewById(R.id.tv_alarm_time);
        tvAlarmLabel = findViewById(R.id.tv_alarm_label);
        btnSnooze = findViewById(R.id.btn_snooze);
        btnDismiss = findViewById(R.id.btn_dismiss);
    }

    private void loadAlarmData() {
        executorService.execute(() -> {
            currentAlarm = database.alarmDao().getAlarmById(alarmId);

            runOnUiThread(() -> {
                if (currentAlarm != null) {
                    String timeString = String.format(Locale.getDefault(), "%02d:%02d",
                            currentAlarm.getHour(), currentAlarm.getMinute());
                    tvAlarmTime.setText(timeString);
                    tvAlarmLabel.setText(currentAlarm.getLabel());

                    isAlarmLoaded = true;
                    Log.d(TAG, "Alarm loaded. Has math challenge: " + currentAlarm.isHasMathChallenge());

                    // Setup listeners sau khi load xong data
                    setupListeners();
                } else {
                    Log.e(TAG, "Alarm not found!");
                    // Setup listeners anyway để có thể tắt báo thức
                    setupListeners();
                }
            });
        });
    }

    private void setupListeners() {
        btnSnooze.setOnClickListener(v -> {
            snoozeAlarm();
        });

        btnDismiss.setOnClickListener(v -> {
            if (currentAlarm != null && currentAlarm.isHasMathChallenge()) {
                Log.d(TAG, "Showing math game");
                showMathGame();
            } else {
                Log.d(TAG, "Dismissing alarm without math game");
                dismissAlarm();
            }
        });
    }

    private void snoozeAlarm() {
        stopAlarmService();

        // Đặt báo thức sau 5 phút
        AlarmUtils.setAlarm(this, alarmId + 10000,
                getCurrentHour() + (getCurrentMinute() + 5) / 60,
                (getCurrentMinute() + 5) % 60,
                null);

        finish();
    }

    private void dismissAlarm() {
        stopAlarmService();
        finish();
    }

    private void showMathGame() {
        // Ẩn toàn bộ layout hiện tại
        setContentView(R.layout.fragment_math_game);

        // Thêm MathGameFragment
        MathGameFragment mathGameFragment = new MathGameFragment();
        mathGameFragment.setOnGameCompleteListener(new MathGameFragment.OnGameCompleteListener() {
            @Override
            public void onGameComplete() {
                Log.d(TAG, "Math game completed");
                dismissAlarm();
            }
        });

        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(android.R.id.content, mathGameFragment);
        transaction.commit();
    }

    private void stopAlarmService() {
        Intent serviceIntent = new Intent(this, AlarmService.class);
        stopService(serviceIntent);
    }

    private int getCurrentHour() {
        return Integer.parseInt(new SimpleDateFormat("HH", Locale.getDefault()).format(new Date()));
    }

    private int getCurrentMinute() {
        return Integer.parseInt(new SimpleDateFormat("mm", Locale.getDefault()).format(new Date()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    @Override
    public void onBackPressed() {
        // Không cho phép back khi báo thức đang kêu
    }
}
