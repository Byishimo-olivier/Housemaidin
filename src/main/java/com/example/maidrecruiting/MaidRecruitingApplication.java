package com.example.maidrecruiting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MaidRecruitingApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaidRecruitingApplication.class, args);
    }
}
