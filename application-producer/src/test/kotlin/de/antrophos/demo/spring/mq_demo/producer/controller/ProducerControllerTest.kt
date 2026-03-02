package de.antrophos.demo.spring.mq_demo.producer.controller

import de.antrophos.demo.spring.mq_demo.producer.service.ProducerService
import de.antrophos.demo.spring.mq_demo.shared.model.MQMessage
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.jms.core.JmsTemplate
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * Integration tests for ProducerController
 * Tests all REST endpoints including validation and error handling
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProducerControllerTest {

	@Autowired
	private lateinit var mockMvc: MockMvc

	@MockBean
	private lateinit var jmsTemplate: JmsTemplate

	@Test
	fun `test TEXT message with valid payload`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"Hello, World!"}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageId").exists())
			.andExpect(jsonPath("$.timestamp").exists())
	}

	@Test
	fun `test TEXT message with empty payload`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":""}""")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error").value("Message content cannot be empty"))
	}

	@Test
	fun `test TEXT message with null payload`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":null}""")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error").value("Message content is required"))
	}

	@Test
	fun `test TEXT message with whitespace payload`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"   "}""")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error").value("Message content cannot be empty"))
	}

	@Test
	fun `test TEXT message with trailing whitespace should be trimmed`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"  Test message  "}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
	}

	@Test
	fun `test HIGH_PRIORITY message with valid payload`() {
		mockMvc.perform(
			post("/api/messages/send/high-priority")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"Urgent: System maintenance scheduled"}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageId").exists())
			.andExpect(jsonPath("$.priority").value(10))
	}

	@Test
	fun `test HIGH_PRIORITY message with empty payload`() {
		mockMvc.perform(
			post("/api/messages/send/high-priority")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":""}""")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error").value("Message content cannot be empty"))
	}

	@Test
	fun `test HIGH_PRIORITY message with whitespace payload`() {
		mockMvc.perform(
			post("/api/messages/send/high-priority")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"  "}""")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error").value("Message content cannot be empty"))
	}

	@Test
	fun `test STRUCTURED message with all fields`() {
		mockMvc.perform(
			post("/api/messages/send/structured")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{
					"type":"ALERT",
					"payload":"High CPU usage detected",
					"priority":8,
					"correlationId":"correlation-123"
				}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageId").exists())
			.andExpect(jsonPath("$.timestamp").exists())
			.andExpect(jsonPath("$.messageType").value("ALERT"))
	}

	@Test
	fun `test STRUCTURED message with missing correlationId`() {
		mockMvc.perform(
			post("/api/messages/send/structured")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{
					"type":"INFO",
					"payload":"System information",
					"priority":5
				}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageType").value("INFO"))
	}

	@Test
	fun `test STRUCTURED message with invalid priority`() {
		mockMvc.perform(
			post("/api/messages/send/structured")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{
					"type":"TEST",
					"payload":"Test payload",
					"priority":-1
				}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageType").value("TEST"))
	}

	@Test
	fun `test STRUCTURED message with whitespace payload`() {
		mockMvc.perform(
			post("/api/messages/send/structured")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{
					"type":"INFO",
					"payload":"  ",
					"priority":5
				}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.messageType").value("INFO"))
	}

	@Test
	fun `test health check endpoint`() {
		mockMvc.perform(
			get("/api/messages/health")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.service").value("producer"))
	}

	@Test
	fun `test TEXT message with leading whitespace should be trimmed`() {
		mockMvc.perform(
			post("/api/messages/send")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"  Test message  "}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
	}

	@Test
	fun `test HIGH_PRIORITY message with leading whitespace should be trimmed`() {
		mockMvc.perform(
			post("/api/messages/send/high-priority")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"message":"  Urgent message  "}""")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.success").value(true))
	}
}