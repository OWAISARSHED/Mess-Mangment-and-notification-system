package com.example.shanihostelapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class NoticeActivity extends AppCompatActivity {

    private RecyclerView rvNotices;
    private NoticeAdapter adapter;
    private List<Notice> noticeList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        db = FirebaseFirestore.getInstance();
        rvNotices = findViewById(R.id.rvNotices);
        rvNotices.setLayoutManager(new LinearLayoutManager(this));

        noticeList = new ArrayList<>();
        adapter = new NoticeAdapter(noticeList);
        rvNotices.setAdapter(adapter);

        fetchNotices();
    }

    private void fetchNotices() {
        db.collection("notices")
                .whereGreaterThan("expiresAt", Timestamp.now())
                .orderBy("expiresAt") // Sorting by expiresAt because whereGreaterThan requires it or orderBy on same field
                .orderBy("postedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(NoticeActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        noticeList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Notice notice = doc.toObject(Notice.class);
                            noticeList.add(notice);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}