package de.antrophos.demo.spring.mq_demo.producer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jms.core.JmsTemplate
import javax.jms.Queue

@SpringBootTest
class ProducerServiceTest @Autowired constructor(
	private val producerService: ProducerService,
	private val jmsTemplate: JmsTemplate
) {

	@Test
	fun `test sendMessage creates and sends message`() {
		val message = MQMessage.create(
			messageType = "TEST",
			payload = "Test payload",
			correlationId = "test-123"
		)

		val result = producerService.sendMessage(message)

		assert(result) { "Message should be sent successfully" }
	}

	@Test
	fun `test message is stored in queue`() {
		val message = MQMessage.create(
			messageType = "TEST",
			payload = "Test payload for queue verification"
		)

		producerService.sendMessage(message)

		// Verify message exists in queue
		val queue = jmsTemplate.defaultDestination as? Queue
		assert(queue != null) { "Default destination should be a queue" }

		// TODO: Implement queue verification test
		// You could use ActiveMQ's Web Console or JMX to verify message count
	}
}