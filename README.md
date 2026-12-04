# 🍲 RecipeNest — Online Recipe Sharing Platform

RecipeNest is a full-stack Java web application that allows users to discover recipes, share their own dishes, and interact with a food-loving community. Built with Jakarta Servlets, JSP/JSTL, HikariCP, and MySQL (TiDB Cloud), it implements a layered architecture with enterprise security hardening and automated unit testing.

## 🌐 Live Demo

- **Live Website:** https://recipenest-m8ns.onrender.com
- **GitHub Repository:** https://github.com/arishified/RecipeNest

> **Note on Live Demo Startup Time:** The live demo is hosted on Render's free tier, which automatically spins down instances after periods of inactivity. If the server is asleep, the **initial request may take 40–50 seconds** to wake up before loading—subsequent navigation will be instant.

## 📌 Project Overview

Finding recipes across different websites and personal notes can be inconvenient. RecipeNest provides a centralized platform where users can explore recipes, read cooking instructions, manage their own contributions, and engage with other cooks.

The project demonstrates production-oriented Java web development using Jakarta Servlets, JSP/JSTL, Service/DAO layering, HikariCP connection pooling, MySQL, Docker, and JUnit 5/Mockito testing.

## ✨ Features

- **User Registration & Authentication:** Create an account and log in securely with `BCrypt` password hashing and session fixation protection.
- **Full Recipe CRUD & Ownership Control:** Add, view, edit, and delete recipes with strict service-layer ownership checks (`UnauthorizedActionException`).
- **Browse & Server-Side Pagination:** View recipes in a clean paginated grid (`6` recipes per page).
- **Search and Category Filter:** Search recipes by keyword and filter by category.
- **Recipe Details:** View descriptions, ingredients, cooking instructions, and average ratings.
- **Ratings and Comments:** Rate recipes (1–5 stars, one rating per user) and post comments with XSS-safe rendering.
- **Enterprise Security:** Synchronizer Token Pattern CSRF protection across all `POST` forms, `HttpOnly` session cookies, and custom error handling.
- **Responsive Interface:** Clean green-and-cream UI built with JSP, JSTL, and custom CSS.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| JSP & JSTL 3.0 | Dynamic, XSS-safe web pages |
| Jakarta Servlets 6.0 | HTTP controllers and security filters (`CsrfFilter`, `AuthFilter`) |
| JDBC & HikariCP | High-performance database connection pooling |
| MySQL 8 / TiDB Cloud | Relational database (local & cloud) |
| Maven | Dependency management, test execution, and WAR packaging |
| Apache Tomcat 10.1 | Java web application server |
| JUnit 5 & Mockito | Automated service-layer unit testing (16 tests) |
| Docker & Render | Containerized cloud deployment |
| Git & GitHub | Version control and source code hosting |

## 🏗️ System Architecture

RecipeNest follows a clean multi-layered architecture to separate concerns:

1. **Filter Layer:** `CsrfFilter` and `AuthenticationFilter` validate CSRF tokens and protect authenticated routes.
2. **Presentation Layer:** JSP pages with JSTL `<c:out>` render the user interface safely.
3. **Servlet Layer:** Servlets handle HTTP requests/responses and delegate business rules to services.
4. **Service Layer:** `UserService`, `RecipeService`, and `RatingService` enforce validation, ownership authorization, and structured SLF4J logging.
5. **DAO Layer:** Data Access Objects execute parameterized SQL queries via HikariCP connections.
6. **Model & Exception Layer:** Domain entities (`User`, `Recipe`, `Rating`, `Comment`) and custom exceptions (`ServiceException`, `UnauthorizedActionException`).

### Request Flow

`Browser → Security Filters → Servlet → Service → DAO → HikariCP → MySQL`

## 🗄️ Database Design

The application uses four relational tables:

| Table | Purpose |
|---|---|
| `users` | Stores user accounts, hashed passwords, and roles |
| `recipes` | Stores recipe details and the owner's `user_id` |
| `ratings` | Stores 1–5 star user ratings for recipes |
| `comments` | Stores user comments associated with recipes |

**Database relationships:**

- One user can submit multiple recipes.
- Users can rate recipes, with a unique constraint `(user_id, recipe_id)` preventing duplicate ratings.
- Users can comment on recipes.
- Foreign keys connect recipes, ratings, and comments to their related records.

## ⚙️ Prerequisites

To run the project locally, install:

- JDK 21
- Apache Maven 3.9 or later
- MySQL Server 8.0 or later (or a TiDB Cloud cluster)
- Apache Tomcat 10.1
- Git

## 🚀 Run the Project Locally

### 1. Clone the repository

```bash
git clone https://github.com/arishified/RecipeNest.git
cd RecipeNest
```

### 2. Create the database

Open MySQL Workbench (or your MySQL client) and execute:

```sql
CREATE DATABASE project_db;
USE project_db;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER'
);

CREATE TABLE recipes (
    recipe_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    ingredients TEXT NOT NULL,
    instructions TEXT NOT NULL,
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE ratings (
    rating_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    recipe_id INT NOT NULL,
    rating INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id),
    UNIQUE (user_id, recipe_id)
);

CREATE TABLE comments (
    comment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    recipe_id INT NOT NULL,
    comment_text VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id)
);
```

### 3. Configure database environment variables

Set the following environment variables before starting Tomcat (in Windows PowerShell):

```powershell
$env:MYSQL_HOST = "localhost"
$env:MYSQL_PORT = "3306"
$env:MYSQL_DATABASE = "project_db"
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "YOUR_LOCAL_MYSQL_PASSWORD"
```

Replace the placeholder with your own database password. Never commit actual credentials to GitHub.

### 4. Run unit tests & build the WAR

From the project directory, run:

```bash
mvn clean package
```

Maven runs all **16 unit tests** and generates the WAR file at `target/recipenest.war`.

### 5. Deploy to Apache Tomcat

Copy `target/recipenest.war` into Tomcat's `webapps` directory, start Tomcat, and open:

```powershell
Copy-Item "target\recipenest.war" "C:\Dev\apache-tomcat-10.1.60\webapps\"
& "C:\Dev\apache-tomcat-10.1.60\bin\catalina.bat" run
```

Visit: http://localhost:8080/recipenest/

## ☁️ Cloud Deployment

RecipeNest is containerized with Docker and deployed on **Render** connected to a managed **TiDB Cloud (MySQL-compatible)** database using the same environment variables:

- `MYSQL_HOST`
- `MYSQL_PORT`
- `MYSQL_DATABASE`
- `MYSQL_USER`
- `MYSQL_PASSWORD`

## 🔐 Security Considerations

- **Password Hashing:** Passwords are salted and hashed using `BCrypt`.
- **CSRF Protection:** Synchronizer Token Pattern enforced via `CsrfFilter` on all `POST` requests.
- **Session Security:** Session IDs are rotated on login (`request.changeSessionId()`) with `HttpOnly` session cookies.
- **Authorization:** Only the creator of a recipe can edit or delete it.
- **XSS & SQLi Prevention:** JSTL `<c:out>` escapes user-generated output, and JDBC `PreparedStatement` prevents SQL injection.

## 🧪 Automated & Manual Testing

- **Automated Unit Tests (16/16 Passing):** JUnit 5 and Mockito test suites (`UserServiceTest`, `RecipeServiceTest`, `RatingServiceTest`) verify validation, authentication, recipe ownership checks, ratings, and comments.
- **End-to-End Workflows Verified:**
  - User registration, login, logout, and session handling
  - Creating, editing, and deleting recipes with CSRF & ownership enforcement
  - Paginated recipe browsing, keyword search, and category filtering
  - Submitting ratings and comments on both local Tomcat and live Render deployments

## 🔮 Future Enhancements

- Recipe image uploads (cloud object storage)
- User profiles and personal saved recipe collections
- Dietary tags and nutritional breakdown
- CI/CD pipeline with GitHub Actions

## 👥 Team & Responsibilities

| Member | Role | Key Contributions |
|---|---|---|
| **Aarish Alam** (Team Lead) | Full-Stack Architecture, Security & DevOps | Layered Servlet/Service/DAO design, security filters (`CsrfFilter`, `AuthenticationFilter`, `BCrypt`), HikariCP pooling, JUnit 5/Mockito test suites, Docker/Render deployment, and code integration |
| **Mohammad Shaklain Reza** | Frontend & UI/UX | JSP views, JSTL XSS-safe rendering, responsive green-and-cream CSS styling, and pagination layout |
| **Chetan Pandey** | Database & Data Modeling | Relational MySQL schema design (`users`, `recipes`, `ratings`, `comments`), foreign key constraints, and seed data scripts |
| **Himanshu** | QA Testing & Documentation | End-to-end manual workflow testing (CRUD, auth, search/filter), bug verification, and project documentation |

## 🎓 Academic Project

RecipeNest was developed as a collaborative Java web development project at Galgotias University to demonstrate object-oriented programming, layered web architecture, database connectivity, security best practices, automated unit testing, and cloud deployment.

**Team Lead:** Aarish Alam ([arishified](https://github.com/arishified))

---

*RecipeNest — Discover Recipes. Share Your Passion.*
