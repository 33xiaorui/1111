package com.research.management;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.research.management.mapper")
public class ResearchManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResearchManagementApplication.class, args);
    }
}
