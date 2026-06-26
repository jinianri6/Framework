package com.lite;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lite.**.mapper")
public class LiteAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiteAdminApplication.class, args);
    }
}
