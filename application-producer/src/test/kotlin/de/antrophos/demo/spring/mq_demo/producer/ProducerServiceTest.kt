package de.antrophos.demo.spring.mq_demo.producer

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.Test

class ProducerServiceTest {

	@Test
	fun `test message creation`() {
		val message = MQMessage(
			id = "test-id-1",
			messageType = "TEST",
			payload = "Test payload",
			timestamp = java.time.LocalDateTime.now()
		)
		assert(message.id == "test-id-1") { "Message ID should be correct" }
		assert(message.messageType == "TEST") { "Message type should be correct" }
		assert(message.payload == "Test payload") { "Message payload should be correct" }
	}

	@Test
	fun `test message validation`() {
		val validMessage = MQMessage(
			id = "test-id-1",
			messageType = "TEST",
			payload = "Valid payload",
			timestamp = java.time.LocalDateTime.now()
		)
		assert(validMessage.payload.isNotBlank()) { "Message payload should not be blank" }

		val invalidMessage = MQMessage(
			id = "test-id-2",
			messageType = "TEST",
			payload = "",
			timestamp = java.time.LocalDateTime.now()
		)
		assert(invalidMessage.payload.isBlank()) { "Invalid message payload should be blank" }
	}
}