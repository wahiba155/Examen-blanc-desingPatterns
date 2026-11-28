package org.moussaoui.aspects;

import org.moussaoui.logging.AppLogger;
import org.moussaoui.security.AccessDeniedException;
import org.moussaoui.security.AuthenticationException;
import org.moussaoui.security.Secured;
import org.moussaoui.security.SecurityContext;
import org.moussaoui.security.User;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import java.util.Arrays;

/**
 * Aspect de SÉCURITÉ : avant toute méthode annotée @Secured, vérifie que
 * l'utilisateur est authentifié et qu'il possède un des rôles exigés.
 */
@Aspect
public class SecurityAspect {

    @Before("execution(* ma.enset.nn..*(..)) && @annotation(secured)")
    public void checkAccess(JoinPoint jp, Secured secured) {
        SecurityContext ctx = SecurityContext.getInstance();
        String method = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
        if (!ctx.isAuthenticated()) {
            AppLogger.get().warning("[SECURITE] accès anonyme refusé à " + method);
            throw new AuthenticationException("Authentification requise pour " + method);
        }
        User user = ctx.getCurrentUser();
        boolean allowed = Arrays.stream(secured.value()).anyMatch(user::hasRole);
        if (!allowed) {
            AppLogger.get().warning("[SECURITE] " + user.getUsername() + " refusé pour " + method);
            throw new AccessDeniedException("L'utilisateur '" + user.getUsername() + "' n'a pas le rôle "
                    + Arrays.toString(secured.value()) + " requis pour " + method);
        }
        AppLogger.get().info("[SECURITE] " + user.getUsername() + " autorisé pour " + method);
    }
}
