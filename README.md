# Term Project: Forkboxd

**Group Number:** grad-1

---

## Team Members and Contributions

**Andy Tadesse**

- Designed and built the full project structure, Spring Boot skeleton, package layout, and Maven configuration
- Implemented UserService, LoginController, RegistrationController, AuthInterceptor, and WebConfig
- Built all five Mustache templates and CSS styling for every page in the application
- Debugged and fixed all runtime errors across the codebase including null safety, Mustache rendering, and cross-package import issues
- Wrote the Python import script for the Kaggle dataset and created all synthetic demo user data

**Rohan Annamalai**

- Implemented `ReviewService.java`
- Updated `Review.java`
- Updated detail method in `RestaurantController.java`
- Updated webpage method in `ProfileController.java`
- Updated `ReviewController.java`

**Tilak Arunbhai Savani**

- Prepared queries.sql with SQL statements used by the application routes.
- Documented database indexes and performance-related queries in perf.txt.
- Verified ddl.sql and data.sql database deliverables.
- Loaded and tested the database using MySQL Docker.
- Verified that the dataset satisfies the 1000+ row requirement.
- Implemented and tested MealLogService for logging meals, viewing user diary entries, deleting meal logs, and calculating user meal statistics.

**Sarath Chandra Pavan Ram Nandigam**

- Implemented and tested RestaurantService for browsing restaurants, viewing restaurant details, retrieving menu items, top logged items, and trending restaurants.
- Performed security review of the application and authored security.txt; ran and verified the final project submission for correctness.

---

## How to Run

### Step 1 — Start the MySQL Docker container

Make sure Docker is running and your MySQL container is up with port 3306 mapped to 33306. To check:

```
docker container inspect mysql-server-x370 --format '{{.NetworkSettings.Ports}}'
```

---

### Step 2 — Set up the database (first time only)

Open a terminal and navigate to the root of this project (the folder containing `pom.xml`):

```
cd /path/to/forkboxd
```

Then copy the SQL files into the Docker container:

```
docker cp ddl.sql mysql-server-x370:/ddl.sql
docker cp data.sql mysql-server-x370:/data.sql
```

Then enter the container:

```
docker exec -it mysql-server-x370 bash
```

Connect to MySQL:

```
mysql -u root -p
```

Enter the password `mysqlpass` when prompted. Then run the files in this order:

```sql
source /ddl.sql
source /data.sql
```

---

### Step 3 — Run the application

Navigate to the folder that contains `pom.xml` and run one of the following depending on your OS:

**Mac / Linux:**

```
mvn spring-boot:run -Dspring-boot.run.jvmArguments='-Dserver.port=8081'
```

**Windows Command Prompt:**

```
mvn spring-boot:run -D"spring-boot.run.arguments=--server.port=8081"
```

**Windows PowerShell:**

```
mvn spring-boot:run --% -Dspring-boot.run.arguments="--server.port=8081"
```

---

### Step 4 — Open the app

Go to `http://localhost:8081` in your browser. Register a new account at `http://localhost:8081/register` to get started.

---

## Database Connection Details

- Database name: forkboxd
- Username: root
- Password: mysqlpass
- Port: 33306 (mapped from Docker container port 3306)

---

## Test Accounts

All accounts use the password: password123

| Username | Email                |
|----------|----------------------|
| alice    | alice@example.com    |
| bob      | bob@example.com      |
| carol    | carol@example.com    |

---

## Technologies Used

- Java 17
- Spring Boot 3.1.4 (Maven)
- MySQL 8 in Docker
- Spring Security Crypto (BCrypt)
- JDBC with PreparedStatements
- Mustache HTML templates
- Apache Maven
- Python 3 (Kaggle data import script only, not part of the app)

