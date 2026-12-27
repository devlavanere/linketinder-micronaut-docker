package br.com.linketinder.email.controller

import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get

@Controller("/api/email/health")
class HealthController {

    @Get
    Map<String, String> health() {
        return [status: "UP", service: "ms-email"]
    }
}
