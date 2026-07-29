package com.novauto.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación NOVAUTO ERP.
 * Monolito modular: los bounded contexts (security, sucursal, cliente,
 * vendedor, vehiculo, contrato) viven como paquetes dentro de un único
 * despliegue, compartiendo la misma base PostgreSQL.
 */
@SpringBootApplication
public class NovautoErpApplication {
    public static void main(String[] args) {
        SpringApplication.run(NovautoErpApplication.class, args);
    }
}
