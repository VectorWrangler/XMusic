package io.github.vector_wrangler.xmusic_server.common.config;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Resource
    private CorsProperties corsProperties;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.
                /* 禁用跨站请求伪造（CSRF）保护。
                CSRF是一种攻击手段，攻击者通过伪装成已登录用户的浏览器发送恶意请求。
                在某些场景下，如使用JWT进行认证的无状态API，不需要CSRF保护，因为JWT本身包含了用户身份验证信息，
                服务器可以通过验证JWT来确认请求的合法性，所以可以禁用它。*/
                        csrf(AbstractHttpConfigurer::disable)

                /*配置跨域资源共享（CORS）。
                CORS允许Web应用向不同源（协议、域名、端口中有一个不同即为不同源）的服务器请求资源。
                通过调用corsConfigurationSource()方法来提供CORS的配置源，该方法返回一个CorsConfigurationSource对象，
                其中定义了哪些源可以访问、允许的请求方法、允许的请求头等等CORS相关配置。*/
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                /*配置会话管理策略为无状态（STATELESS）。
                在无状态的应用中，服务器不存储用户的会话信息，每个请求都包含足够的认证和授权信息（如JWT）。
                这样可以提高应用的可伸缩性和性能，因为服务器不需要维护会话状态，也不需要在多个服务器间同步会话数据。*/
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                /*配置HTTP请求的授权规则。
                后续通过链式调用可以定义不同路径的请求需要满足何种授权条件，
                例如哪些请求需要认证，哪些请求可以匿名访问等。*/
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .anyRequest().authenticated());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 从配置属性类中获取配置值
        configuration.setAllowedOriginPatterns(corsProperties.getAllowedOriginPatterns());
        configuration.setAllowedMethods(corsProperties.getAllowedMethods());
        configuration.setAllowedHeaders(corsProperties.getAllowedHeaders());
        configuration.setAllowCredentials(corsProperties.isAllowCredentials());
        configuration.setMaxAge(corsProperties.getMaxAge());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
