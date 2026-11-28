package org.moussaoui.observer;

/** Pattern OBSERVER : observateur notifié des changements du réseau. */
public interface NetworkObserver {

    void update(NetworkEvent event);
}
