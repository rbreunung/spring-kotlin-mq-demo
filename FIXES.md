# Fixes and Enhancements

## Summary

This document describes the broker configuration fix for JMS message delivery between producer and consumer applications.

**Issue Identified**: Each Spring Boot application creates its own separate ActiveMQ broker instance, preventing messages from being delivered between applications.

**Solution**: Configure both applications to use the same broker URL using `vm://localhost?broker.persistent=false`.
3. **Broker Configuration Issue**: Fixed critical configuration issue where applications created separate broker instances

## Changes Made

### Configuration Fix

**Problem**: When using `spring.activemq.in-memory: true`, each Spring Boot application creates its own separate ActiveMQ broker instance. This means the producer and consumer are communicating with different brokers, preventing message delivery.

**Solution**: Update both `application-producer/src/main/resources/application.yaml` and `application-consumer/src/main/resources/application.yaml` to use the same broker URL:

```yaml
spring:
  activemq:
    broker-url: vm://localhost?broker.persistent=false
    pool:
      enabled: false
    user: null
    password: null
```

**Why This Works**:
- `vm://localhost` uses a virtual machine broker URL that creates a shared in-memory broker
- The `broker.persistent=false` parameter ensures the broker does not persist data across restarts
- When both applications use this same URL, they connect to the same broker instance

### Files Modified

1. **application-producer/src/main/resources/application.yaml**
   - Changed from `in-memory: true` to `broker-url: vm://localhost?broker.persistent=false`

2. **application-consumer/src/main/resources/application.yaml**
   - Changed from `in-memory: true` to `broker-url: vm://localhost?broker.persistent=false`

3. **README.md**
   - Updated "Getting Started" section with broker configuration details
   - Added "Message Not Reaching Consumer" troubleshooting section with specific causes and solutions

4. **FIXES.md** (this file)
   - Updated to document the broker configuration issue and solution

## How to Use

### 1. Start the Consumer First

```bash
cd application-consumer
../gradlew bootRun
```

The consumer will start on port 8082 and begin listening to the queue.

### 2. Start the Producer

```bash
cd application-producer
../gradlew bootRun
```

The producer will start on port 8081.

### 3. Send Messages via Producer Web UI

1. Open http://localhost:8081/ in your browser
2. Use the message sending forms:
   - Simple text message
   - Structured message with type, payload, correlation ID, priority
   - High priority message
3. View success/error feedback in the response area
4. See messages in the message history

### 4. View Received Messages via Consumer Web UI

1. Open http://localhost:8082/ in your browser
2. The consumer UI automatically loads and refreshes every 5 seconds
3. View all received messages in the history
4. See statistics at the bottom
5. Use refresh button to manually check for new messages
6. Use clear button to remove all messages

### 5. Test End-to-End

1. Send a message from the producer UI
2. Wait 1-2 seconds for the consumer to receive it
3. Refresh the consumer UI or wait for auto-refresh
4. See the message appear in the consumer history
5. Verify all message details (timestamp, type, payload, priority)

## Technical Details

### Message Flow

```
Producer (8081) → JMS Queue → Consumer (8082)
    |                 |               |
    | Send message    | Store message | Listen & Process
    v                 v               v
    REST API         ActiveMQ        @JmsListener
```

### API Endpoints

**Producer API (8081):**
- `POST /api/messages/send` - Send simple text message
- `POST /api/messages/send/structured` - Send structured message
- `POST /api/messages/send/high-priority` - Send high priority message
- `GET /api/messages/health` - Health check endpoint

**Consumer API (8082):**
- `GET /api/messages` - Get all received messages
- `DELETE /api/messages` - Clear all messages

### Auto-Refresh

The consumer UI automatically refreshes every 5 seconds using `setInterval`. Users can also manually refresh using the "Refresh Messages" button.

## Troubleshooting

### Messages Not Receiving Between Applications

**Symptoms**: Producer sends messages successfully, but consumer shows no messages.

**Common Causes**:

1. **Different Broker Instances (Most Common)**
   - **Symptom**: Producer and consumer running separately with no message delivery
   - **Solution**: Ensure both `application.yaml` files have the same broker configuration:
     ```yaml
     spring:
       activemq:
         broker-url: vm://localhost?broker.persistent=false
     ```

2. **Consumer Not Started First**
   - **Symptom**: Consumer is not running when producer sends messages
   - **Solution**: Always start the consumer application first, then start the producer

3. **Wrong Queue Name**
   - **Symptom**: Consumer not receiving messages
   - **Solution**: Both applications must use the same queue name (default: `demo.queue`)

4. **Port Conflicts**
   - **Symptom**: Applications fail to start
   - **Solution**: Check and kill processes using ports 8081 and 8082, or update the `server.port` configuration in each application's `application.yaml`

### Testing Message Delivery

After starting both applications, verify message delivery:

1. Send a test message from the producer:
   ```bash
   curl -X POST http://localhost:8081/api/messages/send \
     -H "Content-Type: application/json" \
     -d '{"message":"Test message"}'
   ```

2. Check if the consumer received the message:
   ```bash
   curl http://localhost:8082/api/messages
   ```

3. The response should include the received message in JSON format.

**Expected Output**:
```json
[
  {
    "id": "MSG-1",
    "messageId": "5ea9eac1-bf58-4740-a687-d73ce852021d",
    "messageType": "TEXT",
    "payload": "Test message",
    "priority": 0,
    "correlationId": null,
    "source": "demo.queue",
    "timestamp": "2026-02-27T10:27:25.5727476"
  }
]
```

### Web UI Not Loading

1. Check if the service is running
2. Verify correct port (8081 for producer, 8082 for consumer)
3. Check browser console for errors
4. Ensure static resources are accessible

### High Priority Messages Not Processing First

This is expected behavior. ActiveMQ FIFO queue ensures messages are processed in the order they were sent. High priority messages are prioritized but still follow the queue ordering.

## Files Created/Modified

### Created:
- `application-consumer/src/main/kotlin/.../consumer/controller/WebController.kt`
- `application-consumer/src/main/resources/static/index.html`
- `application-consumer/src/main/resources/static/css/style.css`
- `application-consumer/src/main/resources/static/js/app.js`
- `FIXES.md` (this file)

### Modified:
- `application-producer/src/main/resources/application.yaml` - Changed broker configuration from `in-memory: true` to `broker-url: vm://localhost?broker.persistent=false`
- `application-consumer/src/main/resources/application.yaml` - Changed broker configuration from `in-memory: true` to `broker-url: vm://localhost?broker.persistent=false`
- `README.md` - Added broker configuration details in "Getting Started" section and expanded troubleshooting section
- `FIXES.md` (this file) - Updated to document the broker configuration issue and solution

## Next Steps

To further enhance the demo:
1. Add message filtering/search functionality
2. Implement real-time WebSocket updates
3. Add message persistence with a database
4. Create message replay functionality
5. Add visual graphs for message statistics
6. Implement different message types with specialized handling

Enjoy exploring JMS with Spring Boot and Kotlin!