# Collaborative Task Manager

A full-stack task management application with real-time mobile syncing.

## 🚀 Prerequisites
- **Java 17 or higher** (for the backend)
- **Node.js 18 or higher** (for the frontend)
- **Maven** (optional, uses `./mvnw` wrapper)

---

## ⚡ Quick Run (Recommended)
I've added a shortcut script to start both the backend and frontend at once.

1. **On Windows**:
   Double-click the `run-project.bat` file in the root directory.
   - This will open two separate terminal windows for you.
   - Wait for the backend (Spring Boot) to finish initializing.
   - The frontend (Vite) will be ready at `http://localhost:5173`.

---

## 🛠️ Manual Start
If you prefer to start them manually, follow these steps:

### 1. Run the Backend (Spring Boot)
Open a terminal in the `task-manager-backend` folder:
```bash
cd task-manager-backend
./mvnw spring-boot:run
```
- The backend will start on **port 8080**.
- It uses Firebase Firestore for data storage (credentials are in `secrets/`).

### 2. Run the Frontend (React + Vite)
Open another terminal in the `task-manager-frontend` folder:
```bash
cd task-manager-frontend
npm install
npm run dev
```
- The frontend will start on **port 5173**.
- Access it locally at `http://localhost:5173`.

---

## 📱 Mobile Syncing & Real-time Updates

### Access on Mobile
1. Ensure your computer and mobile are on the **same Wi-Fi network**.
2. Find your computer's local IP address (e.g., `10.236.231.85`).
3. Update `task-manager-frontend/.env` with your IP:
   ```env
   VITE_API_BASE_URL=http://<YOUR_IP>:8080
   ```
4. Access the app on your mobile browser at:
   `http://<YOUR_IP>:5173`

### Real-time Features
- The app uses **Server-Sent Events (SSE)** for real-time syncing.
- Changes made on mobile are instantly pushed to all other connected devices.
- No page refresh is required to see new or updated tasks.

---

## 📂 Project Structure
- `task-manager-backend/`: Java Spring Boot application with Firebase Admin SDK.
- `task-manager-frontend/`: React frontend with mobile-responsive design and SSE integration.
- `secrets/`: Contains the Firebase Service Account credentials.
