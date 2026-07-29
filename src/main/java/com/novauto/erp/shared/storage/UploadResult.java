package com.novauto.erp.shared.storage;

/**
 * Resultado normalizado de una subida a Cloudinary. Contiene lo mínimo que
 * necesitamos persistir en la tabla 'archivos'.
 */
public record UploadResult(
    String publicId,
    String secureUrl,
    String formato,
    String tipoRecurso,
    Long bytes
) { }
