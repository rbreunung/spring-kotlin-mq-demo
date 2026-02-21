package de.antrophos.demo.spring.mq_demo.shared.model

import java.time.LocalDateTime

/**
 * Represents a message sent through the JMS queue
 * Contains metadata and payload for processing
 */
data class MQMessage(
	val id: String,
	val timestamp: LocalDateTime,
	val messageType: String,
	val payload: String,
	val priority: Int = 0,
	val correlationId: String? = null
) {
	companion object {
		/**
		 * Creates a new message instance
		 */
		fun create(
			messageType: String,
			payload: String,
			correlationId: String? = null,
			priority: Int = 0
		): MQMessage {
			return MQMessage(
				id = java.util.UUID.randomUUID().toString(),
				timestamp = LocalDateTime.now(),
				messageType = messageType,
				payload = payload,
				priority = priority,
				correlationId = correlationId
			)
		}
	}
}