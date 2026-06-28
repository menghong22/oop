# POS System Project Guidelines

## Project Structure
- **Models**: Located in `src/com/posapp/model/`
- **DAOs**: Located in `src/com/posapp/dao/` with implementations in `impl/`
- **Views/Panels**: Located in `src/com/posapp/view/`

## Tech Stack & Coding Standards
- **Language**: Java 25 (using Temurin OpenJDK)
- **Database**: PostgreSQL
- **GUI Framework**: Java Swing
- **Database Rules**: Always use `PreparedStatement` to protect against SQL injections. Ensure all database `Connection`, `PreparedStatement`, and `ResultSet` objects are explicitly closed using try-with-resources or a `finally` block to prevent leaks.
- **Error Handling**: Do not let printer exceptions crash the core transaction flow; gracefully fallback to standard console logging if no physical printer is detected.