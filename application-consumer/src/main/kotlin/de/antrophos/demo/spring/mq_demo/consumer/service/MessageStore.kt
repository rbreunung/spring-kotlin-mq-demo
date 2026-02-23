package de.antrophos.demo.spring.mq_demo.consumer.service

import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import java.time.LocalDateTime
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * In-memory message store for storing and retrieving received messages
 * Uses CopyOnWriteArrayList for thread-safe concurrent access
 */
@Service
class MessageStore {
	private val logger = LoggerFactory.getLogger(MessageStore::class.java)

	/**
	 * Internal storage for messages
	 * CopyOnWriteArrayList provides thread-safe reads without locking for writes
	 */
	private val messages = CopyOnWriteArrayList<StoredMessage>()

	/**
	 * Counter for generating unique message IDs
	 */
	private val messageCounter = AtomicInteger(0)

	/**
	 * Stores a message with metadata
	 * @param message The MQMessage to store
	 * @param source The source (queue/topic) of the message
	 * @return The stored message ID
	 */
	fun storeMessage(message: MQMessage, source: String): StoredMessage {
		val storedMessage = StoredMessage(
			id = "MSG-${messageCounter.incrementAndGet()}",
			messageId = message.id,
			messageType = message.messageType,
			payload = message.payload,
			priority = message.priority,
			correlationId = message.correlationId,
			source = source,
			timestamp = message.timestamp
		)

		messages.add(storedMessage)
		logger.debug("Stored message: ${storedMessage.id} from ${storedMessage.source}")

		return storedMessage
	}

	/**
	 * Retrieves all stored messages
	 * @return List of all stored messages
	 */
	fun getAllMessages(): List<StoredMessage> {
		return messages.toList()
	}

	/**
	 * Retrieves messages by type
	 * @param messageType The message type to filter by
	 * @return List of messages with the specified type
	 */
	fun getMessagesByType(messageType: String): List<StoredMessage> {
		return messages.filter { it.messageType == messageType }
	}

	/**
	 * Retrieves messages by source (queue/topic)
	 * @param source The source name to filter by
	 * @return List of messages from the specified source
	 */
	fun getMessagesBySource(source: String): List<StoredMessage> {
		return messages.filter { it.source == source }
	}

	/**
	 * Gets a message by its stored ID
	 * @param id The stored message ID
	 * @return The stored message, or null if not found
	 */
	fun getMessageById(id: String): StoredMessage? {
		return messages.find { it.id == id }
	}

	/**
	 * Gets the total count of stored messages
	 * @return Number of stored messages
	 */
	fun getMessageCount(): Int {
		return messages.size
	}

	/**
	 * Clears all stored messages
	 */
	fun clearMessages() {
		val count = messages.size
		messages.clear()
		messageCounter.set(0)
		logger.info("Cleared ${count} messages from store")
	}

	/**
	 * Gets recent messages with pagination
	 * @param page Page number (0-indexed)
	 * @param pageSize Number of messages per page
	 * @return Paginated list of messages
	 */
	fun getRecentMessages(page: Int = 0, pageSize: Int = 20): List<StoredMessage> {
		val start = page * pageSize
		return messages.asIterable()
			.sortedByDescending { it.timestamp }  // Sort newest first
			.drop(start)  // Skip to the correct page
			.take(pageSize)  // Take the page size elements
			.toList()
	}
}

/**
 * Internal data class representing a stored message with additional metadata
 * @property id Unique identifier for the stored message
 * @property messageId Original message ID from MQMessage
 * @property messageType Type of the message
 * @property payload The message payload
 * @property priority Priority level of the message
 * @property correlationId Optional correlation ID
 * @property source Source (queue/topic) where the message was received
 * @property timestamp Timestamp when the message was received
 */
data class StoredMessage(
	val id: String,
	val messageId: String,
	val messageType: String,
	val payload: String,
	val priority: Int,
	val correlationId: String?,
	val source: String,
	val timestamp: LocalDateTime
) {
	/**
	 * Returns a formatted string representation of the message
	 */
	fun toStringDetailed(): String {
		return """ID: $id
Message ID: $messageId
Type: $messageType
Priority: $priority
Source: $source
Correlation ID: ${correlationId ?: "N/A"}
Timestamp: $timestamp
Payload: $payload""".trimIndent()
	}
}