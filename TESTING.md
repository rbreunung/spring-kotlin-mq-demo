# End-to-End Testing Guide

This guide provides comprehensive instructions for testing the Spring Boot JMS messaging system end-to-end.

## Prerequisites

- Java 17 or higher
- Gradle (for building and running)
- No existing ActiveMQ broker running (the project uses an embedded broker)
- Access to command line or curl

## Quick Start Testing

### Option 1: Command Line (Recommended)

**Step 1: Start Consumer First**
The consumer must be running and listening before messages are sent.

```bash
cd application-consumer
../gradlew bootRun
```

Wait for logs showing: `Started ConsumerApplication in X.XXX seconds`

**Step 2: Start Producer**
Open a new terminal window:

```bash
cd application-producer
../gradlew bootRun
```

Wait for logs showing: `Started ProducerApplication in X.XXX seconds`

**Step 3: Send a Test Message**

```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"message":"Hello World from CLI!"}'
```

**Step 4: Verify Message in Consumer UI**
Open http://localhost:8082/ in your browser. You should see the message in the message history.

**Step 5: Check Messages via API**
```bash
curl http://localhost:8082/api/messages
```

**Step 6: Shut Down Both Applications**

**For Linux/macOS users:**
```bash
# In the terminal where producer is running
curl http://localhost:8081/shutdown

# In the terminal where consumer is running
curl http://localhost:8082/shutdown
```

**For Windows users (PowerShell):**
```powershell
# In the PowerShell terminal where producer is running
Invoke-WebRequest -Method POST -Uri "http://localhost:8081/shutdown"

# In the PowerShell terminal where consumer is running
Invoke-WebRequest -Method POST -Uri "http://localhost:8082/shutdown"
```

### Option 2: Web UI Testing

**Step 1: Start Consumer**
```bash
cd application-consumer
./gradlew bootRun
```

Wait for the application to start on http://localhost:8082/

**Step 2: Start Producer**
```bash
cd ../application-producer
./gradlew bootRun
```

Wait for the application to start on http://localhost:8081/

**Step 3: Send Message via Web UI**
1. Open http://localhost:8081/ in your browser
2. Enter a message in the "Message Content" text area
3. Click "Send Message" button
4. Check the response area for success confirmation

**Step 4: Check Consumer UI**
1. Open http://localhost:8082/ in another browser tab or window
2. Messages should appear in the history section within 2-3 seconds
3. You'll see message metadata including:
   - Message type
   - Priority
   - Timestamp
   - Correlation ID

**Step 5: Stop Applications**
Click the "Stop" button in the web UI or use the shutdown endpoint via curl or PowerShell as shown above.

### Option 3: Automated Test Script

For a quick one-command test, you can use the provided test script.

**Create the script:**

Create a file named `quick-test.sh`:

```bash
#!/bin/bash
# Quick script to test end-to-end messaging

echo "🔍 Step 1: Starting consumer..."
cd application-consumer
./gradlew bootRun > /tmp/consumer.log 2>&1 &
CONSUMER_PID=$!
echo "Consumer PID: $CONSUMER_PID"

echo "⏳ Waiting for consumer to start..."
for i in {1..20}; do
    if curl -s http://localhost:8082/api/messages/health > /dev/null 2>&1; then
        echo "✅ Consumer is ready!"
        break
    fi
    sleep 1
done

echo "🔍 Step 2: Starting producer..."
cd ../application-producer
./gradlew bootRun > /tmp/producer.log 2>&1 &
PRODUCER_PID=$!
echo "Producer PID: $PRODUCER_PID"

echo "⏳ Waiting for producer to start..."
for i in {1..10}; do
    if curl -s http://localhost:8081/api/messages/health > /dev/null 2>&1; then
        echo "✅ Producer is ready!"
        break
    fi
    sleep 1
done

echo "🔍 Step 3: Sending test message..."
RESPONSE=$(curl -s -X POST http://localhost:8081/api/messages/send \
    -H "Content-Type: application/json" \
    -d '{"message":"Hello from curl test!"}')
echo "✅ Message sent: $RESPONSE"

echo "⏳ Waiting for consumer to process message..."
sleep 3

echo "🔍 Step 4: Checking consumer messages..."
MESSAGE_COUNT=$(curl -s http://localhost:8082/api/messages | jq '. | length')
echo "✅ Messages in consumer: $MESSAGE_COUNT"

echo "🔍 Step 5: Shutting down applications..."
kill $CONSUMER_PID $PRODUCER_PID 2>/dev/null || true
wait $CONSUMER_PID $PRODUCER_PID 2>/dev/null || true

echo "✅ Test complete! Check logs in /tmp/consumer.log and /tmp/producer.log"
```

**Run the test:**

1. Make the script executable:
```bash
chmod +x quick-test.sh
```

2. Run the test:
```bash
./quick-test.sh
```

**Note:** The script uses `jq` for pretty-printing. If you don't have it installed, you can remove the `| jq` part from the script.

## Testing Different Message Types

### Send Different Message Types via CLI

**Send simple text message:**
```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"message":"Simple text message"}'
```

**Send structured message with metadata:**
```bash
curl -X POST http://localhost:8081/api/messages/send/structured \
  -H "Content-Type: application/json" \
  -d '{
    "type": "USER_ACTION",
    "payload": "User clicked button",
    "priority": 5,
    "correlationId": "correlation-123"
  }'
```

**Send high priority message:**
```bash
curl -X POST http://localhost:8081/api/messages/send/high-priority \
  -H "Content-Type: application/json" \
  -d '{"message":"This is a high priority alert!"}'
```

### Verify Messages in Consumer

Check all messages received:
```bash
curl http://localhost:8082/api/messages | jq '.[] | {type, payload, priority}'
```

Check message by type:
```bash
curl http://localhost:8082/api/messages/type/TEXT | jq '.[] | .payload'
```

Get message count:
```bash
curl http://localhost:8082/api/messages/count | jq
```

## Troubleshooting

### Messages Not Appearing in Consumer

**1. Check if consumer is running and healthy:**
```bash
curl http://localhost:8082/api/messages/health
# Should return: {"status":"UP","service":"consumer"}
```

**2. Check consumer logs:**
```bash
tail -f /tmp/consumer.log
```
Look for errors related to JMS or ActiveMQ.

**3. Verify queue name configuration:**
Both applications must use the same queue name (`demo.queue`). Check the configuration files:
- `application-producer/src/main/resources/application.yaml`
- `application-consumer/src/main/resources/application.yaml`

Both should have:
```yaml
jms:
  queue-name: demo.queue
```

**4. Enable debug logging:**
Edit `application-consumer/src/main/resources/application.yaml`:
```yaml
logging:
  level:
    de.antrophos.demo.spring.mq_demo.consumer: DEBUG
    de.antrophos.demo.spring.mq_demo.shared: DEBUG
    org.springframework.jms: DEBUG
    org.apache.activemq: DEBUG
```
Restart the consumer and look for detailed JMS logs.

**5. Check if messages are being sent:**
Send a test message and check producer logs:
```bash
tail -f /tmp/producer.log
```

### Application Won't Start

**Issue: Port already in use**

Check which process is using port 8081:
```bash
# On Linux/macOS
lsof -ti:8081 | xargs kill -9

# On Windows (PowerShell)
Get-Process -Id (Get-NetTCPConnection -LocalPort 8081).OwningProcess | Stop-Process -Force
```

**Issue: Gradle daemon issues**

Stop the Gradle daemon:
```bash
./gradlew --stop
```

Rebuild the project:
```bash
./gradlew clean build
```

### Consumer Not Receiving Messages

**Issue: Consumer starts before producer**

**Solution:** Always start the consumer first, wait for it to be fully ready (check logs), then start the producer.

**Issue: Listener not started**

Check the startup logs for:
```
Started MessageListener in X.XXX seconds
```

If you don't see this, the JMS listener may not have started. Check the application configuration:
```yaml
spring.jms.listener:
  auto-startup: true
```

**Issue: Transaction rollback**

If messages are being sent but not received, there might be transaction issues. Check if both producer and consumer use transactional sessions.

### Message Format Issues

**Issue: Message not recognized**

Ensure you're sending valid JSON with the `message` field for simple messages:
```bash
curl -X POST http://localhost:8081/api/messages/send \
  -H "Content-Type: application/json" \
  -d '{"message":"Your text here"}'
```

For structured messages, use the `/send/structured` endpoint with the appropriate fields:
```bash
curl -X POST http://localhost:8081/api/messages/send/structured \
  -H "Content-Type: application/json" \
  -d '{
    "type": "USER_ACTION",
    "payload": "Description"
  }'
```

## Testing Checklist

- [ ] Consumer starts successfully on port 8082
- [ ] Producer starts successfully on port 8081
- [ ] Consumer UI shows "Status: UP" and is ready to receive messages
- [ ] Producer UI shows "Status: UP" and is ready to send messages
- [ ] Send a simple text message via CLI
- [ ] Message appears in Consumer UI within 2-3 seconds
- [ ] Message metadata is preserved (priority, correlationId)
- [ ] Send structured message with metadata
- [ ] Send high priority message
- [ ] All message types appear in Consumer UI
- [ ] Check message count endpoint
- [ ] Filter messages by type
- [ ] Clear all messages
- [ ] Shut down both applications cleanly via curl or PowerShell
- [ ] Verify shutdown endpoints return proper response
- [ ] Verify no messages remain in storage after shutdown

## API Reference

### Producer Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/messages/send` | Send simple text message |
| POST | `/api/messages/send/structured` | Send structured message with metadata |
| POST | `/api/messages/send/high-priority` | Send high-priority message (priority: 10) |
| GET | `/api/messages/health` | Health check |

### Consumer Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/messages` | Get all stored messages |
| GET | `/api/messages/{id}` | Get message by stored ID |
| GET | `/api/messages/type/{messageType}` | Filter messages by type |
| DELETE | `/api/messages` | Clear all messages |
| GET | `/api/messages/count` | Get message count |
| GET | `/api/health` | Health check |

### Shutdown Endpoints

| Service | Method | Endpoint | Description |
|---------|--------|----------|-------------|
| Producer | POST | `/shutdown` | Shutdown the producer application |
| Consumer | POST | `/shutdown` | Shutdown the consumer application |

## Expected Outcomes

✅ **Success Criteria:**
1. Messages sent from producer appear in consumer within 2-3 seconds
2. Consumer UI shows real-time message updates
3. Message metadata (priority, correlation ID, message type) is preserved
4. Both applications can be shut down cleanly via curl
5. Message order is preserved in the consumer storage
6. Multiple concurrent messages are processed correctly

## Learning Points

Understanding JMS Messaging:

1. **Queue vs Topic**: This example uses a queue (point-to-point), where each message is consumed by only one consumer.

2. **Embedded Broker**: The project uses an in-memory ActiveMQ broker (`vm://localhost`), which is perfect for development and testing but doesn't persist messages after restart.

3. **Asynchronous Listeners**: The `@JmsListener` annotation creates asynchronous listener threads that run in the background, allowing the web UI to remain responsive.

4. **Transactional Sessions**: Both producer and consumer use transactional sessions for reliability, ensuring messages are either fully sent or not at all.

5. **Message Properties**: JMS allows attaching properties (priority, correlation ID) to messages, which can be used for routing and correlation in more complex systems.

## Additional Resources

- [Spring Boot JMS Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.spring-boot-auto-configuration.jms)
- [ActiveMQ Documentation](https://activemq.apache.org/components/classic/documentation/)
- [JMS API Specification](https://docs.oracle.com/javaee/7/tutorial/jsm.htm)

## Support

If you encounter issues not covered in this guide:
1. Check the logs in `/tmp/consumer.log` and `/tmp/producer.log`
2. Verify both applications use the same queue name
3. Ensure both applications use the same broker URL (`vm://localhost`)
4. Try restarting both applications
5. Enable debug logging to see detailed message flow