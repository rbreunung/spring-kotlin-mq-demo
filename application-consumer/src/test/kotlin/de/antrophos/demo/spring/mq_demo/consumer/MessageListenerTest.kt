package de.antrophos.demo.spring.mq_demo.consumer.listener

import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jms.annotation.JmsListener

@SpringBootTest
class MessageListenerTest @Autowired constructor(
	private val consumerService: ConsumerService
) {

	@Test
	fun `test message listener is registered`() {
		// TODO(human): Implement listener registration test
		// You could use Spring's ApplicationListener or JMS administration tools
		// to verify the listener is properly configured

		val listeners = org.springframework.context.ApplicationContext
			.getBeanFactory()
			.getBeanNamesForType(JmsListener::class.java)

		assert(listeners.isNotEmpty()) { "JMS listener should be registered" }
	}

	@Test
	fun `test consumer service is available`() {
		assert(consumerService != null) { "Consumer service should be available" }
	}

	@Test
	fun `test validate message logic`() {
		val validMessage = MQMessage.create(
			messageType = "TEST",
			payload = "Valid payload"
		)

		val result = consumerService.validateMessage(validMessage)
		assert(result) { "Valid message should pass validation" }

		val invalidMessage = MQMessage.create(
			messageType = "TEST",
			payload = ""
		)

		val invalidResult = consumerService.validateMessage(invalidMessage)
		assert(!invalidResult) { "Invalid message should fail validation" }
	}
}