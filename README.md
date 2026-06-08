# Split Bill API

## How to Build and Run

### Prerequisites
- Java 21+
- Maven 3.9+
- Oracle Database
- Docker (for containerized run)

---

### Run Locally

**1. Set environment variables** (or create a `.env` file):
```env
DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1
DB_USERNAME=your_username
DB_PASSWORD=your_password
GIT_USERNAME=your_github_username
```

**2. Run:**
```bash
mvn spring-boot:run
```

---

### Run with Docker

**1. Create a `.env` file:**
```env
DB_URL=jdbc:oracle:thin:@//host.docker.internal:1521/XEPDB1
DB_USERNAME=your_username
DB_PASSWORD=your_password
GIT_USERNAME=your_github_username
```

**2. Build the image:**
```bash
docker build -t splitbill .
```

**3. Remove old container (if exists):**
```bash
docker rm -f splitbill-app
```

**4. Run the container:**
```bash
docker run --name splitbill-app -p 4110:4110 --env-file .env splitbill
```

**5. Check logs:**
```bash
docker logs -f splitbill-app
```
Look for: `Started SplitbillApplication in X seconds`

**Common container commands:**
```bash
docker stop splitbill-app      # stop
docker start splitbill-app     # start again
docker restart splitbill-app   # restart
docker rm -f splitbill-app     # delete
```

---

### Swagger UI
http://localhost:4110/swagger-ui.html
---

## API Endpoints & curl Examples

### Get Audit Trail Logs
```bash
curl -X GET http://localhost:4110/api/audittrail
```

---

### Create a Group
```bash
curl -X POST http://localhost:4110/api/groups \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Trip to Bali",
    "participants": ["Bass", "Lass"]
  }'
```
> Response includes UUIDs for the group and each participant — copy them for subsequent requests.

---

### Get Group Detail
```bash
curl -X GET http://localhost:4110/api/groups/{groupId}
```

### Get Group Expenses
```bash
curl -X GET http://localhost:4110/api/groups/{groupId}/expenses
```

### Get Settlement Summary
```bash
curl -X GET http://localhost:4110/api/groups/{groupId}/settlement
```

---

### Add an Expense (Equal Split)
```bash
curl -X POST http://localhost:4110/api/groups/{groupId}/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "paidByParticipantId": "{participantId}",
    "amount": 20000,
    "description": "food day 1",
    "category": "FOOD",
    "splitType": "EQUAL"
  }'
```

### Add an Expense (Exact Split)
```bash
curl -X POST http://localhost:4110/api/groups/{groupId}/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "paidByParticipantId": "{participantId}",
    "amount": 740000,
    "description": "food day 2",
    "category": "FOOD",
    "splitType": "EXACT",
    "splits": [
      { "participantId": "{participantId}",  "amount": 440000 },
      { "participantId": "{participant2Id}", "amount": 300000 }
    ]
  }'
```

### Add an Expense (Percentage Split)
```bash
curl -X POST http://localhost:4110/api/groups/{groupId}/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "paidByParticipantId": "{participantId}",
    "amount": 500000,
    "description": "food day 3",
    "category": "FOOD",
    "splitType": "PERCENTAGE",
    "splits": [
      { "participantId": "{participantId}",  "amount": 60 },
      { "participantId": "{participant2Id}", "amount": 40 }
    ]
  }'
```

### Get settlement summary
```bash
curl http://localhost:4110/api/groups/{groupId}/settlement
```
---
