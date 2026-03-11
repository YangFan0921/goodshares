package com.graduation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class ImageConversionConfig implements WebMvcConfigurer {

    @Resource
    private UploadPathResolver uploadPathResolver;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String resourceLocation = uploadPathResolver.getResourceLocation();
        registry.addResourceHandler("/upload/**").addResourceLocations(resourceLocation);
        registry.addResourceHandler("/upload_file/**").addResourceLocations(resourceLocation);
    }
}
