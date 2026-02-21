package de.antrophos.demo.spring.mq_demo.producer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jms.core.JmsTemplate
import org.springframework.jms.core.MessageCreator
import org.springframework.stereotype.Service
import javax.jms.JMSException
import javax.jms.Message
import javax.jms.Session
import javax.jms.TextMessage

/**
 * Service for sending messages to the JMS queue
 * Handles message creation, serialization, and sending
 */
@Service
class ProducerService @Autowired constructor(
	private val jmsTemplate: JmsTemplate
) {
	private val logger = LoggerFactory.getLogger(ProducerService::class.java)

	/**
	 * Sends a message to the queue
	 *
	 * @param message The message to send
	 * @return true if message was sent successfully
	 */
	fun sendMessage(message: MQMessage): Boolean {
		return try {
			logger.info("Sending message: ${message.id} - ${message.messageType}")

			val result = jmsTemplate.send { session ->
				createTextMessage(session, message)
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
	private fun createTextMessage(session: Session, message: MQMessage): TextMessage {
		val textMessage = session.createTextMessage(message.payload)

		// Set message properties
		textMessage.jmsMessageID = message.id
		textMessage.jmsTimestamp = message.timestamp.toEpochSecond(java.time.ZoneOffset.UTC) * 1000L

		// Set message properties (metadata)
		session.createQueue(JMSConfig().queueName())?.also { destination ->
			textMessage.jmsDestination = destination
		}

		textMessage.stringProperty("messageType", message.messageType)
		textMessage.intProperty("priority", message.priority)
		message.correlationId?.let { textMessage.stringProperty("correlationId", it) }

		return textMessage
	}
}