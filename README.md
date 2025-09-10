# 🏨 Hotel Reservation Demo

A simple hotel reservation system with **Java 17, Spring Boot, Postgres, React, JWT Auth**.

## 🚀 Setup

### 1. Start Database
```bash
docker-compose up -d
```

### 2. Run Backend
```bash
cd backend
mvn spring-boot:run
```

### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```

### 4. Demo Users
- admin@example.com / password
- user@example.com / password


docker exec -it hotel_postgres psql -U hoteluser -d hotelapp
2. Inside psql
Once inside, you can list tables and inspect them:

sql
Copy code
\dt                -- list all tables
\d+ hotel          -- describe "hotel" table
\d+ hotel_room     -- describe "hotel_room" table
\d+ reservation    -- describe "reservation" table
\d+ app_user       -- describe "app_user" table