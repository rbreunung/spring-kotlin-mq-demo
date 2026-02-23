package de.antrophos.demo.spring.mq_demo.consumer.service

import com.fasterxml.jackson.databind.ObjectMapper
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

/**
 * Service for processing received messages
 * Contains business logic for message processing and storage
 */
@Service
class ConsumerService @Autowired constructor(
	private val messageStore: MessageStore
) {
	private val logger = LoggerFactory.getLogger(ConsumerService::class.java)
	private val objectMapper = ObjectMapper()

	/**
	 * Processes a received message
	 * This is the main business logic for message consumption
	 */
	fun processMessage(message: MQMessage) {
		logger.info("Processing message: ${message.id} - Type: ${message.messageType}")

		// Validate message
		if (!validateMessage(message)) {
			logger.error("Message validation failed: ${message.id}")
			return
		}

		// Store the message in the store
		messageStore.storeMessage(message, "demo.queue")

		// Process based on message type
		when (message.messageType) {
			"TEXT" -> processTextMessage(message)
			"HIGH_PRIORITY" -> processHighPriorityMessage(message)
			"USER_ACTION" -> processUserActionMessage(message)
			else -> logger.warn("Unknown message type: ${message.messageType}")
		}

		logger.info("Successfully processed message: ${message.id}")
	}

	/**
	 * Process a text message
	 */
	private fun processTextMessage(message: MQMessage) {
		logger.debug("Processing text message: ${message.payload}")
		// TODO(human): Implement text-specific processing
		// Could save to database, send notifications, etc.
	}

	/**
	 * Process a high priority message
	 */
	private fun processHighPriorityMessage(message: MQMessage) {
		logger.debug("Processing high priority message: ${message.payload}")
		// TODO(human): Implement high-priority processing
		// Could use faster processing, immediate notifications, etc.
	}

	/**
	 * Process a user action message
	 */
	private fun processUserActionMessage(message: MQMessage) {
		logger.debug("Processing user action message: ${message.payload}")
		// TODO(human): Implement user action processing
		// Could update user profiles, track analytics, etc.
	}

	/**
	 * Processes a message from JMS with raw data
	 */
	fun processRawMessage(rawData: String) {
		try {
			logger.info("Received raw message: $rawData")

			// Parse the raw message using Jackson
			val message = objectMapper.readValue(rawData, MQMessage::class.java)

			// Process the parsed message
			processMessage(message)

		} catch (e: Exception) {
			logger.error("Error parsing raw message: $rawData", e)
			// TODO(human): Implement error handling, retry logic, or dead letter queue
		}
	}

	/**
	 * Validates a message before processing
	 */
	fun validateMessage(message: MQMessage): Boolean {
		// Validate required fields
		if (message.id.isBlank()) {
			logger.error("Message ID is blank")
			return false
		}

		if (message.messageType.isBlank()) {
			logger.error("Message type is blank")
			return false
		}

		if (message.payload.isBlank()) {
			logger.error("Message payload is blank")
			return false
		}

		// Validate timestamp
		if (message.timestamp == null) {
			logger.error("Message timestamp is null")
			return false
		}

		return true
	}

	/**
	 * Gets the message store
	 */
	fun getMessageStore(): MessageStore {
		return messageStore
	}
}