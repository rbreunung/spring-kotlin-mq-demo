package de.antrophos.demo.spring.mq_demo.shared.config

import jakarta.jms.ConnectionFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Shared JMS configuration used by both producer and consumer modules
 */
@Configuration
class JMSConfig {

	@Bean
	fun queueName(): String = "demo.queue"

	@Bean
	fun topicName(): String = "demo.topic"

	/**
	 * Configures the connection factory
	 * In a production environment, this would connect to an external JMS broker
	 */
	@Bean
	fun connectionFactory(): ConnectionFactory {
		// Spring Boot's auto-configuration provides this for embedded ActiveMQ
		// This bean is automatically created by spring-boot-starter-activemq
		return org.springframework.jms.connection.CachingConnectionFactory(
			org.apache.activemq.ActiveMQConnectionFactory()
		)
	}
}