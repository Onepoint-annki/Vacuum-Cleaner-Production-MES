package com.shiyou.mes.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:D:/upload/file/")
                .setCachePeriod(3600)
                .resourceChain(true);

        registry.addResourceHandler("/temp/**")
                .addResourceLocations("file:D:/upload/temp/")
                .setCachePeriod(3600)
                .resourceChain(true);
    }
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/storage/pending-in").setViewName("forward:/index.html");
    }
}
