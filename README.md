# Screenline Ledger

An offline Spring Boot service for screening counterparty names against a synthetic watchlist.

## Requirements

- Java 21
- Maven (or use the included Maven wrapper)

## Run

```shell
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`.

## Screen a name

Send a request to `POST /api/v1/screen`:

```json
{
  "name": "Asterion Harbor Holdings, Ltd.",
  "amount": 1234.56,
  "currency": "USD"
}
```

The service trims names, collapses whitespace, lowercases with `Locale.ROOT`, and removes punctuation before comparison. It compares the normalized input against every normalized entry in `src/main/resources/watchlist.json`.

Similarity uses normalized Levenshtein distance:

```text
similarity = 1 - editDistance(input, watchlistName) / max(inputLength, watchlistNameLength)
```

The highest-scoring entry determines the decision. Equal scores are resolved by the lexicographically smallest watchlist ID.

| Similarity | Decision |
|---|---|
| Below 0.80 | CLEAR |
| 0.80 to below 0.92 | REVIEW |
| 0.92 and above | BLOCK |

Transaction amount does not affect the decision. It adds one reason code: `LOW_AMOUNT` below 1,000; `MEDIUM_AMOUNT` from 1,000 to below 10,000; `HIGH_AMOUNT` at 10,000 and above.

## Audit history

- `GET /api/v1/screenings` returns the latest 50 records, newest first.
- `GET /api/v1/screenings/{id}` returns one record or a JSON 404 error.

Each record is stored in memory for the lifetime of the application process.

The detail endpoint adds a narrative generated on read from the decision, similarity score, and reason codes. The deterministic fake narrative is not stored in the screening record. To use a real narrative provider, replace `FakeNarrativeGenerator` with another `NarrativeGenerator` implementation; the service and API callers keep the same interface. If a future audit requirement needs the exact generated text preserved, store a narrative snapshot with the record.

## Tests

```shell
./mvnw clean test
```

All fixture data is synthetic. The service and tests make no external calls.
