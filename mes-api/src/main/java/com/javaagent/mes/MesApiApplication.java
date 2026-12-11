package com.javaagent.mes;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.javaagent.mes")
public class MesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MesApiApplication.class, args);
    }
}
