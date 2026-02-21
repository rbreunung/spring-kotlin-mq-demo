package de.antrophos.demo.spring.mq_demo.consumer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class ConsumerServiceTest @Autowired constructor(
	private val consumerService: ConsumerService
) {

	@Test
	fun `test processMessage processes text message`() {
		val message = MQMessage.create(
			messageType = "TEXT",
			payload = "Test payload for text message",
			correlationId = "test-123"
		)

		// TODO(human): Implement assertion to verify message processing
		// The consumer service should log the message
		// Consider using mockito to verify processing behavior

		consumerService.processMessage(message)
	}

	@Test
	fun `test processMessage validates message`() {
		val validMessage = MQMessage.create(
			messageType = "TEXT",
			payload = "Valid payload",
			correlationId = "test-123"
		)

		val invalidMessage = MQMessage.create(
			messageType = "TEXT",
			payload = "",
			correlationId = "test-123"
		)

		assert(consumerService.validateMessage(validMessage)) { "Valid message should pass validation" }
		assert(!consumerService.validateMessage(invalidMessage)) { "Invalid message should fail validation" }
	}
}