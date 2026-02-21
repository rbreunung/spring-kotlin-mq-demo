package de.antrophos.demo.spring.mq_demo.shared.model

/**
 * Shared message model for JMS communication
 * This is a simple DTO representing a greeting message
 */
data class HelloMessage(
	val id: String,
	val content: String,
	val timestamp: Long = System.currentTimeMillis()
) {
	companion object {
		const val QUEUE_NAME = "demo.queue.hello"
	}
}