# Spring-Kotlin MQ Demo: Consumer Application

## Overview

This consumer application demonstrates how to receive and process messages from a JMS (Java Message Service) message queue using Spring Boot and Kotlin.

## Architecture

### Core Components

1. **MessageListener** (`listener/MessageListener.kt`)
   - Receives messages from the configured JMS queue/topic
   - Deserializes JSON payloads using Jackson
   - Delegates processing to ConsumerService
   - Handles errors gracefully with logging

2. **ConsumerService** (`service/ConsumerService.kt`)
   - Orchestrates message processing
   - Stores processed messages in MessageStore
   - Provides statistics and metrics
   - Coordinates with other services

3. **MessageStore** (`service/MessageStore.kt`)
   - Thread-safe in-memory message storage
   - Supports filtering by type, source, and pagination
   - Tracks message metadata (timestamp, priority, correlation ID)
   - Provides statistics and counting

4. **ConsumerController** (`controller/ConsumerController.kt`)
   - REST API endpoints for message retrieval
   - Exposes stored messages via HTTP GET requests
   - Supports filtering and pagination
   - Returns DTOs for JSON serialization

5. **TestController** (`controller/TestController.kt`)
   - Test endpoint for manual verification
   - Sends test messages to the queue
   - Useful for development and debugging

## Configuration

### Key Properties

```properties
jms.queue-name=demo.queue
spring.jms.listener.concurrency=1-5
spring.application.name=consumer-app
server.port=8082
```

### Dependency Configuration

- **Spring Boot Starter AMQP** for JMS support
- **Kotlin Coroutines** for asynchronous processing
- **Jackson** for JSON serialization
- **Spring Boot Starter Test** for testing

## API Endpoints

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

## Features

### Thread Safety

- Uses `CopyOnWriteArrayList` for concurrent access
- Atomic counters for unique ID generation
- Synchronized access where needed

### Error Handling

- Comprehensive error logging
- Graceful fallback for parsing failures
- JMS resource cleanup

### Monitoring

- Detailed logging at different levels (DEBUG, INFO, WARN, ERROR)
- Statistics tracking via API endpoints
- Performance metrics available

## Deployment

### Running the Application

```bash
# Build
./gradlew :application-consumer:build

# Run with Gradle
./gradlew :application-consumer:bootRun

# Run JAR
java -jar application-consumer/build/libs/*.jar
```

### Environment Requirements

- Java 17 or higher
- Active JMS broker (ActiveMQ, RabbitMQ, etc.)
- Network access to message broker

## Testing

### Unit Tests

- MessageStore functionality
- Controller endpoint testing
- Service layer logic
- Thread safety verification

### Integration Tests

- Message listener receiving messages
- API endpoint responses
- End-to-end message flow

## Future Enhancements

### Planned Features

1. **Persistent Storage**: Replace in-memory store with database
2. **Message Dead Letter Queue**: Handle failed message processing
3. **Retry Mechanism**: Automatic retry for transient failures
4. **Rate Limiting**: Prevent overwhelming the consumer
5. **Metrics Export**: Prometheus/Grafana integration
6. **Message Acknowledgment**: Manual vs auto acknowledgment
7. **Batch Processing**: Handle multiple messages per batch

### Architecture Improvements

1. **Spring Cloud Stream**: Switch to reactive messaging
2. **Sagas Pattern**: Handle complex workflows
3. **Event Sourcing**: Persist message state changes
4. **Circuit Breaker**: Fail fast on service degradation

## Troubleshooting

### Common Issues

1. **Connection Refused**
   - Verify JMS broker is running
   - Check queue name configuration
   - Ensure network connectivity

2. **Unresolved Messages**
   - Verify message format matches expected JSON schema
   - Check for malformed payloads
   - Review error logs for parsing issues

3. **High Memory Usage**
   - Implement message expiration
   - Add size limits
   - Consider database persistence

## References

- [Spring JMS Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/jms.html)
- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [ActiveMQ Documentation](https://activemq.apache.org/components/classic/documentation)
