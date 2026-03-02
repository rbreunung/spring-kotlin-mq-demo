package de.antrophos.demo.spring.mq_demo.consumer.listener

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.slf4j.LoggerFactory
import org.springframework.jms.annotation.JmsListener
import jakarta.jms.Message
import jakarta.jms.TextMessage
import jakarta.jms.Session
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * JMS Message Listener that receives messages from the queue
 * Deserializes JSON payloads and delegates to ConsumerService for processing
 */
@Component
class MessageListener @Autowired constructor(
	private val consumerService: ConsumerService,
	private val objectMapper: ObjectMapper
) {
	private val logger = LoggerFactory.getLogger(MessageListener::class.java)

	/**
	 * Listens for messages from the configured queue/topic
	 * @param message The JMS message received
	 * @param session The JMS session
	 * @param destination The destination (queue/topic) where the message was sent
	 */
	@JmsListener(
		destination = "\${jms.queue-name}",
		containerFactory = "jmsListenerContainerFactory"
	)
	fun onMessage(
		message: Message,
		session: Session
	) {
		val destination = message.jmsDestination
		try {
			logger.info("Received JMS message from ${destination}")

			// Handle text messages
			if (message is TextMessage) {
				val text = message.text
				logger.debug("Raw message content: $text")

				// Parse JSON and process
				val mqMessage = parseMessage(text)
				consumerService.processMessage(mqMessage)

				logger.info("Successfully processed message from ${destination}")
			} else {
				logger.warn("Received non-text JMS message type: ${message::class.simpleName}")
				// TODO(human): Handle different message types or binary messages
			}

		} catch (e: Exception) {
			logger.error("Error processing JMS message", e)
			// TODO(human): Implement error handling, retry, or dead letter queue
			throw e
		} finally {
			// Acknowledge the message (handled by container factory, but cleanup here)
			try {
				// No-op for cleanup if JmsUtils is not available
			} catch (e: Exception) {
				logger.warn("Error releasing JMS resources", e)
			}
		}
	}

	/**
	 * Parses a JSON string into an MQMessage object
	 * @param json The JSON string to parse
	 * @return The MQMessage object, or a fallback message if parsing fails
	 */
	private fun parseMessage(json: String): MQMessage {
		return try {
			objectMapper.readValue(json, MQMessage::class.java)
		} catch (e: Exception) {
			logger.error("Error parsing JSON message: ${e.message}", e)

			// TODO(human): Implement fallback handling for parsing failures
			// Could be: store raw message, send to DLQ, return default message

			MQMessage.create(
				messageType = "RAW",
				payload = json,
				correlationId = "fallback-${System.currentTimeMillis()}"
			)
		}
	}
}