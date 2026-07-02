package com.example.pj;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.pj.mapper")
public class PjApplication {

    public static void main(String[] args) {
        SpringApplication.run(PjApplication.class, args);
    }

}
