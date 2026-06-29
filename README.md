# Elizade University CBT Attendance System

## How to Run

### 1. Load the Database
```bash
cd clinch
sqlite3 db/elizade_cbt.db < db/elizade_demo.sql
```

### 2. Add Gmail App Password
Open `src/main/resources/application.properties` and replace:
```
spring.mail.username=your_ict_email@gmail.com
spring.mail.password=your_16_char_app_password
```

### 3. Run the Java Backend
```bash
mvn spring-boot:run
```
API will start at http://localhost:8080

### 4. Open the Frontend
Open `frontend/index.html` in your browser.
Or run with Vite:
```bash
cd frontend
npm install
npm run dev
```

## API Endpoints
- GET  /api/exams
- GET  /api/attendance?examId=EXAM/CSC202/01
- GET  /api/attendance/summary?examId=EXAM/CSC202/01
- POST /api/attendance/start    { "examId": "EXAM/CSC202/01", "matNo": "CSC/2025/001" }
- POST /api/attendance/submit   { "examId": "EXAM/CSC202/01", "matNo": "CSC/2025/001" }
- POST /api/attendance/reset    (no body needed - resets every exam back to Absent)
- GET  /api/lecturers
- GET  /api/lecturers/search?q=Adeleke
- POST /api/export-and-send
- POST /api/export-only

Note: `examId` is a query parameter (`?examId=...`), not part of the URL path.
The backend also runs this same reset automatically every time it starts up,
so attendance always begins from a clean Absent state on a fresh launch -
the manual `/api/attendance/reset` endpoint (wired to the "Reset to Absent"
button in the UI) lets you do the same thing without restarting the server.
