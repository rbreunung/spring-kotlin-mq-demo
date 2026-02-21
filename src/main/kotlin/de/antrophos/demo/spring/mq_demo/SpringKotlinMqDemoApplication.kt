package de.antrophos.demo.spring.mq_demo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SpringKotlinMqDemoApplication

fun main(args: Array<String>) {
	runApplication<SpringKotlinMqDemoApplication>(*args)
}
