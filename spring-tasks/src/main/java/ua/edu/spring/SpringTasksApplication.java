package ua.edu.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входу в Spring Boot додаток.
 *
 * @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan
 * Spring Boot сам:
 *   – знаходить усі @Controller, @Service, @Component
 *   – запускає вбудований Tomcat на порту 8080
 *   – налаштовує Thymeleaf для рендерингу HTML
 */
@SpringBootApplication
public class SpringTasksApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringTasksApplication.class, args);
    }
}
