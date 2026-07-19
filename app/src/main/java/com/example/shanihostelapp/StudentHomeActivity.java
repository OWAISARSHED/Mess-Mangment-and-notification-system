package com.example.shanihostelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.Query;

public class StudentHomeActivity extends AppCompatActivity {

    private TextView tvBreakfastItems, tvBreakfastTiming;
    private TextView tvLunchItems, tvLunchTiming;
    private TextView tvDinnerItems, tvDinnerTiming;
    private TextView tvTodayHeader;
    private Button btnViewNotices, btnViewFullMenu, btnAdminLogin, btnRoomInfo;
    private android.widget.Switch themeSwitch;
    private android.view.View mainLayout, mainScrollView;
    private FirebaseFirestore db;
    private static final String CHANNEL_ID = "sbh_notifications";
    private boolean isFirstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        createNotificationChannel();
        db = FirebaseFirestore.getInstance();
        
        tvTodayHeader = findViewById(R.id.tvTodayHeader);
        tvBreakfastItems = findViewById(R.id.tvBreakfastItems);
        tvBreakfastTiming = findViewById(R.id.tvBreakfastTiming);
        tvLunchItems = findViewById(R.id.tvLunchItems);
        tvLunchTiming = findViewById(R.id.tvLunchTiming);
        tvDinnerItems = findViewById(R.id.tvDinnerItems);
        tvDinnerTiming = findViewById(R.id.tvDinnerTiming);
        btnViewNotices = findViewById(R.id.btnViewNotices);
        btnViewFullMenu = findViewById(R.id.btnViewFullMenu);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);
        btnRoomInfo = findViewById(R.id.btnRoomInfo);
        
        themeSwitch = findViewById(R.id.themeSwitch);
        mainLayout = findViewById(R.id.mainLayout);
        mainScrollView = findViewById(R.id.mainScrollView);

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                mainLayout.setBackgroundColor(0xFF1A1A1A);
                mainScrollView.setBackgroundColor(0xFF1A1A1A);
                tvTodayHeader.setTextColor(0xFFEEEEEE);
                themeSwitch.setTextColor(0xFFEEEEEE);
                // Set buttons to a professional Teal for dark mode
                btnAdminLogin.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF26A69A));
                btnViewFullMenu.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF26A69A));
                btnRoomInfo.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF26A69A));
                btnViewNotices.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF26A69A));
            } else {
                mainLayout.setBackgroundColor(0xFFF5F5F5);
                mainScrollView.setBackgroundColor(0xFFF5F5F5);
                tvTodayHeader.setTextColor(0xFFD32F2F);
                themeSwitch.setTextColor(0xFF212121);
                // Deep Teal for light mode
                btnAdminLogin.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF00796B));
                btnViewFullMenu.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF00796B));
                btnRoomInfo.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF00796B));
                btnViewNotices.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF00796B));
            }
        });

        loadTodayMenu();
        setupNotificationListeners();

        btnViewNotices.setOnClickListener(v -> {
            startActivity(new Intent(StudentHomeActivity.this, NoticeActivity.class));
        });

        btnViewFullMenu.setOnClickListener(v -> {
            startActivity(new Intent(StudentHomeActivity.this, WeeklyScheduleActivity.class));
        });

        btnAdminLogin.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && "warden@shani.com".equals(user.getEmail())) {
                startActivity(new Intent(StudentHomeActivity.this, AdminMenuActivity.class));
            } else {
                startActivity(new Intent(StudentHomeActivity.this, LoginActivity.class));
            }
        });

        btnRoomInfo.setOnClickListener(v -> {
            startActivity(new Intent(StudentHomeActivity.this, RoomInfoActivity.class));
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Hostel Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for Menu and Notices");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void setupNotificationListeners() {
        // Listen for new notices
        db.collection("notices")
            .orderBy("postedAt", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener((value, error) -> {
                if (value != null && !value.isEmpty()) {
                    if (isFirstLoad) {
                        isFirstLoad = false;
                        return;
                    }
                    for (DocumentChange dc : value.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            String title = dc.getDocument().getString("title");
                            showNotification("New Notice Posted!", title);
                        }
                    }
                }
            });
        
        // Listen for menu updates
        String currentDay = new SimpleDateFormat("EEEE", Locale.ENGLISH).format(new Date()).toLowerCase();
        db.collection("weekly_menu").document(currentDay)
            .addSnapshotListener((snapshot, e) -> {
                if (snapshot != null && snapshot.exists() && !isFirstLoad) {
                    showNotification("Menu Updated!", "Today's menu has been updated by Warden.");
                }
            });
    }

    private void showNotification(String title, String message) {
        Intent intent = new Intent(this, StudentHomeActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void loadTodayMenu() {
        // Get current day name (e.g., "monday")
        String currentDay = new SimpleDateFormat("EEEE", Locale.ENGLISH).format(new Date()).toLowerCase();
        
        String dayDisplay = currentDay.substring(0, 1).toUpperCase() + currentDay.substring(1);
        if (tvTodayHeader != null) {
            tvTodayHeader.setText("Today's Menu (" + dayDisplay + ")");
        }

        db.collection("weekly_menu").document(currentDay)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(StudentHomeActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshot != null && snapshot.exists()) {
                        Map<String, Object> breakfast = (Map<String, Object>) snapshot.get("breakfast");
                        Map<String, Object> lunch = (Map<String, Object>) snapshot.get("lunch");
                        Map<String, Object> dinner = (Map<String, Object>) snapshot.get("dinner");

                        if (breakfast != null) {
                            tvBreakfastItems.setText(String.valueOf(breakfast.get("items")));
                            tvBreakfastTiming.setText(String.valueOf(breakfast.get("timing")));
                        }
                        if (lunch != null) {
                            tvLunchItems.setText(String.valueOf(lunch.get("items")));
                            tvLunchTiming.setText(String.valueOf(lunch.get("timing")));
                        }
                        if (dinner != null) {
                            tvDinnerItems.setText(String.valueOf(dinner.get("items")));
                            tvDinnerTiming.setText(String.valueOf(dinner.get("timing")));
                        }
                    } else {
                        tvBreakfastItems.setText("No menu set");
                        tvLunchItems.setText("No menu set");
                        tvDinnerItems.setText("No menu set");
                    }
                });
    }
}