package com.tuwindi.famouk_backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@RequiredArgsConstructor
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AppProperties appProperties;


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Toutes les requêtes /images/** pointeront vers le dossier physique
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + appProperties.getUploadDir() + "/");

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");

    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Autorise tous les endpoints
                .allowedOrigins("http://localhost:4200","http://localhost:55611","http://localhost:58055")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
