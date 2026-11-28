package org.moussaoui.memento;

import java.util.ArrayDeque;
import java.util.Deque;

/** Gardien (Caretaker) du pattern MEMENTO : conserve les sauvegardes. */
public class ModelCheckpoint {

    private final Deque<NetworkMemento> history = new ArrayDeque<>();
    private NetworkMemento best;

    public void save(NetworkMemento memento) {
        history.push(memento);
        if (best == null || memento.getLoss() < best.getLoss()) {
            best = memento;
        }
    }

    public NetworkMemento getBest() {
        return best;
    }

    public NetworkMemento last() {
        return history.peek();
    }

    public int size() {
        return history.size();
    }

    public void clear() {
        history.clear();
        best = null;
    }
}
