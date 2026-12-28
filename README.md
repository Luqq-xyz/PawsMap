# PawsMap – Animal Welfare Reporting and Mapping Application

## 1. Project Overview

PawsMap is a mobile-based animal welfare reporting and mapping application developed to help users identify and report animal-related situations within their communities.

The application allows users to submit reports about animals in need, feeding locations and animals available for adoption. Reports are stored in a Laravel-based web server and displayed on Google Maps through the Android application.

## 2. Main Features

- **Google Maps Integration** – Displays animal reports using map markers.
- **Current Location** – Allows users to identify their current location.
- **Animal Reporting** – Users can submit reports with descriptions and GPS coordinates.
- **Three Report Categories:**
  - Needs Help
  - Feeding Spot
  - Up for Adoption
- **Dynamic Map Markers** – Retrieves reports from the Laravel server.
- **Location Selection** – Supports current GPS location and manual map selection.
- **Report Management** – Admin dashboard for viewing, searching, filtering, updating and deleting reports.
- **Adoption Contact Information** – Allows contact details to be submitted for adoption reports.

## 3. Technologies Used

| Component | Technology |
|---|---|
| Mobile Application | Android Studio |
| Programming Language | Java |
| User Interface | XML |
| Maps | Google Maps API |
| Location Services | Google Play Services Location |
| Backend | Laravel / PHP |
| Database | MySQL |
| Database Management | SQLyog |

## 4. Project Structure

```text
PawsMap/
├── Android/
│   └── PawsMap/
├── Laravel/
│   └── pawsmap/
└── Database/
    └── pawsmap_db.sql
```

## 5. Database Setup

1. Create a MySQL database named `pawsmap_db`.
2. Import `Database/pawsmap_db.sql` using SQLyog or another MySQL database management tool.
3. Configure the Laravel database connection in the `.env` file.

## 6. Backend Setup

1. Navigate to `Laravel/pawsmap`.
2. Install the PHP dependencies using Composer.
3. Configure the database connection.
4. Start the Laravel development server.

```bash
php artisan serve --host=0.0.0.0 --port=8000
```

5. Ensure the Android application is configured to connect to the correct backend API address.

## 7. Android Application Setup

1. Open the `Android/PawsMap` project using Android Studio.
2. Configure your Google Maps API key.
3. Ensure the backend API URL is correct.
4. Build and run the application using an Android emulator or compatible Android device.

## 8. Group Members

| No. | Name | Student ID |
|---|---|---|
| 1 | MUHAMMAD FIRDAUS BIN OTHMAN | 2025483046 |
| 2 | MUHAMMAD KHYRUL FAZLIE BIN AZILINI | 2025485306 |
| 3 | MUHAMMAD FARHAN FARIS BIN ADNAN | 2025483456 |
| 4 | MOHAMAD DENNIS LUQMAN | 2025485938 |

## 9. Repository

GitHub: https://github.com/Luqq-xyz/PawsMap

---

**PawsMap – Helping Communities Care for Animals.**
