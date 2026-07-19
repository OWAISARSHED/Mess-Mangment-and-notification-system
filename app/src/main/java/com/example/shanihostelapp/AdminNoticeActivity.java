package com.example.shanihostelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class AdminNoticeActivity extends AppCompatActivity {

    private EditText etNoticeTitle, etNoticeMessage;
    private Button btnPostNotice;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_notice);

        db = FirebaseFirestore.getInstance();

        etNoticeTitle = findViewById(R.id.etNoticeTitle);
        etNoticeMessage = findViewById(R.id.etNoticeMessage);
        btnPostNotice = findViewById(R.id.btnPostNotice);

        btnPostNotice.setOnClickListener(v -> postNotice());
    }

    private void postNotice() {
        String title = etNoticeTitle.getText().toString().trim();
        String message = etNoticeMessage.getText().toString().trim();

        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Timestamp now = Timestamp.now();
        Date expireDate = new Date(now.toDate().getTime() + 86400000L); // +24 hours
        Timestamp expiresAt = new Timestamp(expireDate);

        Map<String, Object> notice = new HashMap<>();
        notice.put("title", title);
        notice.put("message", message);
        notice.put("postedAt", now);
        notice.put("expiresAt", expiresAt);

        db.collection("notices").add(notice)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AdminNoticeActivity.this, "Notice posted!", Toast.LENGTH_SHORT).show();
                    etNoticeTitle.setText("");
                    etNoticeMessage.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminNoticeActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}