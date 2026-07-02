package com.fdu.werewolf;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fdu.werewolf.dao")
public class WerewolfApplication {
    public static void main(String[] args) {
        SpringApplication.run(WerewolfApplication.class, args);
    }
}
