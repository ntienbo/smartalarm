package com.example.smartalarm.fragment;

import android.media.RingtoneManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartalarm.R;
import java.util.ArrayList;
import java.util.List;

public class RingtonesFragment extends Fragment {

    private RecyclerView rvRingtones;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ringtones, container, false);

        rvRingtones = view.findViewById(R.id.rv_ringtones);
        rvRingtones.setLayoutManager(new LinearLayoutManager(getContext()));

        // TODO: Implement ringtone list adapter
        setupRingtonesList();

        return view;
    }

    private void setupRingtonesList() {
        // Tạm thời để trống, có thể implement sau
        // Sẽ hiển thị danh sách các file nhạc trong thư mục res/raw
    }
}
