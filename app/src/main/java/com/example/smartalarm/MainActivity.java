package com.example.smartalarm;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Navigation
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_main);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        // Setup FAB
        fab = findViewById(R.id.fab_add_alarm);
        fab.setOnClickListener(v -> {
            if (navController != null) {
                navController.navigate(R.id.navigation_add_alarm);
            }
        });

        // Lắng nghe thay đổi destination để ẩn/hiện FAB
        if (navController != null) {
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.navigation_add_alarm) {
                    // Ẩn FAB khi ở màn hình Add
                    fab.hide();
                } else {
                    // Hiện FAB ở các màn hình khác
                    fab.show();
                }
            });
        }
    }
}
