# Consumer Application

A Spring Boot application that consumes messages from a JMS queue and processes them.

## Architecture

### Components

- **MessageListener**: JMS listener that receives messages and deserializes them from JSON
- **ConsumerService**: Business logic for processing and validating messages
- **MessageStore**: In-memory storage for processed messages
- **ConsumerController**: REST API for managing stored messages
- **TestController**: Endpoint for sending test messages manually

### Flow

1. Message arrives at JMS queue (configured via `application.yml`)
2. `MessageListener` receives the message
3. Message payload is deserialized from JSON using Jackson
4. `ConsumerService` validates and processes the message
5. Message is stored in `MessageStore` for retrieval
6. Message is processed based on its type (TEXT, HIGH_PRIORITY, USER_ACTION, etc.)

## Configuration

### Required Properties

```yaml
spring:
  application:
    name: consumer-service
  jms:
    # ActiveMQ connection details
    pub-sub-domain: false  # Use queues, not topics
    cache:
      level: NONE  # JMS session caching level

jms:
  # JMS provider configuration
  connection-factory: connectionFactory
  queue-name: demo.queue  # Queue to consume from
```

## Usage

### Start the Application

```bash
./gradlew :application-consumer:bootRun
```

### Test Messages

#### Send a Single Test Message

```bash
curl -X POST "http://localhost:8080/api/messages/test?messageType=TEXT&messagePayload=Hello+World"
```

#### Send Batch Test Messages

```bash
curl -X POST "http://localhost:8080/api/messages/test/batch?count=10&delayMs=100"
```

### REST API Endpoints

#### View All Messages

```bash
curl http://localhost:8080/api/messages
```

#### View Message by ID

```bash
curl http://localhost:8080/api/messages/{id}
```

#### View Messages by Type

```bash
curl http://localhost:8080/api/messages/type/TEXT
```

#### Get Message Count

```bash
curl http://localhost:8080/api/messages/count
```

#### Clear All Messages

```bash
curl -X DELETE http://localhost:8080/api/messages
```

## Message Types

- **TEXT**: Standard text messages
- **HIGH_PRIORITY**: High priority messages (stored in separate queue)
- **USER_ACTION**: User action messages
- **BATCH**: Batch processing messages
- **RAW**: Raw/unparsed messages

## Dependencies

- Spring Boot Starter JMS
- ActiveMQ
- Jackson (for JSON deserialization)
- Lombok (optional)

## TODO Items

The application includes several TODO items marked with `// TODO(human)` for you to implement:

1. **Message Processing Logic** (`ConsumerService`):
   - Text-specific processing
   - High-priority message handling
   - User action processing

2. **Error Handling** (`MessageListener`, `ConsumerService`):
   - Retry logic
   - Dead letter queue integration
   - Error logging and recovery

3. **JSON Parsing Fallback** (`MessageListener`):
   - Better handling of malformed JSON
   - Message validation enhancement

4. **Metrics and Monitoring**:
   - Add Prometheus metrics
   - Implement logging and tracing

## Learning Notes

`★ Insight ──────────────────`
**Separation of Concerns**: The consumer is designed to separate JMS handling from business logic. The `MessageListener` only handles JMS concerns (connection, message reception), while `ConsumerService` focuses on business processing.

**JSON Deserialization**: Using Jackson's `ObjectMapper` provides type-safe JSON parsing with built-in error handling for malformed JSON.

**In-Memory Storage**: `MessageStore` demonstrates a simple in-memory storage pattern that's useful for demos and testing, but would be replaced with a real database (PostgreSQL, MySQL, etc.) in production.
`───────────────────────────`

## Running Tests

```bash
./gradlew :application-consumer:test
```

## Building the Application

```bash
./gradlew :application-consumer:build
```
