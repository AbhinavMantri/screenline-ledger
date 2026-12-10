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

## Screen a counterparty

Send a request to `POST /api/v1/screen`:

```json
{
  "name": "Asterion Harbor Holdings, Ltd.",
  "amount": 1234.56,
  "currency": "USD"
}
```

The name and currency must be non-blank. The amount is required and must be zero or greater. Invalid requests return HTTP 400 with a JSON error body.

Example response:

```json
{
  "decision": "BLOCK",
  "bestMatchId": "WL-001",
  "similarity": 1.0,
  "reasonCodes": ["MEDIUM_AMOUNT"],
  "screenedName": "asterion harbor holdings ltd"
}
```

## Matching and decisions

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
- `GET /api/v1/screenings/{id}` returns one record with its narrative, or a JSON 404 error.

Each in-memory record contains its UUID, normalized screened name, decision, similarity, reason codes, amount, currency, and ISO-8601 creation time. Records remain available for the lifetime of the application process. Logs contain only the record ID and decision, not the counterparty name.

Unknown screening IDs return HTTP 404 with a JSON error body.

## Narrative

The detail endpoint generates a fixed-format narrative from the decision, similarity score, and reason codes. `FakeNarrativeGenerator` is deterministic and runs locally; its output is not stored in the screening record. To use a real narrative provider, replace it with another `NarrativeGenerator` implementation. The service and API callers continue to use the same interface. If a future audit requirement needs the exact narrative preserved, store a generated snapshot with the record.

## Tests

```shell
./mvnw clean test
```

On Windows, run `mvnw.cmd clean test`.

All watchlist entries are synthetic. The application and tests make no external service or API calls.
