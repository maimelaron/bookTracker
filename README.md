# Book Tracker Application

A full-stack Book Tracker application built with Java 21, Spring Boot, PostgreSQL, and React. This application allows users to manage their book collection with full CRUD operations.

## Prerequisites
- **Java 21** installed
- **Node.js** (v18 or higher)
- **PostgreSQL** database
- **Maven** (or use Maven wrapper)

## Database Setup

1. **Install and start PostgreSQL**

2. **Create the database and user:**
```sql
CREATE DATABASE booktracker;
CREATE USER booktracker_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE booktracker TO booktracker_user;
```

3. **Database Schema:**
   The application will automatically create the following table structure:
```sql
CREATE TABLE books (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    published_date DATE,
    genre VARCHAR(100)
);
```

4. **Configure database connection:**
   Update `src/main/resources/application.properties` in the backend:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/booktracker
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

## How to Run the Backend (Spring Boot)

1. **Navigate to the backend directory:**
```bash
cd booktracker
```

2. **Run the Spring Boot application:**
```bash
# Using Maven wrapper (recommended)
./mvnw spring-boot:run

# Or using Maven directly
mvn spring-boot:run
```

3. **Verify the backend is running:**
- Server starts on `http://localhost:8080`
- Test the API: `GET http://localhost:8080/api/books`
- You should see an empty array `[]` initially

## How to Run the Frontend (React)

1. **Navigate to the frontend directory:**
```bash
cd booktracker-frontend
```

2. **Install dependencies:**
```bash
npm install
```

3. **Start the development server:**
```bash
npm run dev
```

4. **Access the application:**
- Frontend runs on `http://localhost:5173`
- The application will automatically connect to the backend API

## ## Assumptions Made

- **Database**: PostgreSQL is installed and running on localhost:5432
- **Ports**: Backend runs on port 8080, frontend on port 5173 (default Vite port)
- **Environment**: Development environment setup (not production-ready)
- **Data Persistence**: Using `spring.jpa.hibernate.ddl-auto=create-drop` for development (data is lost on restart)
- **CORS**: Frontend and backend communication is configured for localhost development
- **Validation**: Basic validation is implemented on both frontend and backend
- **Date Format**: Published dates are expected in YYYY-MM-DD format
- **No Authentication**: The application has no user authentication or authorization

## Known Issues

- **Data Loss**: Database schema is recreated on each application restart (due to `create-drop` setting)
- **Error Handling**: Basic error handling implemented - could be improved for production use
- **Input Validation**: Minimal validation on date formats and required fields
- **No Pagination**: All books are loaded at once - not suitable for large datasets
- **CORS Configuration**: Currently configured only for development localhost
- **Styling**: Minimal styling applied - functional but not polished UI
- **Browser Compatibility**: Tested primarily on modern browsers (Chrome, Firefox, Safari)
- **Database Connection**: No connection pooling configuration for high-load scenarios
