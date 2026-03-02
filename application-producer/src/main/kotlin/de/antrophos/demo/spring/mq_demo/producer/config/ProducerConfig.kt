package de.antrophos.demo.spring.mq_demo.producer.config

import jakarta.jms.ConnectionFactory
import org.apache.activemq.ActiveMQConnectionFactory
import org.apache.activemq.broker.BrokerService
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.DependsOn
import org.springframework.jms.core.JmsTemplate

/**
 * Producer-specific JMS configuration
 */
@Configuration
class ProducerConfig {

	/**
	 * Starts an embedded ActiveMQ broker with a TCP connector so the consumer
	 * (running in a separate JVM) can connect via tcp://localhost:61616.
	 * Only active when activemq.embedded.tcp.enabled=true (disabled in tests).
	 */
	@Bean(initMethod = "start", destroyMethod = "stop")
	@ConditionalOnProperty(name = ["activemq.embedded.tcp.enabled"], havingValue = "true")
	fun embeddedActiveMQBroker(): BrokerService {
		val broker = BrokerService()
		broker.brokerName = "localhost"
		broker.isPersistent = false
		broker.isUseShutdownHook = false
		broker.addConnector("tcp://0.0.0.0:61616")
		return broker
	}

	/**
	 * ConnectionFactory pointing at the TCP broker.
	 * Active only when the embedded broker bean is active.
	 */
	@Bean
	@ConditionalOnProperty(name = ["activemq.embedded.tcp.enabled"], havingValue = "true")
	@DependsOn("embeddedActiveMQBroker")
	fun activeMQConnectionFactory(): ConnectionFactory =
		ActiveMQConnectionFactory("tcp://localhost:61616")

	/**
	 * Configures JmsTemplate for sending messages.
	 * JmsTemplate provides a simplified API for JMS operations.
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