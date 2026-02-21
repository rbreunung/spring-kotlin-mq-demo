package de.antrophos.demo.spring.mq_demo.consumer.listener

import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jms.annotation.JmsListener
import org.springframework.stereotype.Component

/**
 * JMS message listener for receiving messages from the queue
 * Uses @JmsListener annotation for declarative message consumption
 */
@Component
class MessageListener @Autowired constructor(
	private val consumerService: ConsumerService
) {
	private val logger = LoggerFactory.getLogger(MessageListener::class.java)

	/**
	 * Listens for messages from the demo queue
	 * Uses JmsListenerContainerFactory from ConsumerConfig
	 */
	@JmsListener(destination = "demo.queue", containerFactory = "jmsListenerContainerFactory")
	fun receiveMessage(messageText: String) {
		logger.info("Received message from queue: $messageText")

		try {
			// TODO(human): Parse the raw message text into an MQMessage object
			// You can use Jackson or manual parsing to create the MQMessage
			// Example: val message = mapper.readValue(messageText, MQMessage::class.java)
			// For now, we'll pass the raw text to the consumer service

			consumerService.processRawMessage(messageText)
			logger.info("Successfully processed received message")

		} catch (e: Exception) {
			logger.error("Error processing received message", e)
			// TODO(human): Implement error handling, retry logic, or dead letter queue
			// Consider using Spring Retry or custom error handlers
		}
	}

	/**
	 * Listens for high priority messages
	 */
	@JmsListener(destination = "demo.high-priority.queue", containerFactory = "jmsListenerContainerFactory")
	fun receiveHighPriorityMessage(messageText: String) {
		logger.info("Received high priority message from queue: $messageText")

		try {
			// TODO(human): Process high priority messages differently
			// Could use a different processing strategy or timeout

			logger.info("Successfully processed high priority message")

		} catch (e: Exception) {
			logger.error("Error processing high priority message", e)
		}
	}

	/**
	 * Listens to a topic for broadcast messages
	 */
	@JmsListener(destination = "demo.topic", containerFactory = "jmsListenerContainerFactory")
	fun receiveTopicMessage(messageText: String) {
		logger.info("Received message from topic: $messageText")
		// TODO(human): Implement topic subscription logic
		// Topics support multiple subscribers and publish-subscribe patterns
	}
}