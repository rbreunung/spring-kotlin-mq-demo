# Producer Application - Spring Boot + JMS

## Overview

This application is the producer component in a Spring Boot application that sends messages to a JMS queue. It provides RESTful APIs for sending messages with different priorities and metadata.

## Features

- **RESTful API Endpoints**: Multiple endpoints for different message types
- **Message Priorities**: Support for normal and high-priority messages
- **Structured Messaging**: Messages with custom metadata and correlation IDs
- **Input Validation**: Comprehensive validation for all message inputs
- **Error Handling**: Proper HTTP status codes and error messages
- **JMS Integration**: Direct integration with JMS for queue communication

## API Documentation

### Base URL

```plain
http://localhost:8081/api/messages
```

### Endpoints

#### 1. Send Text Message

Send a simple text message to the queue.

**Endpoint:** `POST /api/messages/send`

**Request Body:**

```json
{
  "message": "Your text message here"
}
```

**Success Response:**

```json
{
  "success": true,
  "messageId": "unique-id-123",
  "timestamp": "2024-01-15T10:30:00"
}
```

**Error Responses:**

- `400 Bad Request` - If message content is missing or empty

```json
{
  "success": false,
  "error": "Message content is required"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"message":"Hello, World!"}'
```

---

#### 2. Send High-Priority Message

Send a message with high priority (priority level 10).

**Endpoint:** `POST /api/messages/send/high-priority`

**Request Body:**

```json
{
  "message": "Urgent message here"
}
```

**Success Response:**

```json
{
  "success": true,
  "messageId": "unique-id-456",
  "priority": 10
}
```

**Error Responses:**

- `400 Bad Request` - If message content is missing or empty

**Example Request:**

```bash
curl -X POST http://localhost:8081/api/messages/send/high-priority \
  -H "Content-Type: application/json" \
  -d '{"message":"Urgent: System maintenance"}'
```

---

#### 3. Send Structured Message

Send a message with custom metadata and priority.

**Endpoint:** `POST /api/messages/send/structured`

**Request Body:**

```json
{
  "type": "ALERT",
  "payload": "Message content",
  "priority": 8,
  "correlationId": "optional-correlation-id"
}
```

**Parameters:**

- `type` (string, required): Message type identifier
- `payload` (string, required): Message content
- `priority` (integer, optional): Priority level (0-10, defaults to 0)
- `correlationId` (string, optional): Correlation ID for message tracing

**Success Response:**

```json
{
  "success": true,
  "messageId": "unique-id-789",
  "timestamp": "2024-01-15T10:30:00",
  "messageType": "ALERT"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8081/api/messages/send/structured \
  -H "Content-Type: application/json" \
  -d '{
    "type": "ALERT",
    "payload": "High CPU usage detected",
    "priority": 8,
    "correlationId": "alert-123"
  }'
```

---

#### 4. Health Check

Check if the producer service is running.

**Endpoint:** `GET /api/messages/health`

**Success Response:**

```json
{
  "status": "UP",
  "service": "producer"
}
```

---

## Message Structure

### MQMessage Model

Each message sent to the queue contains:

```kotlin
data class MQMessage(
    val id: String,                    // Unique message identifier
    val messageType: String,           // Type of message (TEXT, HIGH_PRIORITY, etc.)
    val payload: String,               // Message content
    val timestamp: LocalDateTime,      // Message creation timestamp
    val priority: Int = 0,             // Priority level (0-10)
    val correlationId: String?         // Optional correlation ID
)
```

### JMS Properties

Each JMS message includes:

- `jmsMessageID`: The message ID
- `jmsTimestamp`: Timestamp in milliseconds
- `messageType`: Message type (set as JMS property)
- `priority`: Priority level (set as JMS property)
- `correlationId`: Correlation ID (set as JMS property if provided)

---

## Usage Examples

### Using the Web Interface

#### Start the application

```bash
./gradlew bootRun
```

#### Open browser: <http://localhost:8081>

#### Use the web interface to send messages via REST API

### Using with Frontend

The web interface is a static HTML file located in:
`src/main/resources/static/index.html`

It provides a user-friendly UI for testing all endpoints.

### Integration with Consumer

Messages sent from this producer will be consumed by the consumer application:

- Run consumer: `./gradlew :application-consumer:bootRun`
- The consumer listens to the same JMS queue

---

## Error Handling

The API follows RESTful conventions for error handling:

- `400 Bad Request`: Invalid input (missing/empty message content)
- `500 Internal Server Error`: Message sending failed (JMS error, etc.)
- `200 OK`: Request successful

All error responses include:

- `success`: false
- `error` (optional): Descriptive error message

---

## Testing

Run the unit tests:

```bash
./gradlew test
```

Test coverage includes:

- Valid message payloads
- Invalid message payloads (empty, null, whitespace)
- Message type variations
- Priority handling
- Error responses
- Trimming and validation

---

## Configuration

### Required Properties

Add to `application.properties`:

```properties
# JMS Configuration
spring.jms.connection-factory=myConnectionFactory
spring.jms.pub-sub-domain=false
```

### Queue Configuration

Ensure the JMS queue exists:

- Queue name: `DE.ANTHROPOS.DEMO.SPRING.MQ_DEMO.QUEUE`

---

## Technical Details

### Dependencies

- Spring Boot Starter Web
- Spring Boot Starter JMS
- Jakarta JMS API
- SLF4J Logging

### Architecture

```plain
Client Request → REST Controller → Producer Service → JMS Queue
```

### Key Components

- **ProducerController**: REST endpoint handling
- **ProducerService**: Message creation and JMS sending
- **MQMessage**: Message data model
- **JmsTemplate**: Spring JMS abstraction

---

## Troubleshooting

### Message Not Sent

1. Check if JMS connection is configured
2. Verify queue exists in the messaging system
3. Check application logs for errors

### Invalid HTTP Status

- 400: Check request JSON format
- 500: Check JMS connection and queue configuration

### Build Issues

- Use `./gradlew clean build --no-daemon` for clean build
- Ensure all dependencies are downloaded

---

## License

This project is part of the Spring Boot + Kotlin + JMS demo application.

---

## Support

For issues and questions, please refer to the project's main README.
