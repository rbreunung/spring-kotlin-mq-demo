package de.antrophos.demo.spring.mq_demo.consumer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

/**
 * Unit tests for MessageStore
 * Tests message storage, retrieval, filtering, and thread safety
 */
class MessageStoreTest {

	private lateinit var messageStore: MessageStore

	@BeforeEach
	fun setup() {
		messageStore = MessageStore()
	}

	@AfterEach
	fun cleanup() {
		messageStore.clearMessages()
	}

	@Test
	fun `testStoreMessage adds message and returns stored message`() {
		// Arrange
		val message = MQMessage.create(
			messageType = "TEST",
			payload = "Test payload"
		)

		// Act
		val stored = messageStore.storeMessage(message, "test.queue")

		// Assert
		assertNotNull(stored)
		assertEquals("TEST", stored.messageType)
		assertEquals("Test payload", stored.payload)
		assertEquals("test.queue", stored.source)
		assertNotNull(stored.timestamp)
	}

	@Test
	fun `testGetAllMessages returns all stored messages`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")
		val msg3 = MQMessage.create(messageType = "TYPE1", payload = "Payload 3")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")
		messageStore.storeMessage(msg3, "queue1")

		// Act
		val allMessages = messageStore.getAllMessages()

		// Assert
		assertEquals(3, allMessages.size)
		assertTrue(allMessages.any { it.messageType == "TYPE1" })
		assertTrue(allMessages.any { it.messageType == "TYPE2" })
	}

	@Test
	fun `testGetMessagesByType filters by message type`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TEXT", payload = "Text message")
		val msg2 = MQMessage.create(messageType = "IMAGE", payload = "Image message")
		val msg3 = MQMessage.create(messageType = "TEXT", payload = "Another text message")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")
		messageStore.storeMessage(msg3, "queue1")

		// Act
		val textMessages = messageStore.getMessagesByType("TEXT")

		// Assert
		assertEquals(2, textMessages.size)
		assertTrue(textMessages.all { it.messageType == "TEXT" })
	}

	@Test
	fun `testGetMessagesBySource filters by source`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")
		val msg3 = MQMessage.create(messageType = "TYPE3", payload = "Payload 3")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue1")
		messageStore.storeMessage(msg3, "queue2")

		// Act
		val queue1Messages = messageStore.getMessagesBySource("queue1")

		// Assert
		assertEquals(2, queue1Messages.size)
		assertTrue(queue1Messages.all { it.source == "queue1" })
	}

	@Test
	fun `testGetMessageById retrieves specific message`() {
		// Arrange
		val originalMessage = MQMessage.create(messageType = "TEST", payload = "Test payload")
		val stored = messageStore.storeMessage(originalMessage, "test.queue")

		// Act
		val retrieved = messageStore.getMessageById(stored.id)

		// Assert
		assertNotNull(retrieved)
		assertEquals(stored.id, retrieved?.id)
		assertEquals(stored.messageId, retrieved?.messageId)
		assertEquals("Test payload", retrieved?.payload)
	}

	@Test
	fun `testGetMessageById returns null for non-existent id`() {
		// Act
		val retrieved = messageStore.getMessageById("non-existent-id")

		// Assert
		assertNull(retrieved)
	}

	@Test
	fun `testGetMessageCount returns correct count`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")
		val msg3 = MQMessage.create(messageType = "TYPE3", payload = "Payload 3")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")
		messageStore.storeMessage(msg3, "queue1")

		// Act
		val count = messageStore.getMessageCount()

		// Assert
		assertEquals(3, count)
	}

	@Test
	fun `testClearMessages removes all messages`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")

		assertEquals(2, messageStore.getMessageCount())

		// Act
		messageStore.clearMessages()

		// Assert
		assertEquals(0, messageStore.getMessageCount())
		assertTrue(messageStore.getAllMessages().isEmpty())
	}

	@Test
	fun `testGetRecentMessages supports pagination`() {
		// Arrange
		for (i in 1..25) {
			val message = MQMessage.create(
				messageType = "TYPE${i % 5}",
				payload = "Payload $i"
			)
			messageStore.storeMessage(message, "queue1")
		}

		// Act
		val firstPage = messageStore.getRecentMessages(page = 0, pageSize = 5)
		val secondPage = messageStore.getRecentMessages(page = 1, pageSize = 5)

		// Assert
		assertEquals(5, firstPage.size)
		assertEquals(5, secondPage.size)
	}

	@Test
	fun `testGetRecentMessages respects pageSize limit`() {
		// Arrange
		for (i in 1..10) {
			val message = MQMessage.create(messageType = "TYPE1", payload = "Payload $i")
			messageStore.storeMessage(message, "queue1")
		}

		// Act
		val allMessages = messageStore.getRecentMessages(page = 0, pageSize = 5)

		// Assert
		assertEquals(5, allMessages.size)
	}

	@Test
	fun `testStoredMessage contains correct metadata`() {
		// Arrange
		val correlationId = "correlation-123"
		val originalMessage = MQMessage.create(
			messageType = "TEST",
			payload = "Test payload",
			correlationId = correlationId,
			priority = 5
		)
		val stored = messageStore.storeMessage(originalMessage, "test.queue")

		// Act & Assert
		assertEquals("TEST", stored.messageType)
		assertEquals("Test payload", stored.payload)
		assertEquals(5, stored.priority)
		assertEquals(correlationId, stored.correlationId)
		assertEquals("test.queue", stored.source)
		assertNotNull(stored.timestamp)
		assertNotNull(stored.id)
	}

	@Test
	fun `testConcurrentAccess is thread-safe`() = runBlocking {
		// Arrange
		val threadCount = 10
		val messagesPerThread = 5
		val messages = mutableListOf<MQMessage>()
		val storedMessages = mutableListOf<StoredMessage>()

		// Create messages
		repeat(threadCount) { i ->
			repeat(messagesPerThread) { j ->
				val message = MQMessage.create(
					messageType = "TYPE${i}",
					payload = "Payload ${i}-${j}"
				)
				messages.add(message)
			}
		}

		// Act - Concurrently store messages from multiple threads
		val threads = messages.map { message ->
			Thread {
				val sourceIndex = message.messageType.last().code % 3
				val stored = messageStore.storeMessage(message, "queue$sourceIndex")
				synchronized(storedMessages) {
					storedMessages.add(stored)
				}
			}
		}

		threads.forEach { it.start() }
		threads.forEach { it.join() }

		// Assert
		assertEquals(messages.size, storedMessages.size)
		assertEquals(messages.size, messageStore.getMessageCount())
		assertTrue(messageStore.getAllMessages().size >= messages.size)
	}

	@Test
	fun `testStoreMessage generates unique ids`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TEST", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TEST", payload = "Payload 2")
		val msg3 = MQMessage.create(messageType = "TEST", payload = "Payload 3")

		// Act
		val stored1 = messageStore.storeMessage(msg1, "queue1")
		val stored2 = messageStore.storeMessage(msg2, "queue2")
		val stored3 = messageStore.storeMessage(msg3, "queue3")

		// Assert
		assertNotEquals(stored1.id, stored2.id)
		assertNotEquals(stored2.id, stored3.id)
		assertNotEquals(stored1.id, stored3.id)
	}
}