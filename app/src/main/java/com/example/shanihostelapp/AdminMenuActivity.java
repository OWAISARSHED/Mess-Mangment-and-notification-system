package com.example.shanihostelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AdminMenuActivity extends AppCompatActivity {

    private EditText etBreakfastItems, etBreakfastTiming;
    private EditText etLunchItems, etLunchTiming;
    private EditText etDinnerItems, etDinnerTiming;
    private EditText etTotalRooms, etAvailableSeats, etWardenWhatsApp;
    private Spinner spDaySelector;
    private Button btnSaveMenu, btnGoToNotices, btnSetDefaultMenu;
    private ImageButton btnAdminLogout;
    private FirebaseFirestore db;
    private final String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};
    
    // Table TextViews
    private TextView[][] tableCells = new TextView[7][3]; // 7 days, 3 meals

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_menu);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !"warden@shani.com".equals(user.getEmail())) {
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        // Initialize Form
        spDaySelector = findViewById(R.id.spDaySelector);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDaySelector.setAdapter(adapter);

        etBreakfastItems = findViewById(R.id.etBreakfastItems);
        etBreakfastTiming = findViewById(R.id.etBreakfastTiming);
        etLunchItems = findViewById(R.id.etLunchItems);
        etLunchTiming = findViewById(R.id.etLunchTiming);
        etDinnerItems = findViewById(R.id.etDinnerItems);
        etDinnerTiming = findViewById(R.id.etDinnerTiming);
        etTotalRooms = findViewById(R.id.etTotalRooms);
        etAvailableSeats = findViewById(R.id.etAvailableSeats);
        etWardenWhatsApp = findViewById(R.id.etWardenWhatsApp);
        btnSaveMenu = findViewById(R.id.btnSaveMenu);
        btnGoToNotices = findViewById(R.id.btnGoToNotices);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);
        btnSetDefaultMenu = findViewById(R.id.btnSetDefaultMenu);

        // Initialize Table Cells
        initTableCells();

        // Load Data
        loadWeeklyData();
        loadHostelStatus();

        btnSaveMenu.setOnClickListener(v -> saveMenu());
        btnGoToNotices.setOnClickListener(v -> startActivity(new Intent(AdminMenuActivity.this, AdminNoticeActivity.class)));
        btnAdminLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            getSharedPreferences("SBH_Prefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(AdminMenuActivity.this, LoginActivity.class));
            finish();
        });

        btnSetDefaultMenu.setOnClickListener(v -> setupImageMenu());
    }

    private void loadHostelStatus() {
        db.collection("hostel_info").document("status").get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                etTotalRooms.setText(doc.getString("totalRooms"));
                etAvailableSeats.setText(doc.getString("availableSeats"));
                etWardenWhatsApp.setText(doc.getString("whatsapp"));
            }
        });
    }

    private void initTableCells() {
        tableCells[0][0] = findViewById(R.id.tvMonB); tableCells[0][1] = findViewById(R.id.tvMonL); tableCells[0][2] = findViewById(R.id.tvMonD);
        tableCells[1][0] = findViewById(R.id.tvTueB); tableCells[1][1] = findViewById(R.id.tvTueL); tableCells[1][2] = findViewById(R.id.tvTueD);
        tableCells[2][0] = findViewById(R.id.tvWedB); tableCells[2][1] = findViewById(R.id.tvWedL); tableCells[2][2] = findViewById(R.id.tvWedD);
        tableCells[3][0] = findViewById(R.id.tvThuB); tableCells[3][1] = findViewById(R.id.tvThuL); tableCells[3][2] = findViewById(R.id.tvThuD);
        tableCells[4][0] = findViewById(R.id.tvFriB); tableCells[4][1] = findViewById(R.id.tvFriL); tableCells[4][2] = findViewById(R.id.tvFriD);
        tableCells[5][0] = findViewById(R.id.tvSatB); tableCells[5][1] = findViewById(R.id.tvSatL); tableCells[5][2] = findViewById(R.id.tvSatD);
        tableCells[6][0] = findViewById(R.id.tvSunB); tableCells[6][1] = findViewById(R.id.tvSunL); tableCells[6][2] = findViewById(R.id.tvSunD);
    }

    private void loadWeeklyData() {
        for (int i = 0; i < days.length; i++) {
            final int index = i;
            db.collection("weekly_menu").document(days[i]).addSnapshotListener((doc, e) -> {
                if (doc != null && doc.exists()) {
                    Map<String, Object> b = (Map<String, Object>) doc.get("breakfast");
                    Map<String, Object> l = (Map<String, Object>) doc.get("lunch");
                    Map<String, Object> d = (Map<String, Object>) doc.get("dinner");
                    
                    if (tableCells[index][0] != null) tableCells[index][0].setText(b != null ? (String) b.get("items") : "-");
                    if (tableCells[index][1] != null) tableCells[index][1].setText(l != null ? (String) l.get("items") : "-");
                    if (tableCells[index][2] != null) tableCells[index][2].setText(d != null ? (String) d.get("items") : "-");
                }
            });
        }
    }

    private void saveMenu() {
        String selectedDay = spDaySelector.getSelectedItem().toString();
        
        Map<String, Object> menuData = new HashMap<>();
        
        Map<String, Object> breakfast = new HashMap<>();
        breakfast.put("items", etBreakfastItems.getText().toString());
        breakfast.put("timing", etBreakfastTiming.getText().toString());
        
        Map<String, Object> lunch = new HashMap<>();
        lunch.put("items", etLunchItems.getText().toString());
        lunch.put("timing", etLunchTiming.getText().toString());
        
        Map<String, Object> dinner = new HashMap<>();
        dinner.put("items", etDinnerItems.getText().toString());
        dinner.put("timing", etDinnerTiming.getText().toString());

        menuData.put("breakfast", breakfast);
        menuData.put("lunch", lunch);
        menuData.put("dinner", dinner);
        menuData.put("updatedAt", Timestamp.now());

        db.collection("weekly_menu").document(selectedDay).set(menuData)
            .addOnSuccessListener(aVoid -> Toast.makeText(AdminMenuActivity.this, selectedDay + " menu updated!", Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(AdminMenuActivity.this, "Error updating menu", Toast.LENGTH_SHORT).show());

        // Save Hostel Status
        Map<String, Object> statusData = new HashMap<>();
        statusData.put("totalRooms", etTotalRooms.getText().toString());
        statusData.put("availableSeats", etAvailableSeats.getText().toString());
        statusData.put("whatsapp", etWardenWhatsApp.getText().toString());
        db.collection("hostel_info").document("status").set(statusData);
    }

    private void setupImageMenu() {
        // Updated data exactly as per your image
        String[][] fullMenu = {
            {"monday", "آلو بھجیا + پراٹھا + چائے", "دال ماش + چٹنی + روٹی", "چکن بریانی / کابلی پلاؤ + رائتہ"},
            {"tuesday", "انڈہ بھرجی + پراٹھا + چائے", "اسٹوڈنٹ آلو بریانی", "بیف آلو قیمہ / چکن آلو قیمہ + روٹی"},
            {"wednesday", "لاہوری چنے + پراٹھا + چائے", "موسمی سبزی + روٹی", "چکن قورمہ + روٹی + کھیر / کسٹرڈ"},
            {"thursday", "مصالحہ آملیٹ OR گرین آملیٹ + پراٹھا + چائے", "چکن دال چنا + روٹی", "چکن پلاؤ + شامی کباب + زردہ"},
            {"friday", "آلو اچاری + پراٹھا + چائے", "دال چاول + سلاد", "بیف سیخ کباب مصالحہ + روٹی + گرین ٹی"},
            {"saturday", "انڈہ فرائی + پراٹھا + چائے", "لوبیا + روٹی + چٹنی", "مکس سبزی + روٹی + گرین ٹی"},
            {"sunday", "چکن چنا + نان + حلوہ + چائے", "Special Brunch", "بیف حلیم + کلچہ"}
        };

        String bTime = "07:00 AM to 09:00 AM";
        String lTime = "02:00 PM to 04:15 PM";
        String dTime = "07:30 PM to 09:30 PM";

        for (String[] dayData : fullMenu) {
            String dayId = dayData[0]; // This is "monday", "tuesday", etc.
            
            Map<String, Object> menuData = new HashMap<>();
            
            Map<String, Object> b = new HashMap<>();
            b.put("items", dayData[1]);
            b.put("timing", dayId.equals("sunday") ? "10:00 AM to 02:00 PM" : bTime);
            
            Map<String, Object> l = new HashMap<>();
            l.put("items", dayData[2]);
            l.put("timing", dayId.equals("sunday") ? "Included in Brunch" : lTime);
            
            Map<String, Object> d = new HashMap<>();
            d.put("items", dayData[3]);
            d.put("timing", dTime);

            menuData.put("breakfast", b);
            menuData.put("lunch", l);
            menuData.put("dinner", d);
            menuData.put("updatedAt", Timestamp.now());

            // Write to Firestore with success listener for Monday
            db.collection("weekly_menu").document(dayId).set(menuData)
                .addOnSuccessListener(aVoid -> {
                    if (dayId.equals("monday")) {
                        Toast.makeText(AdminMenuActivity.this, "Monday Menu Saved!", Toast.LENGTH_SHORT).show();
                    }
                });
        }
        Toast.makeText(this, "Full Week Menu Processing...", Toast.LENGTH_SHORT).show();
    }
}