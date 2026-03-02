#!/bin/bash
# Quick script to test end-to-end messaging

echo "🔍 Step 1: Starting consumer..."
cd application-consumer
./gradlew bootRun > /tmp/consumer.log 2>&1 &
CONSUMER_PID=$!
echo "Consumer PID: $CONSUMER_PID"

echo "⏳ Waiting for consumer to start..."
for i in {1..20}; do
    if curl -s http://localhost:8082/api/health > /dev/null 2>&1; then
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
    if curl -s http://localhost:8081/api/health > /dev/null 2>&1; then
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
MESSAGE_COUNT=$(curl -s http://localhost:8082/api/messages | jq '. | length' 2>/dev/null || echo "0")
echo "✅ Messages in consumer: $MESSAGE_COUNT"

echo "🔍 Step 5: Shutting down applications..."
kill $CONSUMER_PID $PRODUCER_PID 2>/dev/null || true
wait $CONSUMER_PID $PRODUCER_PID 2>/dev/null || true

echo "✅ Test complete! Check logs in /tmp/consumer.log and /tmp/producer.log"