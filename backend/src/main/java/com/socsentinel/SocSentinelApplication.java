package com.socsentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SocSentinelApplication {

    public static void main(String[] args) {
        SpringApplication.run(SocSentinelApplication.class, args);
    }
}
