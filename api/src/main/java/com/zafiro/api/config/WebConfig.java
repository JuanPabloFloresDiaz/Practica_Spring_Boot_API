package com.zafiro.api.config;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración para exponer el directorio de archivos subidos
 * para que sean accesibles mediante URLs públicas.
 * 
 * Ejemplo: Si un archivo está en uploads/actividades/imagen.jpg,
 * será accesible en: http://localhost:8080/uploads/actividades/imagen.jpg
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    /**
     * Nombre del bucket de MinIO
     */
    @Value("${minio.bucket-name}")
    private String bucketName;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Exponer el directorio uploads y todos sus subdirectorios
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + Paths.get(bucketName).toAbsolutePath().toString() + "/");
    }

}
