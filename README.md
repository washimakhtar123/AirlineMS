# ✈ Airline Reservation System

A complete desktop application built with **Java Swing** and **MySQL**.

## Features

### User Features
- 🔐 Login & Signup with role-based access
- 🔍 Search flights by source, destination, and date
- 🎫 Book tickets with visual seat selection
- ❌ Cancel bookings
- 📋 View booking history
- 📄 Download printable PDF ticket (iText)

### Admin Features
- ✈ Add, update, and delete flights
- 📋 View all bookings across users

### Advanced
- 📄 PDF ticket generation (iText library)
- 📧 Email confirmation support (JavaMail API)
- MVC architecture with proper exception handling

---

## Prerequisites

1. **Java JDK 8+** — [Download](https://www.oracle.com/java/technologies/downloads/)
2. **MySQL 5.7+** — [Download](https://dev.mysql.com/downloads/)
3. **Required JAR Libraries** (place in `lib/` folder):
   - `mysql-connector-java-8.x.jar` — [Download](https://dev.mysql.com/downloads/connector/j/)
   - `itextpdf-5.5.13.3.jar` — [Download](https://github.com/itext/itextpdf/releases)
   - `javax.mail-1.6.2.jar` — [Download](https://javaee.github.io/javamail/)
   - `activation-1.1.1.jar` — (required by JavaMail)

---

## Setup Instructions

### Step 1: Database Setup

1. Open MySQL terminal or MySQL Workbench
2. Run the SQL script:
   ```sql
   source sql/database_setup.sql;
   ```
   Or copy-paste the contents of `sql/database_setup.sql` into MySQL.

### Step 2: Configure Database Connection

Edit `src/util/DBConnection.java` and update:
```java
private static final String URL = "jdbc:mysql://localhost:3306/airline_reservation";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

### Step 3: Configure Email (Optional)

Edit `src/util/EmailSender.java` and update SMTP credentials:
```java
private static final String SENDER_EMAIL = "your-email@gmail.com";
private static final String SENDER_PASSWORD = "your-app-password";
```
> For Gmail, use an [App Password](https://support.google.com/accounts/answer/185833).

### Step 4: Download Libraries

Download the required JARs and place them in the `lib/` folder:
```
lib/
├── mysql-connector-java-8.0.33.jar
├── itextpdf-5.5.13.3.jar
├── javax.mail-1.6.2.jar
└── activation-1.1.1.jar
```

### Step 5: Compile

```bash
# Linux/Mac
javac -cp "lib/*" -d out src/**/*.java src/Main.java

# Windows
javac -cp "lib\*" -d out src\model\*.java src\util\*.java src\dao\*.java src\controller\*.java src\view\*.java src\Main.java
```

### Step 6: Run

```bash
# Linux/Mac
java -cp "out:lib/*" Main

# Windows
java -cp "out;lib\*" Main
```

---

## Default Login Credentials

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | admin    | admin123  |

---

## Project Structure (MVC)

```
airline-reservation-system/
├── sql/
│   └── database_setup.sql          # Database schema + sample data
├── src/
│   ├── Main.java                   # Entry point
│   ├── model/                      # Data models
│   │   ├── User.java
│   │   ├── Flight.java
│   │   └── Booking.java
│   ├── dao/                        # Database access layer
│   │   ├── UserDAO.java
│   │   ├── FlightDAO.java
│   │   └── BookingDAO.java
│   ├── controller/                 # Business logic
│   │   ├── AuthController.java
│   │   ├── FlightController.java
│   │   └── BookingController.java
│   ├── view/                       # Swing GUI
│   │   ├── LoginFrame.java
│   │   ├── UserDashboard.java
│   │   ├── AdminDashboard.java
│   │   └── SeatSelectionDialog.java
│   └── util/                       # Utilities
│       ├── DBConnection.java
│       ├── PDFGenerator.java
│       └── EmailSender.java
├── lib/                            # External JARs (add manually)
└── README.md
```

---

## Database Schema

### users
| Column     | Type         | Description          |
|------------|--------------|----------------------|
| id         | INT (PK)     | Auto-increment       |
| username   | VARCHAR(50)  | Unique login name    |
| password   | VARCHAR(255) | Plain text (demo)    |
| full_name  | VARCHAR(100) | Display name         |
| email      | VARCHAR(100) | Unique email         |
| phone      | VARCHAR(20)  | Phone number         |
| role       | ENUM         | ADMIN or USER        |

### flights
| Column          | Type          | Description         |
|-----------------|---------------|---------------------|
| id              | INT (PK)      | Auto-increment      |
| flight_number   | VARCHAR(10)   | Unique flight code  |
| airline         | VARCHAR(50)   | Airline name        |
| source          | VARCHAR(50)   | Departure city      |
| destination     | VARCHAR(50)   | Arrival city        |
| departure_date  | DATE          | Flight date         |
| departure_time  | TIME          | Departure time      |
| arrival_time    | TIME          | Arrival time        |
| total_seats     | INT           | Total capacity      |
| available_seats | INT           | Remaining seats     |
| price           | DECIMAL(10,2) | Ticket price        |
| status          | ENUM          | ACTIVE or CANCELLED |

### bookings
| Column         | Type          | Description            |
|----------------|---------------|------------------------|
| id             | INT (PK)      | Auto-increment         |
| booking_ref    | VARCHAR(10)   | Unique reference code  |
| user_id        | INT (FK)      | References users       |
| flight_id      | INT (FK)      | References flights     |
| seat_number    | VARCHAR(5)    | Selected seat (e.g.3B) |
| passenger_name | VARCHAR(100)  | Passenger full name    |
| booking_date   | TIMESTAMP     | When booked            |
| status         | ENUM          | CONFIRMED or CANCELLED |

---

## Notes

- **Security**: Passwords are stored in plain text for demo purposes. In production, use BCrypt hashing.
- **Email**: Requires valid SMTP credentials. Gmail requires an App Password with 2FA enabled.
- **PDF**: Requires iText 5.x JAR in classpath.
- **SMS (Optional)**: To add Twilio SMS, add the Twilio SDK JAR and implement in `util/SMSSender.java`.
