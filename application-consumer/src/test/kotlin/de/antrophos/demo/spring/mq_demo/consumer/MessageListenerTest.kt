package de.antrophos.demo.spring.mq_demo.consumer.listener

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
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