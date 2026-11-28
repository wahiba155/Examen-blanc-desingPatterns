package org.moussaoui.aspects;

import org.moussaoui.logging.AppLogger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Aspect de JOURNALISATION : intercepte l'exécution de TOUTES les méthodes
 * de l'application (paramètres, valeur de retour, durée, exceptions).
 * Les méthodes de haut niveau sont journalisées au niveau INFO, les méthodes
 * internes très fréquentes (neurones, connexions, activations...) au niveau FINE.
 */
@Aspect
public class LoggingAspect {

    private static final Logger LOG = AppLogger.get();

    @Pointcut("execution(* ma.enset.nn..*(..))"
            + " && !within(ma.enset.nn.aspects..*)"
            + " && !within(ma.enset.nn.logging..*)"
            + " && !execution(String *.toString())")
    public void applicationMethods() {
    }

    @Around("applicationMethods()")
    public Object log(ProceedingJoinPoint pjp) throws Throwable {
        Level level = levelOf(pjp);
        if (!LOG.isLoggable(level)) {
            return pjp.proceed();
        }
        String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
        LOG.log(level, "--> " + method + "(" + format(maskSecrets(pjp)) + ")");
        long start = System.nanoTime();
        try {
            Object result = pjp.proceed();
            long micros = (System.nanoTime() - start) / 1000;
            String ret = ((MethodSignature) pjp.getSignature()).getReturnType() == void.class
                    ? "void" : shorten(valueOf(result));
            LOG.log(level, "<-- " + method + " = " + ret + " (" + micros + " µs)");
            return result;
        } catch (Throwable t) {
            LOG.log(Level.WARNING, "XXX " + method + " a levé " + t.getClass().getSimpleName()
                    + " : " + t.getMessage());
            throw t;
        }
    }

    /** Les mots de passe ne doivent jamais apparaître dans le journal. */
    private static Object[] maskSecrets(ProceedingJoinPoint pjp) {
        Object[] args = pjp.getArgs().clone();
        String name = pjp.getSignature().getName();
        if ((name.equals("login") || name.equals("addUser")) && args.length > 1) {
            args[1] = "******";
        }
        return args;
    }

    private Level levelOf(ProceedingJoinPoint pjp) {
        String pkg = pjp.getSignature().getDeclaringType().getPackage().getName();
        boolean lowLevel = pkg.endsWith(".model") || pkg.endsWith(".activation") || pkg.endsWith(".legacy")
                || pkg.endsWith(".decorator") || pkg.endsWith(".memento");
        boolean isPublic = Modifier.isPublic(pjp.getSignature().getModifiers());
        String name = pjp.getSignature().getName();
        boolean frequent = name.equals("update") || name.equals("notifyObservers") || name.equals("createMemento")
                || name.startsWith("get") || name.startsWith("is") || name.equals("hasRole")
                || pjp.getSignature().getDeclaringType().getSimpleName().equals("NetworkEvent");
        return (lowLevel || !isPublic || frequent) ? Level.FINE : Level.INFO;
    }

    private static String format(Object[] args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(shorten(valueOf(args[i])));
        }
        return sb.toString();
    }

    private static String valueOf(Object o) {
        if (o instanceof double[]) {
            return Arrays.toString((double[]) o);
        }
        if (o instanceof double[][]) {
            return "double[" + ((double[][]) o).length + "][]";
        }
        if (o instanceof Object[]) {
            return Arrays.toString((Object[]) o);
        }
        return String.valueOf(o);
    }

    private static String shorten(String s) {
        return s.length() > 120 ? s.substring(0, 117) + "..." : s;
    }
}
