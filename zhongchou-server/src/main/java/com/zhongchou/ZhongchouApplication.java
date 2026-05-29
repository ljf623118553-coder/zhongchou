package com.zhongchou;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.zhongchou.**.mapper")
@SpringBootApplication
public class ZhongchouApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhongchouApplication.class, args);
    }
}

