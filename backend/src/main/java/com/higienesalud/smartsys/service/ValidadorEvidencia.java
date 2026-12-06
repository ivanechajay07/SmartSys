package com.higienesalud.smartsys.service;

import com.higienesalud.smartsys.exception.ExcepcionNegocio;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

/**
 * Valida y normaliza los archivos adjuntos de evidencias: tamaño, tipo MIME
 * permitido y firma binaria mínima.
 */
public final class ValidadorEvidencia {

    private static final long MAX_BYTES = 8L * 1024 * 1024;
    private static final Set<String> PERMITIDOS =
            Set.of("image/jpeg", "image/png", "image/webp", "application/pdf");

    private ValidadorEvidencia() {
    }

    public static Archivo validar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ExcepcionNegocio("Debe adjuntar un archivo");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ExcepcionNegocio("El archivo supera el límite de 8 MB");
        }
        String mime = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!PERMITIDOS.contains(mime)) {
            throw new ExcepcionNegocio("Formato no permitido. Use JPG, PNG, WEBP o PDF");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new ExcepcionNegocio("No se pudo leer el archivo adjunto");
        }
        if (!firmaValida(bytes, mime)) {
            throw new ExcepcionNegocio("El contenido del archivo no coincide con el formato declarado");
        }
        String nombre = file.getOriginalFilename() == null ? "evidencia"
                : file.getOriginalFilename().replaceAll(".*[\\\\/]", "").trim();
        if (nombre.length() > 255) {
            nombre = nombre.substring(0, 255);
        }
        return new Archivo(bytes, mime, nombre);
    }

    private static boolean firmaValida(byte[] data, String mime) {
        if (data == null || data.length < 4) {
            return false;
        }
        return switch (mime) {
            case "image/jpeg" -> (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8
                    && (data[2] & 0xFF) == 0xFF;
            case "image/png" -> data.length >= 8
                    && (data[0] & 0xFF) == 0x89 && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47
                    && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A;
            case "image/webp" -> data.length >= 12
                    && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                    && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P';
            case "application/pdf" -> data.length >= 5
                    && data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F'
                    && data[4] == '-';
            default -> false;
        };
    }

    public record Archivo(byte[] contenido, String tipoMime, String nombreArchivo) {
    }
}
