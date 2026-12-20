# FYP Supervisor Allocation System

A web-based application developed to manage Final Year Project (FYP) supervisor allocation at the University of Gujrat.

The system automates supervisor preference submissions, request approvals, group allocation, and coordinator management.

## 1. Project Overview

The FYP Supervisor Allocation System provides a centralized platform for managing the allocation of FYP supervisors to student groups.

Students can create groups, submit ranked supervisor preferences, and upload their FYP proposals. Supervisors can review requests and accept or reject them. Coordinators manage supervisors, monitor allocation progress, and manually allocate unassigned groups.

## 2. Project Information

| Detail | Description |
|---|---|
| Project Name | FYP Supervisor Allocation System |
| Group | Group E |
| University | University of Gujrat |
| Project Type | Web-Based Application |

## 3. Technologies Used

- Java 21
- Spring Boot 4.2.1
- Spring Security
- Spring Data JPA
- Maven
- Microsoft SQL Server
- HTML5
- CSS3
- JavaScript

## 4. System Users and Features

### Student
- Register and log in.
- Create an FYP group.
- Add group members.
- Submit ranked supervisor preferences.
- View group allocation status.
- View assigned supervisor details.
- Upload FYP proposals (PDF/DOCX).

### Supervisor
- Log in securely.
- View FYP group requests.
- Accept or reject supervisor requests.
- View student group information.

### Coordinator
- Log in securely.
- Create supervisor accounts.
- Manage supervisor group limits.
- View all FYP groups.
- Monitor allocation status.
- Manually allocate unassigned groups.

## 5. FYP Allocation Workflow

1. A student creates an FYP group.
2. The group submits supervisor preferences in ranked order.
3. The first-choice supervisor receives the request.
4. If accepted, the group becomes ALLOCATED.
5. If rejected, the request moves to the next preferred supervisor.
6. If all supervisors reject, the group becomes UNALLOCATED.
7. The coordinator can manually allocate unassigned groups, subject to supervisor capacity.

## 6. Database Configuration

**Database:** FYP_Supervisor_Allocation  
**Database Management System:** Microsoft SQL Server

The database connection is configured in:

`src/main/resources/application.properties`

The application uses the `DB_URL` environment variable when provided. Otherwise, it uses the default local SQL Server connection.

Before running the application:

1. Install Microsoft SQL Server.
2. Create a database named `FYP_Supervisor_Allocation`.
3. Configure the database connection.
4. Ensure the SQL Server JDBC driver and required authentication components are available.

Hibernate is configured with `ddl-auto=update` to update the database schema automatically.

**Note:** Windows Authentication requires the appropriate Microsoft JDBC authentication DLL matching your Java and operating-system architecture.

## 7. Requirements

Install the following software before running the project:

- JDK 21
- Visual Studio Code or another Java IDE
- Microsoft SQL Server
- SQL Server Management Studio (optional)
- Maven Wrapper

## 8. How to Run the Project

### Step 1: Clone the Repository

```bash
git clone YOUR_REPOSITORY_URL
```

Replace `YOUR_REPOSITORY_URL` with your GitHub repository URL.

### Step 2: Open the Project

Open the extracted project folder in Visual Studio Code.

### Step 3: Configure the Database

Create the database:

`FYP_Supervisor_Allocation`

Configure the database connection in `application.properties` or provide the `DB_URL` environment variable.

### Step 4: Configure SQL Server Authentication

If using Windows Authentication, ensure the Microsoft SQL Server JDBC authentication DLL is installed and accessible through your system PATH.

Example PowerShell command:

```powershell
$env:PATH = "C:\sqljdbc-auth;$env:PATH"
```

Change the path according to your local installation.

### Step 5: Run the Application

Open the project terminal and execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Wait until Spring Boot successfully starts.

### Step 6: Open the Application

Visit:

`http://localhost:8080/login.html`

## 9. Project Structure

```text
fyp-supervisor-allocation/
│
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/zunair/fyp_supervisor_allocation/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       └── application.properties
│   │
│   └── test/
│
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .gitignore
├── .gitattributes
└── README.md
```

## 10. Security Features

- Role-based access control.
- Password encryption using BCrypt.
- Separate dashboards for students, supervisors, and coordinators.
- Protected API endpoints.
- Server-side input validation.

## 11. Conclusion

The FYP Supervisor Allocation System provides an organized and centralized solution for managing FYP groups, supervisor preferences, proposal submissions, and supervisor allocation.

The system aims to reduce manual work, improve transparency, and simplify the FYP supervisor allocation process.

---

**Developed by Group E**  
**University of Gujrat**