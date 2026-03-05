package com.zafiro.api.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Utilidad para obtener información del contexto de seguridad de Spring (ej.
 * usuario actual).
 */
public class SecurityUtils {

    /**
     * Obtiene el username del usuario actualmente autenticado que hace la petición.
     * 
     * @return El username del usuario, o "SYSTEM" si no hay contexto de seguridad
     *         activo
     *         (ej. acciones internas del sistema) o el usuario es anónimo.
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return "SYSTEM";
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            return (String) principal;
        }

        return "SYSTEM";
    }
}
