package me.kmathers.kmauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import me.kmathers.kmauth.config.KmAuthProperties;

@SpringBootApplication
@EnableConfigurationProperties(KmAuthProperties.class)
public class KmAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmAuthApplication.class, args);
    }
}
