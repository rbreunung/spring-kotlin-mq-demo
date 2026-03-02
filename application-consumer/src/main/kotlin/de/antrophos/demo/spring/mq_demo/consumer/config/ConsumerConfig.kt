package de.antrophos.demo.spring.mq_demo.consumer.config

import jakarta.jms.ConnectionFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Consumer-specific JMS configuration
 */
@Configuration
class ConsumerConfig {

	/**
	 * Configures default JMS listener container factory
	 * Enables asynchronous message reception with explicit settings
	 */
	@Bean
	fun defaultJmsListenerContainerFactory(
		connectionFactory: ConnectionFactory
	): org.springframework.jms.config.DefaultJmsListenerContainerFactory {
		val factory = org.springframework.jms.config.DefaultJmsListenerContainerFactory()
		factory.setConnectionFactory(connectionFactory)
		factory.setSessionTransacted(true)
		factory.setConcurrency("3-10")
		return factory
	}

	/**
	 * Configures JMS listener container factory with concurrency override
	 * Enables asynchronous message reception
	 */
	@Bean
	fun jmsListenerContainerFactory(
		connectionFactory: ConnectionFactory,
		@Value("\${spring.jms.listener.concurrency:1}") concurrency: String,
		@Value("\${spring.jms.listener.auto-startup:true}") autoStartup: Boolean
	): org.springframework.jms.config.DefaultJmsListenerContainerFactory {
		val factory = org.springframework.jms.config.DefaultJmsListenerContainerFactory()
		factory.setConnectionFactory(connectionFactory)
		factory.setSessionTransacted(true)
		factory.setConcurrency(concurrency)
		factory.setAutoStartup(autoStartup)
		return factory
	}
}