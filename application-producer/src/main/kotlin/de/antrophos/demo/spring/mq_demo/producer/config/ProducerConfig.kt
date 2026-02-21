package de.antrophos.demo.spring.mq_demo.producer.config

import de.antrophos.demo.spring.mq_demo.shared.config.JMSConfig
import jakarta.jms.ConnectionFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jms.core.JmsTemplate

/**
 * Producer-specific JMS configuration
 */
@Configuration
class ProducerConfig {

	/**
	 * Configures JmsTemplate for sending messages
	 * JmsTemplate provides a simplified API for JMS operations
	 */
	@Bean
	fun jmsTemplate(
		connectionFactory: ConnectionFactory,
		@Value("\${jms.queue-name:demo.queue}") queueName: String
	): JmsTemplate {
		val template = JmsTemplate(connectionFactory)
		template.setDefaultDestinationName(queueName)
		template.setSessionTransacted(true)
		return template
	}
}