package com.lzwq.offers_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.lzwq.offers_backend.repository")
public class OffersBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(OffersBackendApplication.class, args);
    }

}
