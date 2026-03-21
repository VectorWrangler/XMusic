package io.github.vector_wrangler.xmusic_server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
public class XMusicServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(XMusicServerApplication.class, args);
    }

}
