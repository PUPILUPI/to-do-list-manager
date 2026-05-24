package ru.belov.todolistmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI todoListOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("To-Do List API")
                        .version("2.0.0")
                        .description("REST API для управления списком задач")
                        .contact(new Contact()
                                .name("Связь в Time: @e.belov")
                                .url("https://time.cu.ru/tsentralnyy-universitet/messages/@e.belov")
                        ));
    }
}
