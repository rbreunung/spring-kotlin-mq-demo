package de.antrophos.demo.spring.mq_demo.consumer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * Service for processing received messages
 * Contains business logic for message processing
 */
@Service
class ConsumerService {
	private val logger = LoggerFactory.getLogger(ConsumerService::class.java)

	/**
	 * Processes a received message
	 * This is the main business logic for message consumption
	 */
	fun processMessage(message: MQMessage) {
		logger.info("Processing message: ${message.id} - Type: ${message.messageType}")

		// TODO(human): Implement custom message processing logic here
		// You might want to:
		// 1. Parse the payload based on messageType
		// 2. Store the message in a database
		// 3. Update external systems
		// 4. Handle errors and retries
		// 5. Add metrics or monitoring

		// Example processing logic:
		when (message.messageType) {
			"TEXT" -> processTextMessage(message)
			"HIGH_PRIORITY" -> processHighPriorityMessage(message)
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
	}

	/**
	 * Process a high priority message
	 */
	private fun processHighPriorityMessage(message: MQMessage) {
		logger.debug("Processing high priority message: ${message.payload}")
		// TODO(human): Implement high-priority processing
		// Consider adding faster processing, different storage, or notifications
	}

	/**
	 * Processes a message from JMS with raw data
	 */
	fun processRawMessage(rawData: String) {
		// TODO(human): Implement raw message parsing and processing
		// This could use Jackson or other JSON parsing libraries
		logger.info("Received raw message: $rawData")
	}

	/**
	 * Validates a message before processing
	 */
	fun validateMessage(message: MQMessage): Boolean {
		// TODO(human): Implement validation logic
		// Check for required fields, valid payload, etc.
		return message.payload.isNotBlank()
	}
}