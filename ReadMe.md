# TrendScout

A Java desktop app for tracking trending products, engagement metrics, affiliate offers, and promotions.

## Requirements

* **Java (JDK 17+)** and **Eclipse IDE**
* **MySQL Server** and **MySQL Workbench** (or XAMPP)
* **MySQL Connector/J** (`.jar` driver)

## Setup Instructions

### 1. Import the Database
1. Start your **MySQL Server**.
2. Open **MySQL Workbench** and connect to your local server.
3. Create a schema named `trendscout_db`.
4. Go to **Server** $\rightarrow$ **Data Import**, select `database/trendscout_db.sql`, choose `trendscout_db` as the target schema, and click **Start Import**.

### 2. Add the MySQL Driver in Eclipse
1. Put `mysql-connector-j-*.jar` inside the `TrendScout/lib/` folder.
2. Right-click **`TrendScout`** $\rightarrow$ **Build Path** $\rightarrow$ **Configure Build Path...**
3. Under **Libraries**, click **Classpath** $\rightarrow$ **Add JARs...**, select the `.jar` from `lib/`, and click **Apply and Close**.

### 3. Check Database Login
Open `src/trendscout/DBConnection.java` and make sure the username and password match your MySQL setup:
```java
private static final String URL = "jdbc:mysql://localhost:3306/trendscout_db";
private static final String USER = "root";
private static final String PASSWORD = "p@ssword"; // Use "" if using default XAMPP
```

### 4. Run the App
1. Run `DBConnectionTest.java` to confirm it prints `Connected to TrendScout database!`.
2. Run `MainDashboard.java` to open the application.

## Common Errors

* **No suitable driver found:** Add `mysql-connector-j-*.jar` to Eclipse's **Classpath**.
* **Communications link failure:** Make sure your MySQL server is running.
* **Access denied:** Update `USER` or `PASSWORD` in `DBConnection.java`.
* **Unknown database:** Import `database/trendscout_db.sql` in MySQL Workbench.