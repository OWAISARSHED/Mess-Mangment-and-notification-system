# SBH Menu Update - Hostel Mess & Notification System

A professional, real-time Android application designed to digitize hostel management. While originally developed for **Shani Boys Hostel**, this is a versatile system that can be adapted for any hostel or educational institution's mess and notice board management.

## 🚀 Key Features

### 👨‍🎓 Student Dashboard
*   **Today's Menu:** Instant view of Breakfast, Lunch, and Dinner.
*   **Full Weekly Schedule:** Access a complete 7-day menu table (Monday to Sunday).
*   **Real-time Notifications:** Receive "Heads-up" alerts whenever the Warden posts a new notice or updates the food menu.
*   **Room & Seat Availability:** Check the current status of hostel capacity in real-time.
*   **WhatsApp Integration:** Direct one-click button to contact the Warden for inquiries.
*   **Dual Themes:** Support for **Light Mode** and **Dark Mode** with an easy toggle switch.

### 👮 Warden (Admin) Dashboard
*   **Secure Access:** Protected by Firebase Authentication.
*   **Easy Menu Management:** Update items and timings for any specific day.
*   **Magic Setup Button:** Instantly populate the entire week's menu from a predefined template.
*   **Notice Management:** Post announcements that automatically expire after 24 hours.
*   **Capacity Control:** Real-time updates for total rooms, available seats, and contact information.
*   **Persistent Session:** Automatic login preservation for 30 days.

## 🛠 Tech Stack
*   **Language:** Java (Pure Android)
*   **Database:** Google Firebase Cloud Firestore (Real-time NoSQL)
*   **Auth:** Firebase Authentication
*   **UI/UX:** Material Design, CardViews, Grid Layouts, and Custom Icons.

## 📸 Project Architecture
The app follows a **Serverless Architecture**. All data is synced instantly using Firebase snapshot listeners, meaning students never have to manually refresh the page to see the latest updates.

## ⚙️ Installation & Setup
1.  **Clone the Repo:**
    ```bash
    git clone https://github.com/OWAISARSHED/Mess-Mangment-and-notification-system.git
    ```
2.  **Firebase Configuration:**
    *   Create a new project on [Firebase Console](https://console.firebase.google.com/).
    *   Enable **Authentication** (Email/Password) and **Cloud Firestore**.
    *   Register your Android app with the package name `com.example.shanihostelapp`.
    *   Download the `google-services.json` and place it in the `app/` folder.
3.  **Firestore Collections:**
    *   Create a collection `weekly_menu` with documents for each day.
    *   Create a collection `notices` for announcements.
    *   Create a collection `hostel_info` with a document `status` for room counts.
4.  **Admin Access:**
    *   Create a user in Firebase Auth.
    *   In the source code, update the admin email check to match your desired administrator email to grant access to the Admin Dashboard.

## 📄 Project Report
A detailed project report for university submission (MAD Course) is included in the documentation folder.

---
**Developed for academic purposes in the Mobile Application Development course by Sir Saad Ilyas.**
