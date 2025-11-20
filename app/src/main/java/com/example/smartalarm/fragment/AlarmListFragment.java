package com.example.smartalarm.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartalarm.R;
import com.example.smartalarm.adapter.AlarmAdapter;
import com.example.smartalarm.database.AlarmDatabase;
import com.example.smartalarm.database.AlarmEntity;
import com.example.smartalarm.model.AlarmModel;
import com.example.smartalarm.utils.AlarmUtils;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AlarmListFragment extends Fragment implements AlarmAdapter.OnAlarmActionListener {

    private RecyclerView rvAlarms;
    private TextView tvEmptyState;
    private AlarmAdapter alarmAdapter;
    private AlarmDatabase database;
    private ExecutorService executorService;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = AlarmDatabase.getInstance(requireContext());
        executorService = Executors.newFixedThreadPool(2);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alarm_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvAlarms = view.findViewById(R.id.rv_alarms);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);

        setupRecyclerView();
        observeAlarms();
    }

    private void setupRecyclerView() {
        alarmAdapter = new AlarmAdapter(this);
        rvAlarms.setLayoutManager(new LinearLayoutManager(getContext()));
        rvAlarms.setAdapter(alarmAdapter);
    }

    private void observeAlarms() {
        database.alarmDao().getAllAlarms().observe(getViewLifecycleOwner(), new Observer<List<AlarmEntity>>() {
            @Override
            public void onChanged(List<AlarmEntity> alarmEntities) {
                List<AlarmModel> alarmModels = convertToModels(alarmEntities);
                alarmAdapter.updateAlarms(alarmModels);

                if (alarmModels.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                    rvAlarms.setVisibility(View.GONE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                    rvAlarms.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private List<AlarmModel> convertToModels(List<AlarmEntity> entities) {
        List<AlarmModel> models = new ArrayList<>();
        for (AlarmEntity entity : entities) {
            AlarmModel model = new AlarmModel();
            model.setId(entity.getId());
            model.setHour(entity.getHour());
            model.setMinute(entity.getMinute());
            model.setLabel(entity.getLabel());
            model.setActive(entity.isActive());
            model.setRepeatDays(entity.getRepeatDays());
            model.setRingtoneUri(entity.getRingtoneUri());
            model.setVolume(entity.getVolume());
            model.setHasMathChallenge(entity.isHasMathChallenge());
            models.add(model);
        }
        return models;
    }

    @Override
    public void onAlarmToggle(AlarmModel alarm, boolean isActive) {
        executorService.execute(() -> {
            database.alarmDao().updateAlarmStatus(alarm.getId(), isActive);

            if (isActive) {
                // Đặt báo thức
                boolean[] repeatDays = parseRepeatDays(alarm.getRepeatDays());
                AlarmUtils.setAlarm(requireContext(), alarm.getId(), alarm.getHour(), alarm.getMinute(), repeatDays);
            } else {
                // Hủy báo thức
                AlarmUtils.cancelAlarm(requireContext(), alarm.getId());
            }
        });
    }

    @Override
    public void onAlarmEdit(AlarmModel alarm) {
        Bundle args = new Bundle();
        args.putInt("alarm_id", alarm.getId());
        Navigation.findNavController(requireView()).navigate(R.id.navigation_add_alarm, args);
    }

    @Override
    public void onAlarmDelete(AlarmModel alarm) {
        executorService.execute(() -> {
            // Hủy báo thức trước khi xóa
            AlarmUtils.cancelAlarm(requireContext(), alarm.getId());
            // Xóa khỏi database
            database.alarmDao().deleteAlarmById(alarm.getId());
        });
    }

    private boolean[] parseRepeatDays(String repeatDaysJson) {
        // TODO: Parse JSON string thành boolean array
        // Tạm thời return null (không lặp lại)
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
