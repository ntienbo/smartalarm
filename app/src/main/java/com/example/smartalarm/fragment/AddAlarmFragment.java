package com.example.smartalarm.fragment;

import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.android.material.textfield.TextInputEditText;
import com.example.smartalarm.R;
import com.example.smartalarm.database.AlarmDatabase;
import com.example.smartalarm.database.AlarmEntity;
import com.example.smartalarm.utils.AlarmUtils;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddAlarmFragment extends Fragment {

    private static final String TAG = "AddAlarmFragment";
    private TimePicker timePicker;
    private EditText etAlarmLabel;
    private CheckBox cbMonday, cbTuesday, cbWednesday, cbThursday, cbFriday, cbSaturday, cbSunday;
    private Spinner spinnerRingtone;
    private SeekBar seekbarVolume;
    private TextView tvVolumeValue;
    private Switch switchMathChallenge;
    private Button btnCancel, btnSave;

    private AlarmDatabase database;
    private ExecutorService executorService;
    private int editingAlarmId = -1;

    private List<String> ringtoneNames;
    private List<String> ringtoneUris;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = AlarmDatabase.getInstance(requireContext());
        executorService = Executors.newFixedThreadPool(2);

        if (getArguments() != null) {
            editingAlarmId = getArguments().getInt("alarm_id", -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_alarm, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRingtones();
        setupListeners();

        if (editingAlarmId != -1) {
            loadAlarmData();
        }
    }

    private void initViews(View view) {
        timePicker = view.findViewById(R.id.time_picker);
        etAlarmLabel = view.findViewById(R.id.et_alarm_label);
        cbMonday = view.findViewById(R.id.cb_monday);
        cbTuesday = view.findViewById(R.id.cb_tuesday);
        cbWednesday = view.findViewById(R.id.cb_wednesday);
        cbThursday = view.findViewById(R.id.cb_thursday);
        cbFriday = view.findViewById(R.id.cb_friday);
        cbSaturday = view.findViewById(R.id.cb_saturday);
        cbSunday = view.findViewById(R.id.cb_sunday);
        spinnerRingtone = view.findViewById(R.id.spinner_ringtone);
        seekbarVolume = view.findViewById(R.id.seekbar_volume);
        tvVolumeValue = view.findViewById(R.id.tv_volume_value);
        switchMathChallenge = view.findViewById(R.id.switch_math_challenge);
        btnCancel = view.findViewById(R.id.btn_cancel);
        btnSave = view.findViewById(R.id.btn_save);

        timePicker.setIs24HourView(true);
    }

    private void setupRingtones() {
        ringtoneNames = new ArrayList<>();
        ringtoneUris = new ArrayList<>();

        // Thêm các nhạc mặc định
        ringtoneNames.add("Mặc định");
        ringtoneUris.add("");

        ringtoneNames.add("Nhạc chuông 1");
        ringtoneUris.add("android.resource://" + requireContext().getPackageName() + "/" + R.raw.alarm_tone_1);

        ringtoneNames.add("Nhạc chuông 2");
        ringtoneUris.add("android.resource://" + requireContext().getPackageName() + "/" + R.raw.alarm_tone_2);



        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                ringtoneNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRingtone.setAdapter(adapter);
    }

    private void setupListeners() {
        seekbarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvVolumeValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCancel.setOnClickListener(v -> {
            Navigation.findNavController(v).navigateUp();
        });

        btnSave.setOnClickListener(v -> {
            saveAlarm();
        });
    }

    private void loadAlarmData() {
        executorService.execute(() -> {
            AlarmEntity alarm = database.alarmDao().getAlarmById(editingAlarmId);
            if (alarm != null) {
                requireActivity().runOnUiThread(() -> {
                    timePicker.setHour(alarm.getHour());
                    timePicker.setMinute(alarm.getMinute());
                    etAlarmLabel.setText(alarm.getLabel());
                    seekbarVolume.setProgress(alarm.getVolume());
                    switchMathChallenge.setChecked(alarm.isHasMathChallenge());

                    boolean[] repeatDays = parseRepeatDays(alarm.getRepeatDays());
                    if (repeatDays != null) {
                        cbSunday.setChecked(repeatDays[0]);
                        cbMonday.setChecked(repeatDays[1]);
                        cbTuesday.setChecked(repeatDays[2]);
                        cbWednesday.setChecked(repeatDays[3]);
                        cbThursday.setChecked(repeatDays[4]);
                        cbFriday.setChecked(repeatDays[5]);
                        cbSaturday.setChecked(repeatDays[6]);
                    }

                    // Set ringtone
                    String ringtoneUri = alarm.getRingtoneUri();
                    if (ringtoneUri != null) {
                        int position = ringtoneUris.indexOf(ringtoneUri);
                        if (position >= 0) {
                            spinnerRingtone.setSelection(position);
                        }
                    }
                });
            }
        });
    }

    private void saveAlarm() {
        String label = etAlarmLabel.getText().toString().trim();
        if (label.isEmpty()) {
            label = "Báo thức";
        }

        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        int volume = seekbarVolume.getProgress();
        boolean hasMathChallenge = switchMathChallenge.isChecked(); // Đảm bảo dòng này

        Log.d(TAG, "Saving alarm with math challenge: " + hasMathChallenge); // Thêm log

        int ringtonePosition = spinnerRingtone.getSelectedItemPosition();
        String selectedRingtoneUri = ringtoneUris.get(ringtonePosition);

        boolean[] repeatDays = {
                cbSunday.isChecked(),
                cbMonday.isChecked(),
                cbTuesday.isChecked(),
                cbWednesday.isChecked(),
                cbThursday.isChecked(),
                cbFriday.isChecked(),
                cbSaturday.isChecked()
        };

        String repeatDaysJson = convertRepeatDaysToJson(repeatDays);

        String finalLabel = label;
        boolean finalHasMathChallenge = hasMathChallenge; // Lưu vào final variable

        executorService.execute(() -> {
            if (editingAlarmId == -1) {
                AlarmEntity newAlarm = new AlarmEntity();
                newAlarm.setHour(hour);
                newAlarm.setMinute(minute);
                newAlarm.setLabel(finalLabel);
                newAlarm.setVolume(volume);
                newAlarm.setHasMathChallenge(finalHasMathChallenge); // Dùng final variable
                newAlarm.setRepeatDays(repeatDaysJson);
                newAlarm.setRingtoneUri(selectedRingtoneUri);
                newAlarm.setActive(true);

                long alarmId = database.alarmDao().insertAlarm(newAlarm);

                Log.d(TAG, "Alarm saved with ID: " + alarmId + ", hasMathChallenge: " + finalHasMathChallenge);

                AlarmUtils.setAlarm(requireContext(), (int) alarmId, hour, minute, repeatDays);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Đã tạo báo thức", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).navigateUp();
                });
            } else {
                AlarmEntity existingAlarm = database.alarmDao().getAlarmById(editingAlarmId);
                if (existingAlarm != null) {
                    existingAlarm.setHour(hour);
                    existingAlarm.setMinute(minute);
                    existingAlarm.setLabel(finalLabel);
                    existingAlarm.setVolume(volume);
                    existingAlarm.setHasMathChallenge(finalHasMathChallenge); // Dùng final variable
                    existingAlarm.setRepeatDays(repeatDaysJson);
                    existingAlarm.setRingtoneUri(selectedRingtoneUri);

                    database.alarmDao().updateAlarm(existingAlarm);

                    AlarmUtils.cancelAlarm(requireContext(), editingAlarmId);
                    if (existingAlarm.isActive()) {
                        AlarmUtils.setAlarm(requireContext(), editingAlarmId, hour, minute, repeatDays);
                    }

                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Đã cập nhật báo thức", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).navigateUp();
                    });
                }
            }
        });
    }


    private String convertRepeatDaysToJson(boolean[] repeatDays) {
        JSONArray jsonArray = new JSONArray();
        for (boolean day : repeatDays) {
            jsonArray.put(day);
        }
        return jsonArray.toString();
    }

    private boolean[] parseRepeatDays(String repeatDaysJson) {
        if (repeatDaysJson == null || repeatDaysJson.isEmpty()) {
            return null;
        }

        try {
            JSONArray jsonArray = new JSONArray(repeatDaysJson);
            boolean[] repeatDays = new boolean[7];
            for (int i = 0; i < Math.min(jsonArray.length(), 7); i++) {
                repeatDays[i] = jsonArray.getBoolean(i);
            }
            return repeatDays;
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
