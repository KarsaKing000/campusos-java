package com.campusos;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campusos.user.mapper")
public class CampusOsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusOsApplication.class, args);
    }
}
