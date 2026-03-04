# Spring Kotlin MQ Demo

A demonstration project showcasing Spring Boot, Kotlin, and JMS (Java Message Service) for asynchronous message processing.

## Architecture

This project follows a modular architecture with three main modules:

```plain
spring-kotlin-mq-demo/
├── shared/                      # Shared code between producer and consumer
│   └── src/main/kotlin/.../shared/
│       ├── model/
│       │   └── MQMessage.kt    # Shared message model
│       └── config/
│           └── JMSConfig.kt    # Shared JMS configuration
├── application-producer/        # Spring Boot application that produces messages
├── application-consumer/        # Spring Boot application that consumes messages
└── build.gradle.kts            # Root project configuration
```

## Features

- **Multi-module Gradle project**: Modular architecture for separation of concerns
- **Shared code**: Common message models and JMS configuration
- **Message production**: REST API endpoints to send messages
- **Message consumption**: Asynchronous message listeners
- **Embedded ActiveMQ**: Built-in JMS broker for testing and development
- **Kotlin**: Modern, concise, and type-safe code

## Prerequisites

- Java 17 or higher
- Gradle 8.x or higher
- IDE with Kotlin support (IntelliJ IDEA, VS Code, etc.)

## Getting Started

### Build the project

```bash
./gradlew build
```

The project builds successfully with unit tests for:

- Message creation and validation
- Basic logic tests

Note: Spring Boot integration tests require careful configuration to avoid configuration binding issues. See the [Troubleshooting](#troubleshooting) section for details.

### Important: Configuration for Shared Broker

**This is a common issue**: Each Spring Boot application creates its own separate ActiveMQ broker instance. To enable message delivery between producer and consumer, both applications must be configured to use the **same broker URL**.

Both `application-producer/src/main/resources/application.yaml` and `application-consumer/src/main/resources/application.yaml` must have:

```yaml
spring:
  activemq:
    broker-url: vm://localhost?broker.persistent=false
    pool:
      enabled: false
    user: null
    password: null
```

The `vm://localhost` URL creates a shared in-memory broker. The `broker.persistent=false` parameter ensures the broker does not persist data across restarts.

### Run the Applications

**Start the consumer first** (it will start listening to the queue):

```bash
cd application-consumer
../gradlew bootRun
```

The consumer application will start on port 8082.

**Start the producer in a separate terminal**:

```bash
cd application-producer
../gradlew bootRun
```

The producer application will start on port 8081.

**Alternative**: If you need to change the ports, update the `server.port` configuration in each application's `application.yaml` file.

### Using the Web UIs

Both the producer and consumer have web interfaces for easier interaction:

**Producer Web UI:**

- Access: <http://localhost:8081/>
- Purpose: Send messages to the JMS queue
- Features: Multiple message types, priority levels, correlation IDs, message history

**Consumer Web UI:**

- Access: <http://localhost:8082/>
- Purpose: View received messages from the queue
- Features: Real-time message history, statistics, copy correlation IDs, auto-refresh

**To use both UIs:**

1. Start the consumer first (it will start listening to the queue)
2. Start the producer
3. Use the producer UI to send messages
4. Refresh the consumer UI to see received messages
5. The consumer UI automatically refreshes every 5 seconds

## Usage

### Sending Messages via REST API

**Send a simple text message:**

```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '"Hello from producer!"'
```

**Send a structured message:**

```bash
curl -X POST http://localhost:8081/api/messages/send/structured \
  -H "Content-Type: application/json" \
  -d '{
    "type": "USER_ACTION",
    "payload": "User clicked button",
    "correlationId": "correlation-123",
    "priority": 5
  }'
```

**Send a high priority message:**

```bash
curl -X POST http://localhost:8081/api/messages/send/high-priority \
  -H "Content-Type: application/json" \
  -d '"Urgent task notification!"'
```

**Health check:**

```bash
curl http://localhost:8081/api/messages/health
```

### Viewing Messages

You can view the ActiveMQ broker's Web Console:

1. Access `http://localhost:8161/` (ActiveMQ default web console)
2. Use default credentials: `admin` / `admin`

## Project Structure

### Shared Module

- **MQMessage.kt**: Defines the message structure with metadata
- **JMSConfig.kt**: Shared JMS configuration for queue and topic names

### Producer Module

- **ProducerApplication.kt**: Main application entry point
- **ProducerConfig.kt**: JMS template configuration for sending messages
- **ProducerService.kt**: Service layer for message creation and sending
- **ProducerController.kt**: REST controller with endpoints for message production

### Consumer Module

- **ConsumerApplication.kt**: Main application entry point
- **ConsumerConfig.kt**: JMS listener container factory configuration
- **ConsumerService.kt**: Service layer for message processing logic
- **MessageListener.kt**: Asynchronous message listener with @JmsListener

## Learning Resources

- [Spring Boot JMS Documentation](https://docs.spring.io/spring-framework/reference/integration/jms.html)
- [ActiveMQ User Guide](https://activemq.apache.org/components/classic/documentation)
- [Kotlin Programming Language](https://kotlinlang.org/)
- [Gradle Multi-Project Build Guide](https://docs.gradle.org/current/userguide/multi_project_builds.html)

## Customization

### Add New Message Types

1. Update `MQMessage` model in shared module
2. Add message type handling in `ProducerService`
3. Add message processing logic in `ConsumerService`

### Configure Different Queues

Edit `JMSConfig.kt` in the shared module to change queue/topic names.

### Adjust Listener Concurrency

Modify `application-consumer/src/main/resources/application.yaml`:

```yaml
spring.jms.listener:
  concurrency: 5-15
  max-concurrency: 20
```

## Testing

Run tests for all modules:

```bash
./gradlew test
```

Run tests for specific modules:

```bash
./gradlew :application-producer:test
./gradlew :application-consumer:test
```

### Test Troubleshooting

#### Test Configuration Binding Error

If you encounter a `NumberFormatException` during test execution with Spring Boot integration tests, it's likely due to Spring's auto-configuration trying to bind configuration properties that can't be converted to numbers.

**Solution**: Use unit tests instead of integration tests for now. The project includes simplified unit tests that don't require a full Spring context:

```kotlin
// application-producer/src/test/kotlin/.../producer/ProducerServiceTest.kt
class ProducerServiceTest {
    @Test
    fun testMessageCreation() {
        val message = MQMessage(
            id = "test-id-1",
            messageType = "TEST",
            payload = "Test payload",
            timestamp = java.time.LocalDateTime.now()
        )
        // assertions...
    }
}
```

For integration testing with Spring Boot, ensure your `application.yaml` uses valid configurations for all numeric properties and avoid ranges like `3-10` when they conflict with configuration binding.

## License

This project is for educational purposes.

## Author

de.antrophos.demo.spring

## Troubleshooting

### Configuration Binding Issues

If you encounter `NumberFormatException` during Spring Boot test execution, it's likely due to configuration property binding. Common causes include:

1. **Numeric configuration properties**: Ensure all configuration properties use appropriate types
2. **Spring Boot auto-configuration**: Some auto-configurations may try to bind properties that don't exist
3. **Test environment**: Integration tests require the full Spring context which can trigger configuration loading

**Solution**: Use unit tests instead of integration tests for basic functionality. The project includes simple unit tests that don't require the full Spring context.

Example of working unit test:

```kotlin
class MessageListenerTest {
    @Test
    fun testValidateMessage() {
        val message = MQMessage(...)
        assert(message.payload.isNotBlank())
    }
}
```

### ActiveMQ Not Starting

If you encounter issues with embedded ActiveMQ:

1. Check if port 61616 is already in use
2. Verify Java version (Java 17+ required)
3. Ensure ActiveMQ dependency is in `build.gradle.kts`

```kotlin
implementation("org.springframework.boot:spring-boot-starter-activemq")
```

### Message Not Reaching Consumer

**Common Issue**: Messages are not being delivered from producer to consumer.

**Causes and Solutions**:

1. **Different Broker Instances**: Each Spring Boot application creates its own separate ActiveMQ broker.
   - **Solution**: Ensure both `application-producer/src/main/resources/application.yaml` and `application-consumer/src/main/resources/application.yaml` have the same broker configuration:
     ```yaml
     spring:
       activemq:
         broker-url: vm://localhost?broker.persistent=false
     ```

2. **Consumer Not Running**: The consumer must be started and listening before messages are sent.
   - **Solution**: Start the consumer application first, then start the producer.

3. **Wrong Queue Name**: The queue name must match between producer and consumer.
   - **Solution**: Both applications must use the same queue name (default: `demo.queue`).

4. **Network Issues**: If using an external broker, check firewall and network connectivity.
   - **Solution**: Ensure both applications can connect to the broker.

**Testing Message Delivery**:

After starting both applications, send a test message from the producer:

```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"message":"Test message"}'
```

Check if the consumer received the message:

```bash
curl http://localhost:8082/api/messages
```

The response should include the received message in JSON format.

---

**Note**: This project uses embedded ActiveMQ for demonstration purposes. In production, configure connection to a separate JMS broker.
