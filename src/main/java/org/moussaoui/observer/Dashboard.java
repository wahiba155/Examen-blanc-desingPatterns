package org.moussaoui.observer;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Tableau de bord : affiche l'état du réseau et des statistiques
 * sur l'entraînement à chaque notification.
 */
public class Dashboard implements NetworkObserver {

    private final PrintStream out;
    private final int refreshEvery;
    private String currentState = "?";
    private final List<String> stateHistory = new ArrayList<>();
    private int epochs;
    private double lastLoss = Double.NaN;
    private double bestLoss = Double.POSITIVE_INFINITY;
    private double firstLoss = Double.NaN;
    private int predictions;

    public Dashboard() {
        this(System.out, 100);
    }

    public Dashboard(PrintStream out, int refreshEvery) {
        this.out = out;
        this.refreshEvery = Math.max(1, refreshEvery);
    }

    @Override
    public void update(NetworkEvent event) {
        switch (event.getType()) {
            case STATE_CHANGED:
                currentState = event.getNewState();
                stateHistory.add(event.getNewState());
                out.printf("[Dashboard] %s : état %s -> %s%n",
                        event.getNetworkName(), event.getOldState(), event.getNewState());
                if ("TRAINED".equals(event.getNewState())) {
                    printSummary();
                }
                break;
            case EPOCH_COMPLETED:
                epochs = event.getEpoch();
                lastLoss = event.getLoss();
                if (Double.isNaN(firstLoss)) {
                    firstLoss = lastLoss;
                }
                bestLoss = Math.min(bestLoss, lastLoss);
                if (event.getEpoch() % refreshEvery == 0) {
                    out.printf("[Dashboard] epoch %5d | loss = %.6f | meilleure = %.6f%n",
                            event.getEpoch(), lastLoss, bestLoss);
                }
                break;
            case PREDICTION:
                predictions++;
                break;
            default:
                break;
        }
    }

    public void printSummary() {
        out.println("+------------------- TABLEAU DE BORD -------------------+");
        out.printf("| État courant        : %-31s |%n", currentState);
        out.printf("| Historique des états: %-31s |%n", lastStates());
        out.printf("| Epochs réalisées    : %-31d |%n", epochs);
        out.printf("| Loss initiale       : %-31.6f |%n", firstLoss);
        out.printf("| Loss finale         : %-31.6f |%n", lastLoss);
        out.printf("| Meilleure loss      : %-31.6f |%n", bestLoss);
        out.printf("| Prédictions         : %-31d |%n", predictions);
        out.println("+-------------------------------------------------------+");
    }

    private String lastStates() {
        int from = Math.max(0, stateHistory.size() - 3);
        String h = String.join(" > ", stateHistory.subList(from, stateHistory.size()));
        return from > 0 ? "... > " + h : h;
    }

    public String getCurrentState() {
        return currentState;
    }

    public List<String> getStateHistory() {
        return stateHistory;
    }

    public int getPredictions() {
        return predictions;
    }

    public double getLastLoss() {
        return lastLoss;
    }
}
