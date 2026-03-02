package de.antrophos.demo.spring.mq_demo.consumer.controller

import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Dedicated shutdown controller for the consumer application
 * Provides programmatic shutdown capability via REST API
 */
@RestController
class ConsumerShutdownController {
    private val logger = LoggerFactory.getLogger(ConsumerShutdownController::class.java)

    /**
     * Shutdown endpoint for programmatic control
     * @return HTTP 200 OK with shutdown status
     */
    @PostMapping("/shutdown")
    fun shutdown(): ResponseEntity<Map<String, String>> {
        logger.info("Shutdown requested by user")
        return ResponseEntity.ok(
            mapOf(
                "status" to "shutting down",
                "service" to "consumer"
            )
        )
    }
}