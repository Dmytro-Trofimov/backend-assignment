# BayzDelivery Backend API

BayzDelivery is a delivery management platform where users can register as **Customers** or **Delivery Men**.  
Customers place orders, and Delivery Men deliver them.  
The backend provides APIs for managing deliveries, calculating commissions, and retrieving statistics.

---

## Requirements

- **Java 17**
- **Gradle**
- **PostgreSQL**
- **Docker** (optional for containerized run)
- **Liquibase** (for DB migrations)

---

## Running Locally

Start PostgreSQL (either locally or via Docker):

```
docker compose up
```
Run the application:

```
./gradlew bootRun
```

## Running with Docker

Build the application:

```
docker build -t bayzdelivery-app .
```

Start PostgreSQL container (from provided docker-compose.yml):

```
docker compose up -d
```

Run the app connected to the DB container:

```
docker run --name bayzdelivery \
    --network=backend-assignment_postgres \
    -p 8081:8081 \
    -e SPRING_DATASOURCE_URL=jdbc:postgresql://bayzdelivery_db:5432/bayzdelivery \
    -e SPRING_DATASOURCE_USERNAME=db_user \
    -e SPRING_DATASOURCE_PASSWORD=123qwe \
    bayzdelivery-app
```

## API Endpoints
1. Person Endpoints
   Create a Person

```
curl -X POST http://localhost:8081/api/person \
-H "Content-Type: application/json" \
-d '{
"name": "John Doe",
"email": "john@example.com",
"registrationNumber": "REG123",
"role": "DELIVERY_MAN"
}'
```

role must be either CUSTOMER or DELIVERY_MAN.

Get All Persons

```curl http://localhost:8081/api/person```

Get Person by ID

```curl http://localhost:8081/api/person/1```

2. Delivery Endpoints
   Create a Delivery

Commission is automatically calculated in the service and returned in the response.

```
curl -X POST http://localhost:8081/api/delivery \
-H "Content-Type: application/json" \
-d '{
"startTime": "2025-08-10T10:00:00Z",
"endTime": "2025-08-10T10:30:00Z",
"distance": 12.5,
"price": 200.0,
"deliveryManId": 1,
"customerId": 2
}'
```

Example response:

```
{
"id": 5,
"startTime": "2025-08-10T10:00:00Z",
"endTime": "2025-08-10T10:30:00Z",
"distance": 12.5,
"price": 200.0,
"commission": 15.0,
"deliveryManId": 1,
"customerId": 2
}
```

Get Delivery by ID

```
curl http://localhost:8081/api/delivery/5
```
Get Top 3 Delivery Men

Returns top 3 delivery men by commission in the given time range, along with their average commission.

```
curl "http://localhost:8081/api/delivery/top?start=2025-08-01T00:00:00Z&end=2025-08-10T23:59:59Z"
```
Example response:

```
[
{
"id": 1,
"name": "John Doe",
"totalCommission": 150.0,
"averageCommission": 15.0,
"deliveriesCount": 10
},
{
"id": 3,
"name": "Max Payne",
"totalCommission": 120.0,
"averageCommission": 12.0,
"deliveriesCount": 10
}
]
```