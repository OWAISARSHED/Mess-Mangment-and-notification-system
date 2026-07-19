package com.example.shanihostelapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WeeklyScheduleActivity extends AppCompatActivity {

    private RecyclerView rvWeeklyMenu;
    private WeeklyAdapter adapter;
    private List<DayMenu> dayMenuList;
    private FirebaseFirestore db;
    private final String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_schedule);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        rvWeeklyMenu = findViewById(R.id.rvWeeklyMenu);
        rvWeeklyMenu.setLayoutManager(new LinearLayoutManager(this));
        
        dayMenuList = new ArrayList<>();
        // Initialize list with empty objects to maintain order
        for (int i = 0; i < 7; i++) dayMenuList.add(new DayMenu("", "", "", ""));
        
        adapter = new WeeklyAdapter(dayMenuList);
        rvWeeklyMenu.setAdapter(adapter);

        loadWeeklyData();
    }

    private void loadWeeklyData() {
        for (int i = 0; i < days.length; i++) {
            final int index = i;
            String day = days[i];
            db.collection("weekly_menu").document(day).get().addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    Map<String, Object> breakfast = (Map<String, Object>) doc.get("breakfast");
                    Map<String, Object> lunch = (Map<String, Object>) doc.get("lunch");
                    Map<String, Object> dinner = (Map<String, Object>) doc.get("dinner");
                    
                    String bItems = breakfast != null ? (String) breakfast.get("items") : "N/A";
                    String lItems = lunch != null ? (String) lunch.get("items") : "N/A";
                    String dItems = dinner != null ? (String) dinner.get("items") : "N/A";
                    
                    dayMenuList.set(index, new DayMenu(day.substring(0,1).toUpperCase() + day.substring(1), bItems, lItems, dItems));
                    adapter.notifyDataSetChanged();
                } else {
                     dayMenuList.set(index, new DayMenu(day.substring(0,1).toUpperCase() + day.substring(1), "Not Set", "Not Set", "Not Set"));
                     adapter.notifyDataSetChanged();
                }
            });
        }
    }

    private static class DayMenu {
        String day, breakfast, lunch, dinner;
        DayMenu(String day, String b, String l, String d) {
            this.day = day; this.breakfast = b; this.lunch = l; this.dinner = d;
        }
    }

    private static class WeeklyAdapter extends RecyclerView.Adapter<WeeklyAdapter.VH> {
        List<DayMenu> list;
        WeeklyAdapter(List<DayMenu> list) { this.list = list; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_weekly_day, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            DayMenu m = list.get(pos);
            h.d.setText(m.day); 
            h.b.setText(m.breakfast); 
            h.l.setText(m.lunch); 
            h.d2.setText(m.dinner);
            
            // Alternate row background color like a real table
            if (pos % 2 == 0) h.itemView.setBackgroundColor(0xFFF9F9F9);
            else h.itemView.setBackgroundColor(0xFFFFFFFF);
        }
        @Override public int getItemCount() { return list.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView d, b, l, d2;
            VH(View v) { super(v); d = v.findViewById(R.id.tvDayName); b = v.findViewById(R.id.tvWeeklyBreakfast); l = v.findViewById(R.id.tvWeeklyLunch); d2 = v.findViewById(R.id.tvWeeklyDinner); }
        }
    }
}