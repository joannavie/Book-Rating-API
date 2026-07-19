# Book Rating API

A REST API for searching books and managing reviews. Built with Java 17, Spring Boot 3.3.4, and SQLite. Uses the [Gutendex](https://gutendex.com) public API for book data.

## Requirements

- Java 17
- Maven 3.9+

## Run locally

```bash
mvn spring-boot:run
```

The app starts at `http://localhost:8080`. The SQLite database file (`bookrating.db`) is created automatically on first run.

## Run with Docker

```bash
docker compose up --build
```

## API Endpoints

### Search books
```
GET /api/books/search?title=frankenstein
```

### Get book details with reviews
```
GET /api/books/84
```

### Add a review
```
POST /api/books/reviews
Content-Type: application/json

{
  "bookId": 84,
  "rating": 4,
  "review": "Great book!"
}
```

Rating must be between 0 and 5.
