CREATE TABLE IF NOT EXISTS reviews (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    book_id    INTEGER       NOT NULL,
    rating     INTEGER       NOT NULL,
    review     VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP     NOT NULL
);
