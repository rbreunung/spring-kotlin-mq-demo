package de.antrophos.demo.spring.mq_demo.consumer.config

import de.antrophos.demo.spring.mq_demo.shared.config.JMSConfig
import jakarta.jms.ConnectionFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Consumer-specific JMS configuration
 */
@Configuration
class ConsumerConfig {

	/**
	 * Configures JMS listener container factory
	 * Enables asynchronous message reception
	 */
	@Bean
	fun jmsListenerContainerFactory(connectionFactory: ConnectionFactory): org.springframework.jms.config.DefaultJmsListenerContainerFactory {
		val factory = org.springframework.jms.config.DefaultJmsListenerContainerFactory()
		factory.setConnectionFactory(connectionFactory)
		factory.setSessionTransacted(true)
		factory.setConcurrency("3-10")
		return factory
	}
}