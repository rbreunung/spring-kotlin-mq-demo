package de.antrophos.demo.spring.mq_demo.consumer.listener

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.consumer.listener.MessageListener
import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import jakarta.jms.Session
import jakarta.jms.TextMessage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.context.ActiveProfiles

/**
 * Integration tests for MessageListener
 * Tests JMS message processing and JSON deserialization
 */
@SpringBootTest
@ActiveProfiles("test")
class MessageListenerTest {

	@Autowired
	private lateinit var objectMapper: ObjectMapper

	@Autowired
	private lateinit var messageListener: MessageListener

	@MockBean
	private lateinit var consumerService: ConsumerService

	@Test
	fun `context loads successfully`() {
		// Verify Spring context is loaded with required beans
		assertThat(objectMapper).isNotNull
		assertThat(consumerService).isNotNull
	}

	@Test
	fun `JSON deserialization creates correct MQMessage`() {
		// Arrange
		val json = """
			{
				"id": "test-id-123",
				"timestamp": "2026-02-23T10:30:00",
				"messageType": "TEST",
				"payload": "Test payload",
				"priority": 1,
				"correlationId": "corr-123"
			}
		""".trimIndent()

		// Act
		val message = objectMapper.readValue(json, MQMessage::class.java)

		// Assert
		assertThat(message.id).isEqualTo("test-id-123")
		assertThat(message.messageType).isEqualTo("TEST")
		assertThat(message.payload).isEqualTo("Test payload")
		assertThat(message.priority).isEqualTo(1)
		assertThat(message.correlationId).isEqualTo("corr-123")
	}

	@Test
	fun `JSON deserialization handles invalid JSON with fallback`() {
		// Arrange
		val invalidJson = "{invalid json}"
		val fallbackMessage = MQMessage.create(
			messageType = "RAW",
			payload = invalidJson,
			correlationId = "fallback-test"
		)

		// Act
		val result = parseMessageWithFallback(invalidJson)

		// Assert
		assertThat(result.messageType).isEqualTo("RAW")
		assertThat(result.payload).contains("invalid json")
		assertThat(result.correlationId).contains("fallback")
	}

	@Test
	fun `onMessage delegates to ConsumerService for valid JSON`() {
		// Arrange
		val message = MQMessage.create(messageType = "TEXT", payload = "regression test payload")
		val json = objectMapper.writeValueAsString(message)
		val mockMsg = Mockito.mock(TextMessage::class.java)
		val mockSession = Mockito.mock(Session::class.java)
		Mockito.`when`(mockMsg.text).thenReturn(json)

		// Act
		messageListener.onMessage(mockMsg, mockSession)

		// Assert — inspect mock invocations to avoid Kotlin null-safety clash with Mockito matchers
		val invocations = Mockito.mockingDetails(consumerService).invocations.toList()
		assertEquals(1, invocations.size, "processMessage should be called exactly once")
		val called = invocations[0].arguments[0] as MQMessage
		assertEquals("TEXT", called.messageType)
		assertEquals("regression test payload", called.payload)
	}

	@Test
	fun `onMessage creates RAW fallback for invalid JSON`() {
		// Arrange
		val mockMsg = Mockito.mock(TextMessage::class.java)
		val mockSession = Mockito.mock(Session::class.java)
		Mockito.`when`(mockMsg.text).thenReturn("{not valid json}")

		// Act — should not throw; listener must call processMessage with RAW fallback message
		messageListener.onMessage(mockMsg, mockSession)

		// Assert — inspect mock invocations
		val invocations = Mockito.mockingDetails(consumerService).invocations.toList()
		assertEquals(1, invocations.size, "processMessage should be called exactly once")
		val called = invocations[0].arguments[0] as MQMessage
		assertEquals("RAW", called.messageType)
	}

	/**
	 * Helper method to test the fallback message creation
	 */
	private fun parseMessageWithFallback(json: String): MQMessage {
		return try {
			objectMapper.readValue(json, MQMessage::class.java)
		} catch (e: Exception) {
			MQMessage.create(
				messageType = "RAW",
				payload = json,
				correlationId = "fallback-${System.currentTimeMillis()}"
			)
		}
	}
}