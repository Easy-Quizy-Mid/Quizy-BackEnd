package io.donghun.quizy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class QuizyApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizyApplication.class, args);
    }

}

