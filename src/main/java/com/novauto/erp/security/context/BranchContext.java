package com.novauto.erp.security.context;

/**
 * Contexto de sucursal por hilo (ThreadLocal), análogo a un TenantContext.
 *
 * El JwtAuthenticationFilter puebla este contexto en cada request con el
 * sucursal_id del usuario autenticado (extraído del token). Los repositorios
 * y servicios lo leen para filtrar por sucursal SIN tener que pasar el id
 * manualmente por toda la cadena de llamadas.
 *
 * Para superusuarios globales se marca 'global = true' y el filtro por
 * sucursal se omite (ven todas).
 *
 * IMPORTANTE: siempre limpiar con clear() al final del request (lo hace el
 * filtro en un finally) para evitar fugas entre requests que reusan el hilo
 * del pool de Tomcat.
 */
public final class BranchContext {

    private record Ctx(Long sucursalId, boolean global) { }

    private static final ThreadLocal<Ctx> HOLDER = new ThreadLocal<>();

    private BranchContext() { }

    /** Define el contexto para un usuario normal atado a una sucursal. */
    public static void setSucursal(Long sucursalId) {
        HOLDER.set(new Ctx(sucursalId, false));
    }

    /** Define el contexto para un superusuario global (ve todas las sucursales). */
    public static void setGlobal() {
        HOLDER.set(new Ctx(null, true));
    }

    /** id de la sucursal activa, o null si es global/no seteado. */
    public static Long getSucursalId() {
        Ctx c = HOLDER.get();
        return c != null ? c.sucursalId() : null;
    }

    /** true si el usuario actual ve todas las sucursales. */
    public static boolean isGlobal() {
        Ctx c = HOLDER.get();
        return c != null && c.global();
    }

    /** Limpia el contexto. Llamar SIEMPRE en el finally del filtro. */
    public static void clear() {
        HOLDER.remove();
    }
}
