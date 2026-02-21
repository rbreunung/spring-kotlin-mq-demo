package de.antrophos.demo.spring.mq_demo.producer.config

import de.antrophos.demo.spring.mq_demo.shared.config.JMSConfig
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jms.core.JmsTemplate
import javax.jms.ConnectionFactory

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
	fun jmsTemplate(connectionFactory: ConnectionFactory): JmsTemplate {
		val template = JmsTemplate(connectionFactory)
		template.defaultDestinationName = JMSConfig().queueName()
		template.sessionTransacted = true
		return template
	}
}