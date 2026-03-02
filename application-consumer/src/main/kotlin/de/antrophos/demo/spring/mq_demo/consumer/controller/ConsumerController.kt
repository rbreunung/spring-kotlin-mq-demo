package de.antrophos.demo.spring.mq_demo.consumer.controller

import de.antrophos.demo.spring.mq_demo.consumer.service.MessageStore
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import de.antrophos.demo.spring.mq_demo.consumer.service.StoredMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * REST controller for managing received messages
 * Provides endpoints to view, filter, and clear stored messages
 */
@RestController
@RequestMapping("/api/messages")
class ConsumerController @Autowired constructor(
	private val messageStore: MessageStore
) {
	private val logger = LoggerFactory.getLogger(ConsumerController::class.java)

	/**
	 * Retrieves all stored messages
	 * @return List of all stored messages
	 */
	@GetMapping
	fun getAllMessages(): ResponseEntity<List<MessageDTO>> {
		val messages = messageStore.getAllMessages()
		val dtos = messages.map { stored ->
			MessageDTO(
				id = stored.id,
				messageType = stored.messageType,
				payload = stored.payload,
				priority = stored.priority,
				correlationId = stored.correlationId,
				source = stored.source,
				timestamp = stored.timestamp
			)
		}
		return ResponseEntity.ok(dtos)
	}

	/**
	 * Retrieves a specific message by its stored ID
	 * @param id The stored message ID
	 * @return The message details, or 404 if not found
	 */
	@GetMapping("/{id}")
	fun getMessageById(@PathVariable id: String): ResponseEntity<MessageDTO> {
		val stored = messageStore.getMessageById(id) ?: return ResponseEntity.notFound().build()

		return ResponseEntity.ok(
			MessageDTO(
				id = stored.id,
				messageType = stored.messageType,
				payload = stored.payload,
				priority = stored.priority,
				correlationId = stored.correlationId,
				source = stored.source,
				timestamp = stored.timestamp
			)
		)
	}

	/**
	 * Retrieves messages by message type
	 * @param messageType The message type to filter by
	 * @return List of messages with the specified type
	 */
	@GetMapping("/type/{messageType}")
	fun getMessagesByType(@PathVariable messageType: String): ResponseEntity<List<MessageDTO>> {
		val messages = messageStore.getMessagesByType(messageType)
		val dtos = messages.map { stored ->
			MessageDTO(
				id = stored.id,
				messageType = stored.messageType,
				payload = stored.payload,
				priority = stored.priority,
				correlationId = stored.correlationId,
				source = stored.source,
				timestamp = stored.timestamp
			)
		}
		return ResponseEntity.ok(dtos)
	}

	/**
	 * Deletes all stored messages
	 * @return 204 No Content if successful
	 */
	@DeleteMapping
	fun clearMessages(): ResponseEntity<Void> {
		messageStore.clearMessages()
		return ResponseEntity.noContent().build()
	}

	/**
	 * Retrieves the count of stored messages
	 * @return Message count
	 */
	@GetMapping("/count")
	fun getMessageCount(): ResponseEntity<MessageCountDTO> {
		val count = messageStore.getMessageCount()
		return ResponseEntity.ok(MessageCountDTO(count))
	}

	/**
	 * Shutdown endpoint for programmatic control
	 */
	@PostMapping("/shutdown")
	fun shutdown(): ResponseEntity<Map<String, String>> {
		logger.info("Shutdown requested by user")
		return ResponseEntity.ok(
			mapOf("status" to "shutting down", "service" to "consumer")
		)
	}
}

/**
 * Data Transfer Object for message responses
 * @property id The stored message ID
 * @property messageType The type of the message
 * @property payload The message payload
 * @property priority The priority level
 * @property correlationId The correlation ID, if present
 * @property source The source (queue/topic) of the message
 * @property timestamp The timestamp when the message was received
 */
data class MessageDTO(
	val id: String,
	val messageType: String,
	val payload: String,
	val priority: Int,
	val correlationId: String?,
	val source: String,
	val timestamp: java.time.LocalDateTime
)

/**
 * Data Transfer Object for message count
 * @property count The total number of messages stored
 */
data class MessageCountDTO(
	val count: Int
)