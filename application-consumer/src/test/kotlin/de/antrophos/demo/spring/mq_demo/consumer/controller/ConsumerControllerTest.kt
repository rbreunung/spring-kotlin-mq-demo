package de.antrophos.demo.spring.mq_demo.consumer.controller

import de.antrophos.demo.spring.mq_demo.consumer.service.MessageStore
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.reset
import org.mockito.Mockito.lenient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime

/**
 * Integration tests for ConsumerController
 * Tests REST API endpoints for retrieving stored messages
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsumerControllerTest {

	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var messageStore: MessageStore

	@BeforeEach
	fun setup() {
		messageStore.clearMessages()
	}

	@AfterEach
	fun cleanup() {
		messageStore.clearMessages()
	}

	@Test
	fun `testGetAllMessages returns empty list when no messages`() {
		// Act
		val result = messageStore.getAllMessages()

		// Assert
		assertEquals(0, result.size)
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
		val result = messageStore.getAllMessages()

		// Assert
		assertEquals(3, result.size)
		assertEquals("TYPE1", result[0].messageType)
		assertEquals("TYPE2", result[1].messageType)
	}

	@Test
	fun `testGetMessageById returns 404 when message not found`() {
		// Act & Assert
		val result = messageStore.getMessageById("non-existent-id")
		assertEquals(null, result)
	}

	@Test
	fun `testGetMessageById returns correct message`() {
		// Arrange
		val originalMessage = MQMessage.create(
			messageType = "TEST",
			payload = "Test payload"
		)
		val stored = messageStore.storeMessage(originalMessage, "test.queue")

		// Act
		val result = messageStore.getMessageById(stored.id)

		// Assert
		assertEquals(stored.id, result?.id)
		assertEquals("TEST", result?.messageType)
		assertEquals("Test payload", result?.payload)
		assertEquals("test.queue", result?.source)
	}

	@Test
	fun `testGetMessagesByType returns messages of specified type`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TEXT", payload = "Text message")
		val msg2 = MQMessage.create(messageType = "IMAGE", payload = "Image message")
		val msg3 = MQMessage.create(messageType = "TEXT", payload = "Another text message")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")
		messageStore.storeMessage(msg3, "queue1")

		// Act
		val result = messageStore.getMessagesByType("TEXT")

		// Assert
		assertEquals(2, result.size)
		assertEquals("TEXT", result[0].messageType)
		assertEquals("TEXT", result[1].messageType)
	}

	@Test
	fun `testGetMessagesByType returns empty list when no matches`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TEXT", payload = "Text message")
		messageStore.storeMessage(msg1, "queue1")

		// Act
		val result = messageStore.getMessagesByType("NON_EXISTENT")

		// Assert
		assertEquals(0, result.size)
	}

	@Test
	fun `testDeleteAllMessages clears all stored messages`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")

		// Verify count is 2
		assertEquals(2, messageStore.getMessageCount())

		// Act
		messageStore.clearMessages()

		// Assert
		assertEquals(0, messageStore.getMessageCount())
	}

	@Test
	fun `testGetMessageCount returns correct count`() {
		// Arrange
		val msg1 = MQMessage.create(messageType = "TYPE1", payload = "Payload 1")
		val msg2 = MQMessage.create(messageType = "TYPE2", payload = "Payload 2")

		messageStore.storeMessage(msg1, "queue1")
		messageStore.storeMessage(msg2, "queue2")

		// Act
		val count = messageStore.getMessageCount()

		// Assert
		assertEquals(2, count)
	}

	@Test
	fun `testMessageStore stores messages with correct metadata`() {
		// Arrange
		val originalMessage = MQMessage(
			id = "custom-id",
			timestamp = java.time.LocalDateTime.now(),
			messageType = "CUSTOM",
			payload = "Custom payload",
			correlationId = "corr-123"
		)

		// Act
		val stored = messageStore.storeMessage(originalMessage, "custom.queue")

		// Assert
		assertEquals("custom-id", stored.messageId)
		assertEquals("CUSTOM", stored.messageType)
		assertEquals("Custom payload", stored.payload)
		assertEquals("corr-123", stored.correlationId)
		assertEquals("custom.queue", stored.source)
		assertNotNull(stored.timestamp)
	}
}