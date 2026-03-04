# Spring Boot Kotlin MQ Demo - Testing Guidelines

## Overview

This document provides guidelines for writing and maintaining tests for the Spring Boot application with JMS messaging.

## Test Organization

### 1. Unit Tests

Unit tests should focus on individual components in isolation, using mocks for dependencies.

**Location**: `src/test/kotlin/[package]`

**Example**:

```kotlin
@WebMvcTest(ConsumerController::class)
class ConsumerControllerTest {
    @MockBean
    private lateinit var messageStore: MessageStore

    @Test
    fun `testGetAllMessages returns empty list when no messages`() {
        // Test logic
    }
}
```

**Best Practices**:

- Use `@WebMvcTest` for controller tests
- Use `@MockBean` to mock external dependencies
- Keep tests fast (unit tests should complete in <100ms)
- Test single responsibility per method

### 2. Integration Tests

Integration tests verify that components work together with Spring context.

**Location**: `src/test/kotlin/[package]`

**Example**:

```kotlin
@SpringBootTest
@ActiveProfiles("test")
class MessageListenerTest {
    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var consumerService: ConsumerService

    @Test
    fun `context loads successfully`() {
        assertThat(objectMapper).isNotNull
    }
}
```

**Best Practices**:

- Use `@SpringBootTest` for full context
- Use `@ActiveProfiles("test")` for test-specific configuration
- Test with real Spring beans (not mocks)
- Enable `@AutoConfigureMockMvc` for REST API testing

### 3. Test Configuration

**Test Resources**: `src/test/resources/application-test.yaml`

```yaml
spring:
  activemq:
    broker-url: vm://localhost?broker.persistent=false
  jms:
    queue-name: test.queue
logging:
  level:
    de.antrophos.demo.spring.mq_demo: DEBUG
```

## JMS Testing

### MessageListener Testing

When testing JMS listeners:

1. **Use mocks for external JMS dependencies**

```kotlin
val mockSession = mock(Session::class.java)
val mockDestination = mock(Destination::class.java)
val mockTextMessage = mock(TextMessage::class.java)
```

2. **Test JSON deserialization**

```kotlin
val jsonMessage = objectMapper.writeValueAsString(testMessage)
`when`(mockTextMessage.text).thenReturn(jsonMessage)
```

3. **Verify message processing**

```kotlin
listener.onMessage(mockTextMessage, mockSession, mockDestination)
verify(consumerService).processMessage(testMessage)
```

### MessageStore Testing

Test the in-memory message store:

```kotlin
@Test
fun `testMessageStore stores messages with correct metadata`() {
    val originalMessage = MQMessage.create(messageType = "TEST", payload = "Test")
    val stored = messageStore.storeMessage(originalMessage, "test.queue")

    assertEquals("TEST", stored.messageType)
    assertEquals("test.queue", stored.source)
}
```

## ConsumerController Testing

### REST API Testing

```kotlin
@SpringBootTest
@ActiveProfiles("test")
class ConsumerControllerTest {
    @Autowired
    private lateinit var messageStore: MessageStore

    @Test
    fun `testGetAllMessages returns empty list when no messages`() {
        val result = messageStore.getAllMessages()
        assertEquals(0, result.size)
    }
}
```

### Best Practices

1. **Test endpoint responses**

```kotlin
val result = messageStore.getAllMessages()
assertEquals(3, result.size)
```

2. **Test error handling**

```kotlin
val result = messageStore.getMessageById("non-existent-id")
assertEquals(null, result)
```

3. **Clear state between tests**

```kotlin
@BeforeEach
fun setup() {
    messageStore.clearMessages()
}
```

## Test Naming Conventions

Use descriptive test names:

```kotlin
@Test
fun `testGetAllMessages returns empty list when no messages`() {
    // Test description
}
```

- Use backticks for test names
- Start with "test" prefix (optional)
- Describe the scenario and expected behavior

## Assertions

Use AssertJ for fluent assertions:

```kotlin
import org.assertj.core.api.Assertions.assertThat

// Instead of
assertEquals(expected, actual)

// Use
assertThat(actual).isEqualTo(expected)
```

## Common Test Patterns

### Mock Setup

```kotlin
@BeforeEach
fun setup() {
    reset(consumerService)
    messageStore.clearMessages()
}
```

### Cleanup

```kotlin
@AfterEach
fun cleanup() {
    messageStore.clearMessages()
}
```

### Test Data Creation

```kotlin
val testMessage = MQMessage.create(messageType = "TEST", payload = "Test payload")
```

## Running Tests

### Run all tests

```bash
./gradlew test
```

### Run specific test class

```bash
./gradlew test --tests MessageListenerTest
```

### Run specific test method

```bash
./gradlew test --tests MessageListenerTest.testContextLoads
```

### Run tests with coverage

```bash
# Note: JaCoCo plugin is not currently configured in build.gradle.kts
# Add 'jacoco' plugin to enable: ./gradlew test jacocoTestReport
./gradlew test
```

## Coverage Requirements

- Aim for **70%+** overall coverage
- Aim for **80%+** for business logic
- Aim for **60%+** for utility classes

## Troubleshooting

### JMS Connection Failed

- Ensure `application-test.yaml` is properly configured
- Check `jms.queue-name` property
- Verify Spring Boot version compatibility with JMS API

### Mock Issues

- Use `lenient()` for optional mocks
- Reset mocks in `@BeforeEach`
- Verify mock interactions in `@AfterEach`

### Test Flakiness

- Avoid sleeping in tests
- Use assertions to verify state
- Clear state between tests
- Don't rely on external services

## Dependencies

```kotlin
// Test dependencies
testImplementation("org.springframework.boot:spring-boot-starter-test")
testImplementation("org.springframework.boot:spring-boot-starter-web")
testImplementation("org.springframework.boot:spring-boot-starter-jms")
testImplementation("org.springframework.boot:spring-boot-starter-activemq")
testImplementation("com.fasterxml.jackson.module:jackson-module-kotlin")
testImplementation("org.mockito:mockito-core")
testImplementation("org.assertj:assertj-core")
```

## Additional Resources

- [Spring Boot Testing Guide](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [ActiveMQ Spring Boot Starter](https://jms-mqtt.github.io/spring-boot-starter-activemq/)
