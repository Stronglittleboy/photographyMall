package com.mansha.photography;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 蔓莎公主摄影小程序后台服务主应用类
 */
@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration.class
})
@EnableCaching
@MapperScan("com.mansha.photography.infrastructure.persistence.mapper")
public class PhotographyShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhotographyShopApplication.class, args);
    }
}