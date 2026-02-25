package de.antrophos.demo.spring.mq_demo.consumer.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

/**
 * Controller for serving the web UI
 * Redirects root path to the index.html file
 */
@Controller
class WebController {

	@GetMapping("/")
	fun home(): String {
		return "forward:/index.html"
	}
}