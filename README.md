# Library-Servlet-Thymeleaf

## Live Demo

[Open the deployed application](https://library-servlet-thymeleaf-filters.onrender.com)

A server-rendered web application for managing a book library, built with Java Servlets and Thymeleaf. A single front controller servlet receives every HTTP request and dispatches it to a dedicated command (controller), which works with a JPA-based DAO layer and renders the result through Thymeleaf templates. The application is packaged as a WAR: it runs locally on Jetty (`mvn jetty:run`) and is deployed in Docker on Apache Tomcat 10.1 through Render. The deployed application uses TiDB Cloud Starter, a MySQL-compatible database.

## About the Project

Library-Servlet-Thymeleaf is the web version of the library application developed in the previous labs. It reuses the DAO layer built with Jakarta Persistence API (EclipseLink, Criteria API and Metamodel API) and puts a web interface on top of it.

The application allows users to:

- register, sign in and sign out;
- find books by author and free copies of a book by its title (everyone, including guests; an empty title shows all free copies);
- issue a book copy, accept a returned book (optionally filtered by reader), list debtors and create a reader profile (USER and ADMIN). An ADMIN issues books to any reader and creates any number of readers; a USER can take books only for themselves and can create only one reader;
- add a new book with its authors, add a new copy of an existing book and write off a book copy (ADMIN);
- see how many times they have visited the site and when the previous visit was.

## Main Features

### Front Controller

`FrontController` is the only application servlet. It is mapped to `/` in `web.xml`, so it receives all requests except static files (`/static/*`, served by the container's default servlet). For each request it:

1. creates (or restores) the user session and updates the visit cookies;
2. analyzes the URL and builds a route key such as `GET /books` or `POST /issue`;
3. finds the command registered for this key;
4. passes control to the command and receives a `ViewResult`;
5. renders a Thymeleaf template or sends a redirect.

### Commands (Controllers)

Every user operation is a separate class implementing the `Command` interface. A command reads data from the request, calls the DAO and returns a `ViewResult` (a template name with a model, or a redirect).

| Route | Command | Operation |
|---|---|---|
| `GET /` | `HomeCommand` | home page with the current user and menu |
| `GET /login`, `POST /login` | `LoginFormCommand`, `LoginCommand` | sign in |
| `GET /register`, `POST /register` | `RegisterFormCommand`, `RegisterCommand` | create an account |
| `POST /logout` | `LogoutCommand` | invalidate the current session |
| `GET /403` | `ForbiddenCommand` | access denied page |
| `GET /books` | `FindBooksCommand` | books by author |
| `GET /copies` | `FreeCopiesCommand` | free copies of a book (or of all books) |
| `GET /issue` | `IssueFormCommand` | issue form (USER: only the own reader) |
| `POST /issue` | `IssueCommand` | issue a copy (USER: always to the own reader) |
| `GET /return` | `ReturnFormCommand` | list of books on loan, `?readerId=` filters by reader |
| `POST /return` | `ReturnCommand` | accept a returned book |
| `GET /debtors` | `DebtorsCommand` | readers in debt |
| `GET /addreader` | `AddReaderFormCommand` | reader form (USER: own reader data) |
| `POST /addreader` | `AddReaderCommand` | create a reader |
| `GET /addbook` | `AddBookFormCommand` | add-book form |
| `POST /addbook` | `AddBookCommand` | add a book with its authors |
| `GET /addcopy` | `AddCopyFormCommand` | add-copy form |
| `POST /addcopy` | `AddCopyCommand` | add a copy of an existing book |
| `GET /writeoff` | `WriteOffFormCommand` | write-off form |
| `POST /writeoff` | `WriteOffCommand` | write off a copy |
| `GET /error` | `ErrorCommand` | error page for container-level errors |

GET commands only read data. POST commands change the database and redirect (Post/Redirect/Get), so refreshing a page never repeats an operation.

### Thymeleaf Templates and CSS

Pages are generated on the server with Thymeleaf from templates in `src/main/resources/templates`. Common parts (head, navigation, messages, footer) are fragments in `fragments.html`. Styles are in a separate file, `src/main/webapp/static/css/style.css` (orange and black palette, Playfair Display and Montserrat fonts).

`home.html` describes the system and displays the current user, role and available operations. `login.html` and `register.html` contain the authentication forms; `403.html` is shown when the current role is not permitted to access a resource. `error.html` is the page shown on application errors.

### Filters, Registration and Roles (Lab 5)

All requests pass through the filter chain before reaching the Front Controller:

```text
CharacterEncodingFilter -> LoggingFilter -> AuthenticationFilter -> AuthorizationFilter
    -> FrontController -> Command (controller) -> DAO -> MySQL
```

- `CharacterEncodingFilter` sets UTF-8 before request parameters are read.
- `LoggingFilter` records the date and time, HTTP method, URI, client IP address and the login of the current user (if any).
- `AuthenticationFilter` allows public resources, checks that a user is stored in the session and redirects unauthenticated requests to `/login`.
- `AuthorizationFilter` determines the role of the current user, compares it with the role required by the resource (`AccessPolicy`) and rejects forbidden operations with HTTP 403 (`403.html`).

The order is fixed by the `<filter-mapping>` declarations in `web.xml`. Access rules live in one place, `AccessPolicy`, and the commands are grouped by access level: `command.guest`, `command.user` (issuing and returning books, debtors, reader profile) and `command.admin` (adding books and copies, write-off).

Registration is available at `/register`; the form creates an account with the `USER` role. The password is not stored in plain text: `PasswordHasher` uses PBKDF2-HMAC-SHA256 with an individual random salt. Login checks the hash and creates a new `HttpSession` with a `SessionUser` object. Logout invalidates the session.

| Role | Permissions |
|---|---|
| `GUEST` | Home page and book catalogue: books by author and free copies by title (`/`, `/books`, `/copies`) |
| `USER` | Guest permissions, taking books for themselves only (`/issue`), returning books (`/return`), debtors (`/debtors`) and creating one own reader profile (`/addreader`) |
| `ADMIN` | All operations: USER permissions with any number of readers (`/addreader`), adding books (`/addbook`), adding copies (`/addcopy`) and write-off (`/writeoff`) |

### Navigation

The top bar is a single centered row on wide screens (admin-only actions are grouped in the «Управление» drop-down) and turns into a collapsible burger menu on phones and tablets (below 1240 px). The layout of cards and blocks is compacted on screens narrower than 720 px. This is done with CSS only, without JavaScript.

### Readers

A reader is a library card holder (`reader` table) and is not the same thing as an account. An `ADMIN` can create any number of readers; they are not linked to any account. A `USER` can create exactly one reader, which stores their own data: the reader ID is saved in `app_user.reader_id` in the same transaction as the reader itself (the account row is locked with `SELECT ... FOR UPDATE`), so a second reader cannot be created even by two simultaneous requests. After that, the `/addreader` page shows the saved data instead of the form.

### Adding Books and Copies (ADMIN)

- `/addbook` creates a book (title, publisher, four-digit publish year) and links it to authors chosen from the list and/or new authors typed separated by `;`. An author with the same name is reused instead of duplicated. A book with the same title, publisher and year is rejected.
- `/addcopy` creates a physical copy of an existing book with a unique inventory number. A new copy is free right away and appears in free copies, in the issue form and in the write-off form.

### Issuing Books

An `ADMIN` chooses any reader in the issue form. For a `USER` the form shows only their own reader, and the server ignores any reader sent by the client: the reader is always taken from `app_user.reader_id` of the signed-in account. A user without a reader is asked to create one first (`/addreader`).

### Returning Books

`/return` shows every loan without a return date (book, inventory number, reader, issue date, an overdue mark after one month). The reader drop-down above the list filters the loans: all readers, or one reader chosen by name (only readers who currently hold books are listed). The filter is kept after a book is returned. The button sets the return date of the loan in a transaction with a pessimistic lock, so the same book cannot be returned twice. After the return the copy is free again.

A new registration is assigned `USER`/`ADMIN`.

Before starting the application for the first time, create the authentication table by executing `src/main/resources/db/auth_schema.sql` in the MySQL database. The table stores the user ID, login, password hash, role, registration date and the ID of the user's own reader (`reader_id`, empty until the user creates a reader).

If the `app_user` table already exists from the previous version, execute `src/main/resources/db/reader_link_migration.sql` instead: it adds the `reader_id` column with a unique key and a foreign key to `reader`. Without this column login and registration do not work, because JPA maps it.

## Sessions and Cookies

Every user gets an `HttpSession` that stores the visit number, the previous visit time, the session start and the number of requests. Two cookies live for one year:

- `visitCount` - the number of visits;
- `lastVisit` - the date and time of the last request.

One-time messages ("Book issued", "Copy is not available") are passed through the session (`Flash`) and survive the redirect.

### Error Handling

- DAO classes wrap JPA errors into `LibraryException`. If the cause is a connection problem (database stopped, wrong credentials, unknown database), the code is `DB_UNAVAILABLE`.
- `FrontController` catches every exception, logs it and shows `error.html` with a short message. The user never sees stack traces or SQL text. A database outage gives HTTP 503 and the message "Не удалось подключиться к базе данных. Попробуйте повторить попытку позже."
- Container-level errors (404 from static files, uncaught exceptions) are redirected by `web.xml` to the `/error` route, which renders the same page.
- If the database is down the application still starts, and the failure is logged. After the database comes back, the next request reconnects automatically.

### Logging

Logging uses SLF4J with Log4j2 (`src/main/resources/log4j2.xml`). Messages go to the console and to `logs/library.log` (rolling by day and size). The log records:

- application start and stop (`AppContextListener`);
- every user request (`LoggingFilter` and `FrontController`);
- security events: registration, successful and failed login, logout, access to forbidden resources (`AuthenticationFilter`, `AuthorizationFilter`);
- errors and exceptions with stack traces;
- database operations (every DAO method) and SQL statements of EclipseLink, which are routed to Log4j2 through the `jul-to-slf4j` bridge.

### DAO Layer

The DAO layer comes from the previous lab: Criteria API with the static Metamodel, application-managed transactions, pessimistic locking when issuing a copy. `JpaUtil` keeps one `EntityManagerFactory` and gives DAO classes an `EntityManager`. `LookupDao` supplies the lists for the drop-down menus.

## Project Architecture

```
Browser
    ↓
CharacterEncodingFilter -> LoggingFilter -> AuthenticationFilter -> AuthorizationFilter
    ↓
FrontController (Dispatcher Servlet, "/")
    ├── Command (controller, one class per operation)
    │       ↓
    │   DAO (BookDao, BookCopyDao, LoanDao, ReaderDao, LookupDao, UserDao)
    │       ↓
    │   EntityManager / Criteria API → EclipseLink → MySQL / TiDB Cloud
    ├── VisitTracker (session + cookies)
    └── TemplateRenderer (Thymeleaf) → HTML page
```

## Data Model

| Entity | Table | Description |
|---|---|---|
| `Author` | `author` | book author |
| `Book` | `book` | book (title, publisher, publish year) |
| `BookCopy` | `book_copy` | physical copy (inventory number, written-off flag) |
| `Reader` | `reader` | library reader (name, phone, address) |
| `Librarian` | `librarian` | librarian who issues books |
| `Loan` | `loan` | loan (copy, reader, librarian, issue date, return date) |
| `AppUser` | `app_user` | login, password hash, role, registration date and the user's own reader (`reader_id`) |

## Project Structure

```text
Lab5_WEB/
├── pom.xml
└── src/main/
    ├── java/com/example/lab5_web/
    │   ├── library/
    │   │   ├── JpaUtil.java
    │   │   ├── dao/        (BookDao, BookCopyDao, LoanDao, ReaderDao, LookupDao, UserDao)
    │   │   ├── entity/     (Author, Book, BookCopy, Librarian, Loan, Reader, AppUser, UserRole)
    │   │   ├── security/   (PasswordHasher)
    │   │   └── exception/  (LibraryException)
    │   └── web/
    │       ├── AppContextListener.java
    │       ├── FrontController.java
    │       ├── TemplateRenderer.java
    │       ├── VisitTracker.java
    │       ├── Flash.java
    │       ├── filter/     (CharacterEncodingFilter, LoggingFilter, AuthenticationFilter, AuthorizationFilter)
    │       ├── security/   (SessionUser, AccessPolicy)
    │       └── command/    (Command, ViewResult, Params; guest/, user/, admin/ with *Command)
    ├── resources/
    │   ├── META-INF/persistence.xml
    │   ├── db/             (auth_schema.sql, reader_link_migration.sql)
    │   ├── log4j2.xml
    │   └── templates/      (fragments, home, login, register, 403, books, copies, issue, return, debtors, addreader, addbook, addcopy, writeoff, error)
    └── webapp/
        ├── WEB-INF/web.xml
        └── static/         (css/style.css, library.jpg)
```

## Technology Stack

- Java 21
- Jakarta Servlet 5.0, Jetty 11 (Jetty Maven Plugin, local development)
- Apache Tomcat 10.1 (deployment runtime)
- Thymeleaf 3.1
- Jakarta Persistence API 3.2, EclipseLink 5.0.2 (provider and Metamodel Generator)
- MySQL for local development; TiDB Cloud Starter (MySQL-compatible) for deployment
- MySQL Connector/J
- SLF4J and Log4j2
- Maven (WAR packaging)
- Docker (multi-stage image build)
- Render (Web Service hosting)
- HTML5 and CSS3

## Deployment

The application is hosted using the following services and tools:

| Component | Technology | Purpose |
|---|---|---|
| Application hosting | Render Web Service (Free) | Runs the public web application |
| Containerization | Docker | Builds a reproducible application image |
| Build stage | Maven with Eclipse Temurin JDK 21 | Compiles the project and packages the WAR |
| Servlet container | Apache Tomcat 10.1 | Runs the deployed WAR |
| Database hosting | TiDB Cloud Starter | Stores application data in MySQL compatibility mode |
| Source code | GitHub | Stores the project repository connected to Render |

The Dockerfile uses a multi-stage build: Maven builds the WAR in the first stage, then the resulting artifact is copied into the Tomcat image. Render builds and deploys this image from the GitHub repository.

Database credentials are provided to the Render service through the `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables. The connection to TiDB uses the MySQL Connector/J driver and TLS verification.

## Database Setup

For local development, create a MySQL database named `library` with the tables `author`, `book`, `book_author`, `book_copy`, `librarian`, `reader` and `loan`, and a user that has access to it. The schema is not generated by JPA. For authentication, also execute `src/main/resources/db/auth_schema.sql` to create `app_user` (after the `reader` table exists, because `app_user.reader_id` references it). An existing `app_user` table is updated with `src/main/resources/db/reader_link_migration.sql`.

The deployed application uses a TiDB Cloud Starter instance in MySQL compatibility mode. The local database was exported with `mysqldump` and imported into the TiDB database named `library`.

## Configuration

Database connection settings are supplied to `JpaUtil` through environment variables:

- `DB_URL` - JDBC connection URL;
- `DB_USER` - database username;
- `DB_PASSWORD` - database password.

For local MySQL, set the variables before starting the application:

```bash
export DB_URL="jdbc:mysql://localhost:3306/library?characterEncoding=utf8&serverTimezone=UTC"
export DB_USER="lib_user"
export DB_PASSWORD="YOUR_PASSWORD"
```

For the deployed TiDB instance, `DB_URL` uses the TiDB host, port `4000`, database `library` and TLS verification (`sslMode=VERIFY_IDENTITY`). The actual connection values are stored in Render Environment Variables, not in the repository.

Do not commit real database credentials.

## Running the Application

No separate servlet container is needed. From the project root:

```bash
mvn jetty:run
```

Open the site at:

```
http://localhost:8080/library/
```

To build a WAR file for deployment to any servlet container:

```bash
mvn clean package
```

The result is `target/library.war`. The application writes its log to `logs/library.log`.

## Technologies Demonstrated

- front controller and command design patterns;
- Java Servlets, `web.xml`, listeners and error pages;
- server-side templating with Thymeleaf and fragments;
- HTTP sessions and cookies;
- Post/Redirect/Get and one-time flash messages;
- JPA, Criteria API and Metamodel API in the DAO layer, including transactions with pessimistic locking for issuing, returning and creating a user's single reader;
- centralized error handling with a user-friendly error page;
- logging with SLF4J and Log4j2.

## Project Goal

The main goal of the project is to demonstrate how to design a web component with a servlet as the central dispatcher: one entry point that analyzes the request URL, selects a controller for each user operation, gets data through the DAO layer and generates dynamic HTML pages with Thymeleaf, while tracking every user with a session and cookies, handling errors gracefully and logging the work of the application.
