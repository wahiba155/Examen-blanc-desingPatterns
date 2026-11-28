package org.moussaoui.state;

/** État pendant l'apprentissage : aucune autre opération n'est permise. */
public class TrainingState extends AbstractNetworkState {

    @Override
    public String getName() {
        return "TRAINING";
    }
}
