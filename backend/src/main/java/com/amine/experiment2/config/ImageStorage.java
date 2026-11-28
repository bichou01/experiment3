package com.amine.experiment2.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;

@Configuration
@RestController
public class ImageStorage implements WebMvcConfigurer {
    private final Path directory;
    public ImageStorage(@Value("${app.upload-dir:./uploads}") String directory) throws IOException {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
        Files.createDirectories(this.directory);
    }
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations(directory.toUri().toString());
    }
    @PostMapping("/api/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image no larger than 5 MB");
        byte[] b = file.getBytes();
        String ext = b.length >= 3 && (b[0]&255)==255 && (b[1]&255)==216 && (b[2]&255)==255 ? "jpg" :
            b.length >= 8 && Arrays.equals(Arrays.copyOf(b,8),new byte[]{(byte)137,80,78,71,13,10,26,10}) ? "png" :
            b.length >= 12 && new String(b,0,4,java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF") && new String(b,8,4,java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP") ? "webp" : null;
        if (ext == null || !Objects.equals(file.getContentType(), "image/"+(ext.equals("jpg") ? "jpeg" : ext))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only JPEG, PNG and WebP images are accepted");
        String name = UUID.randomUUID()+"."+ext;
        Files.write(directory.resolve(name), b, StandardOpenOption.CREATE_NEW);
        return Map.of("imageUrl", "/uploads/"+name);
    }
}
