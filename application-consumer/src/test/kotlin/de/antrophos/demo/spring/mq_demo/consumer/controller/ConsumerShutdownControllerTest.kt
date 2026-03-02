package de.antrophos.demo.spring.mq_demo.consumer.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * Integration tests for ConsumerShutdownController
 * Tests shutdown endpoint for programmatic control
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsumerShutdownControllerTest {

	@Autowired
	private lateinit var mockMvc: MockMvc

	@Test
	fun `test shutdown endpoint`() {
		mockMvc.perform(
			post("/shutdown")
				.contentType(MediaType.APPLICATION_JSON)
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.status").value("shutting down"))
			.andExpect(jsonPath("$.service").value("consumer"))
	}
}