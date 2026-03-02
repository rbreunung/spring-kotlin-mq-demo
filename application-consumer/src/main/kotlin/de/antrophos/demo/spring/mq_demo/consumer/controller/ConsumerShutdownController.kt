package de.antrophos.demo.spring.mq_demo.consumer.controller

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.SpringApplication
import org.springframework.context.ApplicationContext
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.concurrent.thread

/**
 * Dedicated shutdown controller for the consumer application
 * Provides programmatic shutdown capability via REST API
 */
@RestController
class ConsumerShutdownController(
    private val context: ApplicationContext,
    @Value("\${app.shutdown.process-exit.enabled:true}") private val processExitEnabled: Boolean
) {
    private val logger = LoggerFactory.getLogger(ConsumerShutdownController::class.java)

    /**
     * Shutdown endpoint for programmatic control
     * @return HTTP 200 OK with shutdown status
     */
    @PostMapping("/shutdown")
    fun shutdown(): ResponseEntity<Map<String, String>> {
        logger.info("Shutdown requested via REST — scheduling graceful shutdown")
        thread(name = "shutdown-thread", isDaemon = false) {
            Thread.sleep(500)
            logger.info("Initiating graceful shutdown")
            val exitCode = SpringApplication.exit(context)
            if (processExitEnabled) System.exit(exitCode)
        }
        return ResponseEntity.ok(mapOf("status" to "shutting down", "service" to "consumer"))
    }
}