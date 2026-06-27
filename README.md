# BFHL REST API — Spring Boot

## Project Structure
```
src/main/java/com/bfhl/api/
├── BfhlApiApplication.java          ← Entry point
├── controller/
│   └── BfhlController.java          ← POST /bfhl endpoint
├── dto/
│   ├── BfhlRequest.java             ← Request DTO
│   ├── BfhlResponse.java            ← Response DTO
│   └── ErrorResponse.java           ← Error DTO
├── service/
│   ├── BfhlService.java             ← Interface
│   └── BfhlServiceImpl.java         ← Business logic
└── exception/
    └── GlobalExceptionHandler.java  ← Graceful error handling
src/test/java/com/bfhl/api/
└── BfhlApiApplicationTests.java     ← 13 test cases
```

## ⚠️ Before submitting — update YOUR details

Open `src/main/java/com/bfhl/api/service/BfhlServiceImpl.java` and change:

```java
private static final String FULL_NAME = "john_doe";     // your_first_last
private static final String DOB       = "17091999";     // ddmmyyyy
private static final String EMAIL     = "john@xyz.com"; // your email
private static final String ROLL      = "ABCD123";      // your roll number
```

The `USER_ID` is built automatically as `{full_name}_{ddmmyyyy}`.

---

## Build & Run locally

```bash
# Build
mvn clean package

# Run
java -jar target/bfhl-api-1.0.0.jar

# Test
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data": ["a","1","334","4","R","$"]}'
```

---

## Deploy to Render.com (free)

1. Push this repo to GitHub.
2. Go to https://render.com → New → Web Service → connect your repo.
3. Set:
   - **Build Command:** `mvn clean package -DskipTests`
   - **Start Command:** `java -jar target/bfhl-api-1.0.0.jar`
   - **Environment:** Java
4. Deploy — Render gives you a public URL like `https://bfhl-api.onrender.com`.
5. Submit: `https://bfhl-api.onrender.com/bfhl`

## Deploy to Railway.app (free)

1. Push to GitHub.
2. Go to https://railway.app → New Project → Deploy from GitHub.
3. Railway auto-detects Java/Maven.
4. Your URL will be something like `https://bfhl-api.up.railway.app`.
5. Submit: `https://bfhl-api.up.railway.app/bfhl`

---

## API Reference

**POST** `/bfhl`

Request:
```json
{ "data": ["a", "1", "334", "4", "R", "$"] }
```

Response (200 OK):
```json
{
  "is_success": true,
  "user_id": "john_doe_17091999",
  "email": "john@xyz.com",
  "roll_number": "ABCD123",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

Error (400):
```json
{ "is_success": false, "error": "..." }
```
