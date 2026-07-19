package com.example.shanihostelapp;

import com.google.firebase.Timestamp;

public class Notice {
    private String title;
    private String message;
    private Timestamp postedAt;

    public Notice() {
        // Required for Firestore
    }

    public Notice(String title, String message, Timestamp postedAt) {
        this.title = title;
        this.message = message;
        this.postedAt = postedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getPostedAt() {
        return postedAt;
    }

    public void setPostedAt(Timestamp postedAt) {
        this.postedAt = postedAt;
    }
}