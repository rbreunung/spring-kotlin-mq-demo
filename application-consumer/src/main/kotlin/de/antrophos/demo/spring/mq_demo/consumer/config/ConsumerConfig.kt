package de.antrophos.demo.spring.mq_demo.consumer.config

import de.antrophos.demo.spring.mq_demo.shared.config.JMSConfig
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jms.annotation.EnableJms
import javax.jms.ConnectionFactory

/**
 * Consumer-specific JMS configuration
 */
@Configuration
@EnableJms
class ConsumerConfig {

	/**
	 * Configures JMS listener container factory
	 * Enables asynchronous message reception
	 */
	@Bean
	fun jmsListenerContainerFactory(connectionFactory: ConnectionFactory): org.springframework.jms.config.DefaultJmsListenerContainerFactory {
		val factory = org.springframework.jms.config.DefaultJmsListenerContainerFactory()
		factory.connectionFactory = connectionFactory
		factory.sessionTransacted = true
		factory.setConcurrency("3-10")
		return factory
	}
}