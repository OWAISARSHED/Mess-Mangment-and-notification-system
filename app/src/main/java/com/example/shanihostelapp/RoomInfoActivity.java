package com.example.shanihostelapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class RoomInfoActivity extends AppCompatActivity {

    private TextView tvTotalRooms, tvAvailableSeats;
    private Button btnBack, btnWhatsApp;
    private FirebaseFirestore db;
    private String wardenWhatsApp = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_info);

        db = FirebaseFirestore.getInstance();
        tvTotalRooms = findViewById(R.id.tvTotalRooms);
        tvAvailableSeats = findViewById(R.id.tvAvailableSeats);
        btnBack = findViewById(R.id.btnBack);
        btnWhatsApp = findViewById(R.id.btnWhatsApp);

        btnBack.setOnClickListener(v -> finish());

        btnWhatsApp.setOnClickListener(v -> {
            if (wardenWhatsApp != null && !wardenWhatsApp.isEmpty()) {
                try {
                    String url = "https://api.whatsapp.com/send?phone=" + wardenWhatsApp;
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setData(Uri.parse(url));
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Warden WhatsApp not set", Toast.LENGTH_SHORT).show();
            }
        });

        loadRoomStatus();
    }

    private void loadRoomStatus() {
        db.collection("hostel_info").document("status")
            .addSnapshotListener((snapshot, e) -> {
                if (e != null) {
                    Toast.makeText(RoomInfoActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (snapshot != null && snapshot.exists()) {
                    String total = snapshot.getString("totalRooms");
                    String available = snapshot.getString("availableSeats");
                    wardenWhatsApp = snapshot.getString("whatsapp");
                    
                    tvTotalRooms.setText(total != null ? total : "0");
                    tvAvailableSeats.setText(available != null ? available : "0");
                }
            });
    }
}