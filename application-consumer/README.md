# Consumer Application

A Spring Boot application that consumes messages from a JMS queue and processes them.

## Architecture

### Components

- **MessageListener**: JMS listener that receives messages and deserializes them from JSON
- **ConsumerService**: Business logic for processing and validating messages
- **MessageStore**: Thread-safe in-memory storage for processed messages
- **ConsumerController**: REST API for retrieving stored messages
- **ConsumerShutdownController**: REST endpoint for graceful application shutdown
- **TestController**: Endpoint for sending test messages manually (development only)
- **WebController**: Serves the consumer web UI (`index.html`)

### Flow

1. Message arrives at the JMS queue (configured via `application.yaml`)
2. `MessageListener` receives the message
3. Message payload is deserialized from JSON using Jackson
4. `ConsumerService` validates and processes the message
5. Message is stored in `MessageStore` for retrieval via REST API
6. Message is processed based on its type (TEXT, HIGH_PRIORITY, USER_ACTION, etc.)

## Configuration

### Required Properties

```yaml
spring:
  application:
    name: consumer-service
  activemq:
    broker-url: vm://localhost?broker.persistent=false
  jms:
    pub-sub-domain: false  # Use queues, not topics

jms:
  queue-name: demo.queue  # Queue to consume from

server:
  port: 8082
```

## REST API Endpoints

### GET /api/messages

Retrieves all stored messages.

**Response:**

```json
[
  {
    "id": "MSG-1",
    "messageType": "ORDER",
    "payload": "{...}",
    "priority": 1,
    "correlationId": "CORR-123",
    "source": "demo.queue",
    "timestamp": "2024-01-15T10:30:00"
  }
]
```

### GET /api/messages/{id}

Retrieves a specific message by its stored ID.

### GET /api/messages/type/{messageType}

Filters messages by message type.

### GET /api/messages/recent?page=0&size=20

Gets recent messages with pagination.

### GET /api/messages/stats

Returns message statistics (count, types, etc.).

### DELETE /api/messages

Clears all stored messages.

### POST /shutdown

Gracefully shuts down the consumer application.

## Usage

### Start the Application

```bash
./gradlew :application-consumer:bootRun
```

The consumer starts on port **8082** and immediately begins listening to `demo.queue`.

### Check All Messages

```bash
curl http://localhost:8082/api/messages
```

### Filter by Type

```bash
curl http://localhost:8082/api/messages/type/TEXT
```

### Clear All Messages

```bash
curl -X DELETE http://localhost:8082/api/messages
```

### Shutdown

```bash
curl -X POST http://localhost:8082/shutdown
```

## Message Types

- **TEXT**: Standard text messages
- **HIGH_PRIORITY**: High priority messages
- **USER_ACTION**: User action messages
- **BATCH**: Batch processing messages
- **RAW**: Raw/unparsed messages

## Implementation Details

### Thread Safety

- Uses `CopyOnWriteArrayList` for concurrent access to message storage
- Atomic counters for unique ID generation
- Synchronized access where needed

### Error Handling

- JSON deserialization errors are caught and logged; malformed messages are stored as RAW type
- JMS resources are properly cleaned up on listener shutdown
- Detailed logging at DEBUG, INFO, WARN, and ERROR levels

### Monitoring

Enable debug logging in `application.yaml` to see detailed message flow:

```yaml
logging:
  level:
    de.antrophos.demo.spring.mq_demo.consumer: DEBUG
    org.springframework.jms: DEBUG
    org.apache.activemq: DEBUG
```

## Dependencies

- Spring Boot Starter JMS / ActiveMQ
- Jackson (JSON deserialization)
- Spring Boot Starter Web

## Running Tests

```bash
./gradlew :application-consumer:test
```

## Building the Application

```bash
./gradlew :application-consumer:build
```

Run as a JAR:

```bash
java -jar application-consumer/build/libs/*.jar
```
