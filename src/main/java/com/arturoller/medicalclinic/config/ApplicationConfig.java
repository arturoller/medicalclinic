package com.arturoller.medicalclinic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfig {
    @Bean
    public OpenAPI medicalClinicOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Medical Clinic API")
                .version("1.0")
                .description("""
                        Medical clinic API: users, patients, doctors, institutions and visits.

                        **Conventions**
                        - Dates `yyyy-MM-dd`, date-times ISO-8601 without a time zone (`2030-01-15T09:00:00`), server time.
                        - Lists are paginated: `page` (from 0), `size` (default 10), `sort=field,asc|desc`. A disallowed sort field → 400.
                        - Every error has the `ErrorMessageDto` format: `{ "message": "...", "status": "NOT_FOUND" }`.
                        - A patient and a doctor are always linked to an existing user (`userId`).
                        """)
                .contact(new Contact()
                        .name("Medical Clinic")
                        .url("https://github.com/arturoller/medicalclinic")));
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
