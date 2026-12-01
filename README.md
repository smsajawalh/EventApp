# 🎪 EventApp — Simple Event Management Android App

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android)](https://developer.android.com/)
[![Server](https://img.shields.io/badge/Local%20Server-Python-3776AB?style=flat&logo=python)](https://www.python.org/)
[![Database](https://img.shields.io/badge/Database-MySQL-4479A1?style=flat&logo=mysql)](https://www.mysql.com/)
[![Purpose](https://img.shields.io/badge/Purpose-Educational-orange?style=flat)](#)

**EventApp** is a beginner-friendly Android mobile application for planning and organizing events. You can use it to manage events, to-do lists, money contributions, event supplies, and photos or videos all in one place.

> **🎓 Educational Purpose:** This project was built strictly for **educational and learning purposes**. It is designed to help students understand how a mobile app on a phone communicates with a local server and a database hosted on a personal laptop over a home Wi-Fi network.

---

## 🌟 What You Can Do With EventApp

### 1. 🔐 Easy Sign Up & Login
* Create your own account with your name, email, and password.
* Stay logged in automatically so you do not have to enter your password every time you open the app.

### 2. 🗂️ Simple Side Menu
* Swipe from the left or tap the menu icon to move easily between 7 main screens:
  1. 🎪 **Events** — View and manage all your upcoming events.
  2. 📋 **Tasks** — Keep track of things you need to do.
  3. 💰 **Contributions** — Record money received for an event.
  4. 📦 **Resources** — Track supplies and equipment needed.
  5. 📸 **Media** — Upload event photos and videos from your phone.
  6. 📜 **Activities** — See a history of everything you have done in the app.
  7. ⚙️ **Settings** — Update your profile, test your Wi-Fi connection, or switch themes.

### 3. 🎪 Event Dashboard
* See all your events displayed on clean, easy-to-read cards with the event title, date, time, and category.
* Create, edit, or delete events anytime.
* Pick dates and times using simple pop-up calendars and clocks—no manual typing needed.
* Choose from helpful event categories like **Wedding, Birthday, Meeting, Conference, Concert, Party,** or **Custom**.

### 4. 📋 Task Checklist
* Pick any event to view and manage its specific to-do list.
* Track progress with clear labels: **To Do**, **In Progress**, and **Done**.
* Mark tasks as completed with a single tap, or edit and delete them anytime.

### 5. 💰 Money & Contributions Tracker
* Keep a clean record of who contributed money toward an event.
* Record payments from registered app users or type in the name of an outside guest manually.
* Supports **PKR** (and other currencies) and lets you mark each payment as **Verified** or **Unverified** with one tap.

### 6. 📦 Supplies & Equipment List
* List physical items needed for your event, such as chairs, tables, microphones, or tents.
* Add quantities and units (for example: `20 pcs` or `5 sets`).
* Switch any item between **Needed** and **Provided** as arrangements are confirmed.

### 7. 📸 Photo & Video Uploads
* Choose photos and videos directly from your phone's gallery and upload them to your laptop server.
* View your uploaded event photos and video previews right inside the app.

### 8. 📜 Activity History
* Automatically saves a timeline of your recent actions (such as logging in, creating an event, or updating a task) along with the date and time.
* Clear your activity log whenever you want a fresh start.

### 9. ⚙️ Profile & App Settings
* View and edit your personal details (name, phone number, and address) in one place.
* Test whether your phone is properly connected to your laptop server with a single tap.
* Switch between **Light Mode** and **Dark Mode**, or log out safely.

---

## 🧩 How the Project Works

Instead of relying on expensive cloud hosting, EventApp runs smoothly on your own laptop over your local Wi-Fi:

1. **The Android App (Your Phone):** The mobile screens where you create events, check off tasks, and upload photos.
2. **The Local Server (Your Laptop):** A lightweight Python program running on your laptop that listens for requests from your phone over Wi-Fi.
3. **The Database (MySQL on Your Laptop):** Stores all user accounts, events, tasks, contributions, supply lists, and media details safely. Whenever you delete an event or account, all related items are automatically cleaned up too.

---

## 🛠️ Tools Used to Build This Project

* **Android Studio (Java & XML):** Used to design the screens and build the Android app.
* **Python (Flask):** Used to run the local server on the laptop.
* **MySQL:** Used to store and organize all application data.

---

## 🚀 How to Set Up and Run

### What You Need First
* A Windows laptop and an Android phone (or an Android emulator in Android Studio).
* **Android Studio**, **Python**, and **MySQL** installed on your laptop.
* Both your laptop and your phone connected to the **same Wi-Fi network**.

### Step 1: Set Up the Database
1. Open **MySQL** (or MySQL Workbench) on your laptop.
2. Create a new database named `event_app` and run the provided `schema.sql` file to set up all the tables automatically.

### Step 2: Start the Laptop Server
1. Open a terminal or command prompt inside the backend project folder.
2. Start the local server by running:
   ```bash
   python app.py
   ```
3. Check your laptop's Wi-Fi IP address (for example, `192.168.100.68`) using `ipconfig` in the Command Prompt.

### Step 3: Run the Android App
1. Open the **EventApp** Android folder in **Android Studio** and let the project finish loading.
2. Install and run the app on your Android phone.
3. On the Login screen, tap **Configure Server IP**, enter your laptop's Wi-Fi IP address, and save.
4. Create an account, log in, and start managing your events!

---

## 📄 License

This project is open-source and licensed under the **MIT License**—feel free to explore, learn from, and modify it for your own educational projects.
