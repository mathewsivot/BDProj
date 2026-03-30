# BDProj

`BDProj` is a Java web app with a React frontend for managing the `bd_eventos` database.

It has:
- Java backend
- React frontend
- MySQL database

The app creates the schema on startup using the SQL in `sql/schema_bd_eventos.sql`.

## How it works

- The backend starts an HTTP server on port `8080` by default.
- The frontend is served by the same backend.
- The frontend calls the backend API to do CRUD operations.
- The backend saves the data in MySQL.

Main folders:
- `src/`: Java source code
- `web/`: React frontend files
- `sql/`: schema and mock data SQL files
- `lib/`: local jar dependencies

## Requirements

- Java installed
- Docker installed

## Run MySQL

Start a MySQL container:

```bash
docker run -d --name bdproj-mysql \
  -p 127.0.0.1:3307:3306 \
  -e MYSQL_DATABASE=bd_eventos \
  -e MYSQL_USER== <user> \
  -e MYSQL_PASSWORD=<password> \
  -e MYSQL_ROOT_PASSWORD=root \
  mysql:8.4
```

## Run the project

From the project folder:

```bash
cd /path/to/BDProj
BDPROJ_DB_SERVER_URL='jdbc:mysql://localhost:3307/?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true' \
BDPROJ_DB_URL='jdbc:mysql://localhost:3307/bd_eventos?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true' \
BDPROJ_DB_USER=<user> \
BDPROJ_DB_PASS=<password> \
./run.sh
```

Open:

```text
http://localhost:8080
```

## Optional mock data

To load sample data:

```bash
docker exec -i bdproj-mysql mysql -u<user> -p<password> bd_eventos < /path/to/BDProj/sql/arquivo_mock.sql
```

## Useful files

- Schema export: `sql/arquivo.sql`
- Mock data: `sql/arquivo_mock.sql`
