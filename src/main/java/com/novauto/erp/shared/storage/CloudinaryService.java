package com.novauto.erp.shared.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Helper genérico de Cloudinary: upload, delete y generación de URLs
 * optimizadas. Es agnóstico del módulo que lo use (vehículos, clientes,
 * contratos), por eso vive en 'shared'.
 */
@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final String rootFolder;

    public CloudinaryService(Cloudinary cloudinary,
                             @Value("${novauto.cloudinary.upload-folder}") String rootFolder) {
        this.cloudinary = cloudinary;
        this.rootFolder = rootFolder;
    }

    /**
     * Sube un archivo (imagen o PDF) a una subcarpeta lógica.
     * @param file archivo recibido en el request multipart
     * @param subFolder subcarpeta (ej: "vehiculos", "clientes/cedulas")
     * @param resourceType "image" para fotos, "raw" para PDFs/documentos
     */
    public UploadResult upload(MultipartFile file, String subFolder, String resourceType) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                    "folder", rootFolder + "/" + subFolder,
                    "resource_type", resourceType,
                    "use_filename", true,
                    "unique_filename", true
                )
            );
            return new UploadResult(
                (String) result.get("public_id"),
                (String) result.get("secure_url"),
                (String) result.get("format"),
                (String) result.get("resource_type"),
                result.get("bytes") != null ? ((Number) result.get("bytes")).longValue() : null
            );
        } catch (IOException e) {
            throw new RuntimeException("Error subiendo archivo a Cloudinary: " + e.getMessage(), e);
        }
    }

    /** Elimina un recurso por su public_id. */
    public void delete(String publicId, String resourceType) {
        try {
            cloudinary.uploader().destroy(publicId,
                ObjectUtils.asMap("resource_type", resourceType));
        } catch (IOException e) {
            throw new RuntimeException("Error eliminando archivo de Cloudinary: " + e.getMessage(), e);
        }
    }

    /**
     * Genera una URL optimizada on-the-fly (ancho fijo, calidad y formato
     * automáticos). Útil para thumbnails del catálogo sin guardar variantes.
     */
    public String urlOptimizada(String publicId, int ancho) {
        return cloudinary.url()
            .secure(true)
            .transformation(new Transformation<>()
                .width(ancho).crop("limit")
                .quality("auto").fetchFormat("auto"))
            .generate(publicId);
    }
}
