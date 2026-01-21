package com.example.baseadmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example")
@org.springframework.boot.autoconfigure.domain.EntityScan("com.example.basemodel.domain.entity")
@org.springframework.data.jpa.repository.config.EnableJpaRepositories("com.example.basemodel.repository")
public class BaseAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(BaseAdminApplication.class, args);
    }
}
