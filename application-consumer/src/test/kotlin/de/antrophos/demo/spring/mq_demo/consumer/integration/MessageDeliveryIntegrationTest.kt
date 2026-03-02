package de.antrophos.demo.spring.mq_demo.consumer.integration

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.consumer.service.MessageStore
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jms.core.JmsTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource

/**
 * End-to-end integration test verifying the full message delivery path:
 * JmsTemplate → embedded broker (vm://) → MessageListener → MessageStore
 *
 * Uses @TestPropertySource to override auto-startup=false from application-test.yaml
 * so that MessageListener is active for these tests.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = ["spring.jms.listener.auto-startup=true"])
class MessageDeliveryIntegrationTest {

	@Autowired
	private lateinit var jmsTemplate: JmsTemplate

	@Autowired
	private lateinit var messageStore: MessageStore

	@Autowired
	private lateinit var objectMapper: ObjectMapper

	@Value("\${jms.queue-name:test.queue}")
	private lateinit var queueName: String

	@BeforeEach
	fun setup() {
		messageStore.clearMessages()
	}

	@AfterEach
	fun cleanup() {
		messageStore.clearMessages()
	}

	@Test
	fun `message sent via JmsTemplate is received and stored by MessageListener`() {
		// Arrange
		val message = MQMessage.create(
			messageType = "TEXT",
			payload = "integration test payload"
		)
		val json = objectMapper.writeValueAsString(message)

		// Act — send a JSON-serialized MQMessage exactly as ProducerService does
		jmsTemplate.convertAndSend(queueName, json)

		// Assert — poll until MessageStore has the message (up to 5 seconds)
		val received = waitForMessage(timeoutMs = 5000)

		assertTrue(received, "Message was not received within 5 seconds")
		assertEquals(1, messageStore.getMessageCount())

		val stored = messageStore.getAllMessages().first()
		assertEquals("TEXT", stored.messageType)
		assertEquals("integration test payload", stored.payload)
		assertEquals(message.id, stored.messageId)
	}

	@Test
	fun `high priority message is received and stored with correct type`() {
		// Arrange
		val message = MQMessage.create(
			messageType = "HIGH_PRIORITY",
			payload = "urgent message",
			priority = 10
		)
		val json = objectMapper.writeValueAsString(message)

		// Act
		jmsTemplate.convertAndSend(queueName, json)

		// Assert
		assertTrue(waitForMessage(timeoutMs = 5000), "HIGH_PRIORITY message was not received within 5 seconds")

		val stored = messageStore.getAllMessages().first()
		assertEquals("HIGH_PRIORITY", stored.messageType)
		assertEquals(10, stored.priority)
	}

	/**
	 * Polls MessageStore until at least one message is stored or timeout elapses.
	 */
	private fun waitForMessage(timeoutMs: Long): Boolean {
		val deadline = System.currentTimeMillis() + timeoutMs
		while (System.currentTimeMillis() < deadline) {
			if (messageStore.getMessageCount() > 0) return true
			Thread.sleep(100)
		}
		return false
	}
}
