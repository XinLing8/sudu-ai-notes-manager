# SuDu AI Notes Manager

A full-stack note management application that allows users to create, view, update, delete and search text-based notes. The application uses Vue 3 for the frontend, Java Spring Boot for the REST API, and MySQL for persistent data storage.

## 1. Features

- **Create notes:** Add a new note with a title and text content.
- **View notes:** Retrieve and display all saved notes.
- **Update notes:** Edit the title and content of an existing note.
- **Delete notes:** Remove notes with a confirmation prompt.
- **Search notes:** Filter notes by title or content.
- **Input validation:** Prevent empty or whitespace-only titles and content, and enforce field-length limits.
- **Persistent storage:** Store notes in MySQL so they remain available after restarting the backend.
- **Responsive interface:** Provide a clean interface for desktop and smaller screens.
- **Error handling:** Display loading states and feedback when API requests fail.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Frontend framework | Vue 3 |
| Frontend build tool | Vite |
| Frontend language | JavaScript |
| Backend framework | Java Spring Boot 4.2.0 |
| Backend language | Java |
| API | RESTful API |
| Persistence | Spring Data JPA and Hibernate |
| Database | MySQL |
| Database connectivity | MySQL Connector/J |
| Build tool | Maven Wrapper |
| Development environment | Windows 11, VS Code |

## 3. Application Architecture

The application follows a three-layer architecture:

1. **Frontend:** The Vue application provides the user interface and sends HTTP requests to the backend.
2. **Backend:** Spring Boot exposes REST endpoints, validates incoming requests and manages note-related operations through the service and repository layers.
3. **Database:** MySQL stores the notes and their creation and update timestamps.

The frontend communicates with the backend using JSON over HTTP.

## 4. Project Structure

```text
sudu-ai-notes-manager/
│
├── backend/
│   ├── .mvn/
│   │   └── wrapper/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/suduai/notes/
│   │       │   ├── NotesApplication.java
│   │       │   ├── config/
│   │       │   │   ├── CorsConfig.java
│   │       │   │   └── HealthController.java
│   │       │   └── note/
│   │       │       ├── Note.java
│   │       │       ├── NoteController.java
│   │       │       ├── NoteRepository.java
│   │       │       ├── NoteRequest.java
│   │       │       ├── NoteResponse.java
│   │       │       └── NoteService.java
│   │       └── resources/
│   │           └── application.properties
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── services/
│   │   │   └── noteService.js
│   │   ├── components/
│   │   ├── assets/
│   │   ├── App.vue
│   │   ├── main.js
│   │   └── style.css
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

## 5. Prerequisites

Install the following software before running the application:

- Java Development Kit (JDK) 21 or later.
- MySQL Server.
- Node.js 22 or later.
- npm (included with Node.js).
- Git.

The backend uses the Maven Wrapper, so a separate Maven installation is not required.

## 6. Installation and Setup

### 6.1 Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/sudu-ai-notes-manager.git
cd sudu-ai-notes-manager
```

Replace `YOUR_USERNAME` with the relevant GitHub username.

### 6.2 Configure the MySQL database

Start MySQL Server and open MySQL Workbench or another MySQL client.

Create the database:

```sql
CREATE DATABASE IF NOT EXISTS note_space;
```

The application uses the following database connection settings in:

`backend/src/main/resources/application.properties`

```properties
spring.application.name=notes

spring.datasource.url=jdbc:mysql://localhost:3306/note_space
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080

app.cors.allowed-origin=http://localhost:5173
```

Change the database username if your local MySQL account uses a different username.

The database password is supplied through the `DB_PASSWORD` environment variable rather than being stored directly in the application configuration.

Hibernate automatically manages the notes table based on the JPA entity during local development.

### 6.3 Run the Spring Boot backend

Open a terminal and navigate to the backend directory:

```powershell
cd backend
```

Set the MySQL password in PowerShell:

```powershell
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

Start the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

`http://localhost:8080`

Health endpoint:

`http://localhost:8080/api/health`

Keep this terminal running while using the application.

### 6.4 Run the Vue frontend

Open a second terminal and navigate to the frontend directory:

```powershell
cd frontend
```

Install dependencies:

```powershell
npm.cmd install
```

Start the Vite development server:

```powershell
npm.cmd run dev
```

The frontend runs at:

`http://localhost:5173`

Open this address in a browser to use the Notes Manager.

The frontend uses `http://localhost:8080` as its default backend address. For another environment, configure `VITE_API_BASE_URL` accordingly.

## 7. REST API Endpoints

The backend exposes the following endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check backend availability |
| GET | `/api/notes` | Retrieve all notes |
| GET | `/api/notes/{id}` | Retrieve a specific note |
| POST | `/api/notes` | Create a new note |
| PUT | `/api/notes/{id}` | Update an existing note |
| DELETE | `/api/notes/{id}` | Delete a note |

### Example request body

```json
{
  "title": "My First Note",
  "content": "This is an example of a text-based note."
}
```

A successful create or update request returns the note details, including its ID, creation timestamp and last updated timestamp.

## 8. Input Validation

The backend validates incoming note requests using Jakarta Bean Validation.

| Field | Validation |
|---|---|
| Title | Required; cannot exceed 100 characters |
| Content | Required; cannot exceed 20,000 characters |

The frontend also performs validation before submitting the request. Both layers help prevent invalid note data from being saved.

## 9. Testing and Verification

The application was manually tested in a local Windows development environment.

The following checks were completed:

- Verified the backend health endpoint.
- Verified that the notes endpoint returns an empty collection when there are no records.
- Created notes through the REST API and confirmed that the records appeared in MySQL.
- Updated existing notes and verified that the updated timestamp changed.
- Deleted notes and confirmed that the records were removed.
- Tested the frontend's required-field validation.
- Verified that notes remained available after refreshing the browser and restarting the Spring Boot backend.

The REST API operations were tested using PowerShell HTTP requests, while database records were inspected using MySQL Workbench.

## 10. AI Assistance and Development Disclosure

AI was used as an active learning, coding and troubleshooting assistant during this project. I had limited prior hands-on experience with Vue, Vite, Spring Boot and full-stack API integration. Given the available development time, I used ChatGPT to help me understand the technologies, generate initial implementations and resolve configuration issues.

I have not claimed that every line of code was independently authored. The following examples describe how AI contributed to the development process.

### Example 1: Project Setup and Environment Troubleshooting

**Prompt summary:** Requested step-by-step guidance to establish a Vue frontend and Spring Boot backend, and to diagnose Maven, Spring Boot and Vite configuration errors.

**AI-generated assistance:**
- Suggested project setup commands and directory organisation.
- Explained Spring Boot entry-point and Maven configuration errors.
- Helped diagnose MySQL datasource configuration, missing CORS properties and the PostCSS configuration issue.

**My involvement and modifications:**
- Executed the project setup commands and inspected the generated files.
- Integrated the Spring Boot application entry point into the active backend source directory.
- Configured the local MySQL connection and CORS settings.

**Verification:**
- Successfully started the Vue development server.
- Successfully started the Spring Boot application.
- Verified the backend health endpoint and database connection.

### Example 2: Frontend Implementation and REST API Integration

**Prompt summary:** Requested help building a Vue-based notes management interface and connecting it to the existing Spring Boot CRUD endpoints.

**AI-generated assistance:**
- Provided an initial Vue implementation for the notes dashboard, editor and user interactions.
- Generated an API service to handle HTTP requests.
- Suggested input validation, loading states, search functionality and error handling.

**My involvement and modifications:**
- Integrated the generated implementation into the Vue project.
- Used the existing Java request and response models to align the frontend request fields with the backend API.
- Connected the frontend to the local Spring Boot backend.

**Verification:**
- Tested creating, retrieving, updating and deleting notes.
- Checked required-field validation.
- Verified that the frontend displayed notes retrieved from MySQL.

### Example 3: Backend Testing and Persistence Verification

**Prompt summary:** Requested guidance on testing the REST API and verifying that note records were persisted correctly.

**AI-generated assistance:**
- Provided example PowerShell requests for testing the HTTP endpoints.
- Suggested SQL queries for verifying database records.
- Explained the expected behaviour of HTTP responses and database persistence.

**My involvement and modifications:**
- Executed the API requests using PowerShell.
- Inspected database records through MySQL Workbench.
- Performed a backend restart test to verify data persistence.

**Verification:**
- Successfully tested the main CRUD operations.
- Confirmed that records were created, updated and deleted in MySQL.
- Confirmed that saved notes remained available after restarting Spring Boot.

### Reflection

This project provided practical exposure to full-stack development and the integration of a Vue frontend, Spring Boot REST API and MySQL database. AI assistance helped me work through unfamiliar technologies within the available development time, but also highlighted areas where I need to strengthen my understanding.

I am continuing to develop my proficiency in these technologies and recognise the importance of understanding, reviewing and testing AI-generated code rather than relying on generated output without verification.

## 11. Future Improvements

Potential improvements include:

- User authentication and individual note ownership.
- More comprehensive automated backend and frontend tests.
- Database schema migration management.
- Improved accessibility and keyboard navigation.
- Cloud deployment and production environment configuration.

---

**Project:** SuDu AI Notes Manager  
**Purpose:** Full Stack Engineer Internship Pre-task  
**Status:** Local implementation completed and manually tested.
