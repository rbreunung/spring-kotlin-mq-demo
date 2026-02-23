package de.antrophos.demo.spring.mq_demo.consumer.controller

import de.antrophos.demo.spring.mq_demo.consumer.service.ConsumerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * Test controller for manually sending test messages
 * Useful for development and testing without setting up JMS infrastructure
 */
@RestController
@RequestMapping("/api/messages/test")
class TestController @Autowired constructor(
	private val consumerService: ConsumerService
) {
	private val logger = LoggerFactory.getLogger(TestController::class.java)

	/**
	 * Sends a test message for demonstration purposes
	 * @param messagePayload The message payload to send
	 * @param messageType The type of message (default: TEXT)
	 * @param correlationId Optional correlation ID
	 * @param priority Optional priority level (default: 5)
	 * @return Response indicating success
	 */
	@PostMapping
	fun sendTestMessage(
		@RequestParam(required = false, defaultValue = "TEXT") messageType: String,
		@RequestParam(required = false, defaultValue = "Test payload") messagePayload: String,
		@RequestParam(required = false) correlationId: String?,
		@RequestParam(required = false, defaultValue = "5") priority: Int
	): ResponseEntity<TestMessageResponse> {
		try {
			val message = MQMessage.create(
				messageType = messageType,
				payload = messagePayload,
				correlationId = correlationId,
				priority = priority
			)

			logger.info("Sending test message: type=${messageType}, payload=${messagePayload}")
			consumerService.processMessage(message)

			val response = TestMessageResponse(
				id = message.id,
				messageType = message.messageType,
				payload = message.payload,
				status = "processed",
				timestamp = message.timestamp
			)

			logger.info("Test message sent successfully: ${message.id}")
			return ResponseEntity.ok(response)

		} catch (e: Exception) {
			logger.error("Error sending test message", e)
			return ResponseEntity.badRequest().build()
		}
	}

	/**
	 * Sends multiple test messages for performance testing
	 * @param count Number of messages to send
	 * @param delayMs Delay between messages in milliseconds (default: 0)
	 * @return Response with statistics
	 */
	@PostMapping("/batch")
	fun sendBatchTestMessages(
		@RequestParam(defaultValue = "5") count: Int,
		@RequestParam(defaultValue = "0") delayMs: Int
	): ResponseEntity<BatchTestResponse> {
		try {
			val startTime = System.currentTimeMillis()
			val sentMessages = mutableListOf<TestMessageResponse>()

			repeat(count) { i ->
				val message = MQMessage.create(
					messageType = "BATCH",
					payload = "Batch message $i of $count"
				)

				consumerService.processMessage(message)
				sentMessages.add(TestMessageResponse(
					id = message.id,
					messageType = message.messageType,
					payload = message.payload,
					status = "processed",
					timestamp = message.timestamp
				))

				if (delayMs > 0 && i < count - 1) {
					Thread.sleep(delayMs.toLong())
				}
			}

			val duration = System.currentTimeMillis() - startTime

			val response = BatchTestResponse(
				sentCount = sentMessages.size,
				durationMs = duration,
				averageMs = if (sentMessages.isNotEmpty()) duration / sentMessages.size else 0,
				messages = sentMessages
			)

			logger.info("Batch test completed: ${sentMessages.size} messages in ${duration}ms")
			return ResponseEntity.ok(response)

		} catch (e: Exception) {
			logger.error("Error sending batch test messages", e)
			return ResponseEntity.badRequest().build()
		}
	}
}

/**
 * Response for a single test message
 */
data class TestMessageResponse(
	val id: String,
	val messageType: String,
	val payload: String,
	val status: String,
	val timestamp: java.time.LocalDateTime
)

/**
 * Response for batch test messages
 */
data class BatchTestResponse(
	val sentCount: Int,
	val durationMs: Long,
	val averageMs: Long,
	val messages: List<TestMessageResponse>
)