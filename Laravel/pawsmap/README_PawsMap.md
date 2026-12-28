# PawsMap Laravel Backend

This folder contains the Laravel backend and administrator dashboard for the PawsMap Android application. Android Studio source files have intentionally been removed; keep developing the Android application in your separate Android Studio project.

## Requirements
- PHP 8.3 or newer
- Composer
- MySQL / MariaDB (Laragon is suitable)

## Setup
1. Open this folder in VS Code.
2. Install PHP dependencies:
   ```bash
   composer install
   ```
3. Create your MySQL database, for example `pawsmap_db`.
4. Create your local environment file:
   ```bash
   copy .env.example .env
   ```
   On macOS/Linux use `cp .env.example .env`.
5. Edit `.env` and configure `APP_URL`, `DB_DATABASE`, `DB_USERNAME`, and `DB_PASSWORD` for your local machine. Do not share `.env` or commit it.
6. Generate the Laravel application key:
   ```bash
   php artisan key:generate
   ```
7. Run database migrations:
   ```bash
   php artisan migrate
   ```
8. Start the backend:
   ```bash
   php artisan serve --host=0.0.0.0 --port=8000
   ```

## URLs
- Admin dashboard: `http://127.0.0.1:8000/admin/reports`
- API list: `http://127.0.0.1:8000/api/reports`
- API submit: `POST http://127.0.0.1:8000/api/reports`

## API submission fields
Required: `username`, `category`, `description`, `latitude`, `longitude`.

Allowed categories: `Needs Help`, `Feeding Spot`, `Up for Adoption`.

`contact_number` is required for `Up for Adoption`; it is optional for the other categories. `location` and `device_info` are optional. New reports receive status `Pending` automatically.

## Admin dashboard functions
- Dashboard totals by category and report status.
- Search by username, description, location, or contact number.
- Filter by category and status.
- Update a report to `Pending`, `In Progress`, or `Resolved`.
- Delete a report after confirmation.

## Android connection
The Android application is maintained separately. For the Android emulator, the API base URL should normally be `http://10.0.2.2:8000/api/reports` when Laravel is running on the same computer. For a physical phone, use the computer's LAN IP address and ensure both devices are on the same network.

## Security note
The supplied coursework dashboard currently has no administrator login/authentication. Do not expose it to the public internet or deploy it as a production administration system until authentication and authorization are implemented.
