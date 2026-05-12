package com.planetlive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
@MapperScan("com.planetlive.mapper")
public class PlanetLiveApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlanetLiveApplication.class, args);
    }
}
