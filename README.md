# Smart Company platform – Volkswagen Group

---

## Project overview
Software platform for monitoring and managing **production, storage, and distribution**
within **Volkswagen** and its subsidiary companies across Europe.

---

## Tech stack
- **Backend:** Spring Boot (Java)
- **Frontend:** Angular
- **Simulators:** Go
- **Databases:**
    - **PostgreSQL** (relational database)
    - **InfluxDB** (time-series database)

---

## Getting started
Follow these steps to get the project running locally:

### 1. Clone the repository
`git clone https://gitlab.com/milica_stanojlovic/nwt-2025-team-22`

### 2. Set up the databases
**PostgreSQL**
- create a database named `SmartFactory` using your preferred method (PgAdmin, psql CLI, or any database management tool)
- configure the connection in 
`Backend/src/main/resources/application.properties`
- example configuration :
  ```properties
  spring.datasource.url=jdbc:postgresql://localhost:5432/SmartFactory
  spring.datasource.username=<YOUR_POSTGRES_USERNAME>
  spring.datasource.password=<YOUR_POSTGRES_PASSWORD>
  ```
  *Replace `<YOUR_POSTGRES_USERNAME>` and `<YOUR_POSTGRES_PASSWORD>` with your postgres credentials.*

**InfluxDB**
- ensure Docker Desktop is installed and running
- start InfluxDB using the following command in your terminal :
  - macOS / Linux
    ```bash
    docker run -d --name influxdb -p 8086:8086 \
      -e DOCKER_INFLUXDB_INIT_MODE=setup \
      -e DOCKER_INFLUXDB_INIT_USERNAME=client \
      -e DOCKER_INFLUXDB_INIT_PASSWORD=password \
      -e DOCKER_INFLUXDB_INIT_ORG=nwt \
      -e DOCKER_INFLUXDB_INIT_BUCKET=measurements \
      influxdb:2.7
    ```

  - Windows (CMD)
    ```bash
    docker run -d --name influxdb -p 8086:8086 ^
      -e DOCKER_INFLUXDB_INIT_MODE=setup ^
      -e DOCKER_INFLUXDB_INIT_USERNAME=client ^
      -e DOCKER_INFLUXDB_INIT_PASSWORD=password ^
      -e DOCKER_INFLUXDB_INIT_ORG=nwt ^
      -e DOCKER_INFLUXDB_INIT_BUCKET=measurements ^
      influxdb:2.7
    ```
- configure your personal InfluxDB token in `Backend/src/main/resources/application.properties` :
  ```properties
  influx.url=http://localhost:8086
  influx.token=<YOUR_PERSONAL_TOKEN>
  influx.org=nwt
  influx.bucket=measurements
  ```
  *Replace `<YOUR_PERSONAL_TOKEN>` with your own InfluxDB token.*

### 3. Start the backend (Spring Boot)
- open the `Backend` folder in your IDE (IntelliJ/Eclipse)
- run the main class `com.example.Backend.BackendApplication`

### 4. Start the frontend (Angular)
- open a terminal in the `Frontend` folder (either in your IDE (WebStorm/VS Code) or system terminal) and run :
  - `npm install` - install all required packages
  - `ng serve` - start the development server
- frontend will be available at  `http://localhost:4200`

### 5. Start the simulators (Go)
- open a terminal in the `Simulation` folder (either in your IDE (GoLand) or system terminal) and run :
  - `go get github.com/lib/pq` - install dependencies (if not already installed)
  -  run each simulator main file

### 6. Initial Supermanager account

When the application is started for the first time, a Supermanager
account is automatically created.

- **Username**: admin@example.com
- **Password**: randomly generated

The initial password is stored in plain text at `Backend/admin-password.txt`.

Access to the system is blocked until the Supermanager changes the initial password upon the first login.

---

## Team
- Milica Stanojlović, SV 18/2022
- Ivana Radovanović, SV 23/2022
- Andrea Trivunić, SV 57/2022