package com.proyecto.spring.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

/**
 * Almacén de imágenes en disco.
 *
 * La ruta base se configura con la property app.imagenes.dir
 * (por defecto src/main/resources/static/imagenes en desarrollo).
 * En producción se apunta a un directorio externo (por ejemplo /app/imagenes)
 * para que las imágenes subidas no dependan del classpath ni del WAR.
 */
@Component
public class ImagenesStorage {

    private static final List<String> CARPETAS = List.of("usuarios", "comunidades", "eventos", "productos");

    @Value("${app.imagenes.dir:src/main/resources/static/imagenes}")
    private String directorioBase;

    @PostConstruct
    public void inicializar() {
        for (String carpeta : CARPETAS) {
            try {
                Files.createDirectories(ruta(carpeta));
            } catch (IOException e) {
                throw new IllegalStateException(
                        "No se pudo crear el directorio de imágenes: " + ruta(carpeta), e);
            }
        }
    }

    public Path ruta(String carpeta) {
        return Paths.get(directorioBase, carpeta);
    }

    public Path ruta(String carpeta, String nombreArchivo) {
        return ruta(carpeta).resolve(nombreSeguro(nombreArchivo));
    }

    public boolean existe(String carpeta, String nombreArchivo) {
        return nombreArchivo != null && !nombreArchivo.isBlank() && Files.exists(ruta(carpeta, nombreArchivo));
    }

    public byte[] leer(String carpeta, String nombreArchivo) throws IOException {
        return Files.readAllBytes(ruta(carpeta, nombreArchivo));
    }

    public String guardar(String carpeta, MultipartFile imagen) throws IOException {
        String nombreArchivo = System.currentTimeMillis() + "_" + nombreSeguro(imagen.getOriginalFilename());
        Path destino = ruta(carpeta, nombreArchivo);
        Files.createDirectories(destino.getParent());
        Files.write(destino, imagen.getBytes());
        return nombreArchivo;
    }

    public void eliminar(String carpeta, String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(ruta(carpeta, nombreArchivo));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String nombreSeguro(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return "imagen";
        }
        String nombre = Paths.get(nombreArchivo).getFileName().toString();
        if (nombre.contains("..")) {
            throw new IllegalArgumentException("Nombre de imagen no válido: " + nombreArchivo);
        }
        return nombre;
    }
}
