package br.edu.ifsc.eventos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IfscEventosApplication {
    public static void main(String[] args) {
        SpringApplication.run(IfscEventosApplication.class, args);
    }
}
