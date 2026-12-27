package io.github.tkhoang.oms.bdd

import io.cucumber.spring.CucumberContextConfiguration
import io.github.tkhoang.oms.TestcontainersConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import

@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class CucumberSpringConfiguration
