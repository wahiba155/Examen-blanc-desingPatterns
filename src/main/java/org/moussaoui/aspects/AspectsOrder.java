package org.moussaoui.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

/** La journalisation enveloppe la sécurité : les refus d'accès sont aussi journalisés. */
@Aspect
@DeclarePrecedence("ma.enset.nn.aspects.LoggingAspect, ma.enset.nn.aspects.SecurityAspect")
public class AspectsOrder {
}
