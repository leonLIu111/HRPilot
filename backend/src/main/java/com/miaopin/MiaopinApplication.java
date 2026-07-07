package com.miaopin;

import com.miaopin.modules.ai.config.AiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiProperties.class)
public class MiaopinApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiaopinApplication.class, args);
    }
}
