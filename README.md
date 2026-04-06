# Smart Blogging Platform

A full-stack blogging platform database system developed as a Database Fundamentals project.

## Features
- **Full CRUD Support**: Create, Read, Update, and Delete posts and users.
- **Advanced Search**: Case-insensitive keyword search optimized with SQL indexes.
- **Layered Architecture**: DAO, Service, and Controller layers for clean separation of concerns.
- **Performance Optimization**: 
  - Database Indexes on title, author_id, and tag_name.
  - In-memory Caching using Java HashMaps.
  - Custom DSA implementations (QuickSort).
- **Premium UI**: Modern dark-themed JavaFX interface.

## Technologies
- **Java 17**
- **JavaFX 17**
- **Maven**
- **JDBC**
- **SQLite** (or PostgreSQL)

## Setup & Running

### 1. Prerequisites
- Java 17+ installed.
- Maven installed.

### 2. Database Setup
The application automatically creates the SQLite database (`blog.db`) and initializes the schema on the first run.
To use sample data, run the `seed_data.sql` script in your favorite SQL client.

### 3. Build & Run
```bash
mvn clean javafx:run
```

## Project Structure
- `com.blog.model`: Entity classes representing database tables.
- `com.blog.dao`: Data Access Objects for SQL interactions.
- `com.blog.service`: Business logic, caching, and algorithms.
- `com.blog.controller`: JavaFX UI logic.
- `com.blog.ui`: Main application and view resources.
