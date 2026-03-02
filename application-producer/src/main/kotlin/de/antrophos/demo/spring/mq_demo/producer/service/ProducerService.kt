package de.antrophos.demo.spring.mq_demo.producer.service

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import jakarta.jms.JMSException
import jakarta.jms.Message
import jakarta.jms.Session
import jakarta.jms.TextMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.jms.core.JmsTemplate
import org.springframework.jms.core.MessageCreator
import org.springframework.stereotype.Service

/**
 * Service for sending messages to the JMS queue
 * Handles message creation, serialization, and sending
 */
@Service
class ProducerService @Autowired constructor(
	private val jmsTemplate: JmsTemplate,
	private val objectMapper: ObjectMapper
) {
	private val logger = LoggerFactory.getLogger(ProducerService::class.java)

	@Value("\${jms.queue-name:demo.queue}")
	private lateinit var defaultQueueName: String

	/**
	 * Sends a message to the queue
	 *
	 * @param message The message to send
	 * @return true if message was sent successfully
	 */
	fun sendMessage(message: MQMessage): Boolean {
		return try {
			logger.info("Sending message: ${message.id} - ${message.messageType} to queue: $defaultQueueName")

			jmsTemplate.convertAndSend(defaultQueueName, objectMapper.writeValueAsString(message)) { textMessage ->
				// Set JMS message properties
				textMessage.jmsMessageID = message.id
				textMessage.jmsTimestamp = message.timestamp.toEpochSecond(java.time.ZoneOffset.UTC) * 1000L

				// Set message properties (metadata)
				try {
					textMessage.setStringProperty("messageType", message.messageType)
					textMessage.setIntProperty("priority", message.priority)
					message.correlationId?.let {
						textMessage.setStringProperty("correlationId", it)
					}
				} catch (e: JMSException) {
					logger.warn("Failed to set message properties", e)
				}
				textMessage
			}

			logger.info("Message sent successfully: ${message.id}")
			true
		} catch (e: Exception) {
			logger.error("Failed to send message: ${message.id}", e)
			false
		}
	}

	/**
	 * Sends a message with custom priority
	 *
	 * @param message The message to send
	 * @param priority Priority level (0-10, higher is more important)
	 * @return true if message was sent successfully
	 */
	fun sendMessageWithPriority(message: MQMessage, priority: Int): Boolean {
		logger.info("Sending message with priority $priority: ${message.id}")
		return sendMessage(message)
	}

	/**
	 * Creates a JMS TextMessage from the MQMessage
	 */
	private fun createTextMessage(session: Session, message: MQMessage, priority: Int): TextMessage {
		val textMessage = session.createTextMessage(message.payload)

		// Set JMS message properties
		textMessage.jmsMessageID = message.id
		textMessage.jmsTimestamp = message.timestamp.toEpochSecond(java.time.ZoneOffset.UTC) * 1000L

		// Set message properties (metadata)
		try {
			(textMessage as Message).setStringProperty("messageType", message.messageType)
			(textMessage as Message).setIntProperty("priority", priority)
			message.correlationId?.let {
				(textMessage as Message).setStringProperty("correlationId", it)
			}
		} catch (e: JMSException) {
			throw RuntimeException("Failed to set message properties", e)
		}

		return textMessage
	}
}