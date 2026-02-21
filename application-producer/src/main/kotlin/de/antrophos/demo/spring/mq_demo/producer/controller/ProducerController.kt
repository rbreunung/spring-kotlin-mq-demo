package de.antrophos.demo.spring.mq_demo.producer.controller

import de.antrophos.demo.spring.mq_demo.producer.service.ProducerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * REST controller for sending messages
 * Provides endpoints for triggering message production
 */
@RestController
@RequestMapping("/api/messages")
class ProducerController @Autowired constructor(
	private val producerService: ProducerService
) {

	/**
	 * Sends a simple text message
	 */
	@PostMapping("/send")
	fun sendMessage(@RequestBody payload: String): ResponseEntity<Map<String, Any>> {
		val message = MQMessage.create(
			messageType = "TEXT",
			payload = payload,
			correlationId = java.util.UUID.randomUUID().toString()
		)

		val success = producerService.sendMessage(message)

		return ResponseEntity.status(
			if (success) HttpStatus.OK else HttpStatus.INTERNAL_SERVER_ERROR
		).body(
			mapOf(
				"success" to success,
				"messageId" to message.id,
				"timestamp" to message.timestamp
			)
		)
	}

	/**
	 * Sends a structured message with metadata
	 */
	@PostMapping("/send/structured")
	fun sendStructuredMessage(@RequestBody request: Map<String, Any>): ResponseEntity<Map<String, Any>> {
		val messageType = request["type"] as? String ?: "UNKNOWN"
		val payload = request["payload"] as? String ?: ""

		val message = MQMessage.create(
			messageType = messageType,
			payload = payload,
			correlationId = request["correlationId"] as? String,
			priority = (request["priority"] as? Number)?.toInt() ?: 0
		)

		val success = producerService.sendMessage(message)

		return ResponseEntity.status(
			if (success) HttpStatus.OK else HttpStatus.INTERNAL_SERVER_ERROR
		).body(
			mapOf(
				"success" to success,
				"messageId" to message.id,
				"timestamp" to message.timestamp,
				"messageType" to messageType
			)
		)
	}

	/**
	 * Sends a message with high priority
	 */
	@PostMapping("/send/high-priority")
	fun sendHighPriorityMessage(@RequestBody payload: String): ResponseEntity<Map<String, Any>> {
		val message = MQMessage.create(
			messageType = "HIGH_PRIORITY",
			payload = payload,
			priority = 10
		)

		val success = producerService.sendMessageWithPriority(message, 10)

		return ResponseEntity.status(
			if (success) HttpStatus.OK else HttpStatus.INTERNAL_SERVER_ERROR
		).body(
			mapOf(
				"success" to success,
				"messageId" to message.id,
				"priority" to 10
			)
		)
	}

	/**
	 * Health check endpoint
	 */
	@GetMapping("/health")
	fun healthCheck(): ResponseEntity<Map<String, String>> {
		return ResponseEntity.ok(
			mapOf("status" to "UP", "service" to "producer")
		)
	}
}