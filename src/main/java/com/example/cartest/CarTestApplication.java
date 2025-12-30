package com.example.cartest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 仅保留@SpringBootApplication，无需@MapperScan（靠@Mapper注解识别）
@SpringBootApplication
public class CarTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarTestApplication.class, args);
    }
}
