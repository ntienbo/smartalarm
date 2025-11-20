package com.example.smartalarm.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartalarm.R;
import com.example.smartalarm.model.AlarmModel;

import java.util.ArrayList;
import java.util.List;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder> {

    private List<AlarmModel> alarmList = new ArrayList<>();
    private OnAlarmActionListener listener;

    public interface OnAlarmActionListener {
        void onAlarmToggle(AlarmModel alarm, boolean isActive);
        void onAlarmEdit(AlarmModel alarm);
        void onAlarmDelete(AlarmModel alarm);
    }

    public AlarmAdapter(OnAlarmActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alarm, parent, false);
        return new AlarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmViewHolder holder, int position) {
        AlarmModel alarm = alarmList.get(position);
        holder.bind(alarm);
    }

    @Override
    public int getItemCount() {
        return alarmList.size();
    }

    public void updateAlarms(List<AlarmModel> newAlarms) {
        this.alarmList.clear();
        this.alarmList.addAll(newAlarms);
        notifyDataSetChanged();
    }

    class AlarmViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;
        TextView tvLabel;
        TextView tvRepeat;
        Switch switchActive;
        View btnEdit;
        View btnDelete;

        public AlarmViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_alarm_time);
            tvLabel = itemView.findViewById(R.id.tv_alarm_label);
            tvRepeat = itemView.findViewById(R.id.tv_alarm_repeat);
            switchActive = itemView.findViewById(R.id.switch_alarm_active);
            btnEdit = itemView.findViewById(R.id.btn_edit_alarm);
            btnDelete = itemView.findViewById(R.id.btn_delete_alarm);
        }

        public void bind(AlarmModel alarm) {
            tvTime.setText(alarm.getTimeString());
            tvLabel.setText(alarm.getLabel());
            tvRepeat.setText(getRepeatText(alarm.getRepeatDays()));
            switchActive.setChecked(alarm.isActive());

            switchActive.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onAlarmToggle(alarm, isChecked);
                }
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAlarmEdit(alarm);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAlarmDelete(alarm);
                }
            });
        }

        private String getRepeatText(String repeatDays) {
            if (repeatDays == null || repeatDays.isEmpty()) {
                return "Một lần";
            }
            // TODO: Parse JSON và hiển thị các ngày lặp
            return "Hàng ngày";
        }
    }
}

