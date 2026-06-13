package com.imly.xmusic.server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableCaching
@EnableScheduling
@SpringBootApplication
@EnableAspectJAutoProxy(proxyTargetClass = true)  // 启用 CGLIB 代理
public class XMusicServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(XMusicServerApplication.class, args);
    }

}
