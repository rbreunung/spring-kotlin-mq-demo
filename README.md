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

### Run the Producer Application

```bash
cd application-producer
../gradlew bootRun
```

The producer application will start on port 8081.

### Run the Consumer Application

In a separate terminal:

```bash
cd application-consumer
../gradlew bootRun
```

The consumer application will start on port 8082.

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

1. Access `http://localhost:61616/` (ActiveMQ default)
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

## License

This project is for educational purposes.

## Author

de.antrophos.demo.spring

---

**Note**: This project uses embedded ActiveMQ for demonstration purposes. In production, configure connection to a separate JMS broker.
