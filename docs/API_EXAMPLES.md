# API examples

Register:
```http
POST /api/auth/register
Content-Type: application/json
{"name":"Candidate","email":"candidate@example.com","password":"StrongPassword123"}
```

Login:
```http
POST /api/auth/login
Content-Type: application/json
{"email":"candidate@example.com","password":"StrongPassword123"}
```

Create an event using an ADMIN token:
```json
{"eventCode":"MUSIC-2027-01","name":"Live Music Night","venue":"City Arena","category":"CONCERT","eventDateTime":"2027-04-20T18:30:00","ticketPrice":499.00,"seatsAvailable":200}
```

Book:
```json
{"tickets":2}
```
