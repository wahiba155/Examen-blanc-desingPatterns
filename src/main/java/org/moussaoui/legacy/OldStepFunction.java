package org.moussaoui.legacy;

/** Ancienne fonction échelon (Heaviside) : 1 si x >= seuil, 0 sinon. */
public class OldStepFunction implements OldActivationFunction {

    private final float threshold;

    public OldStepFunction() {
        this(0f);
    }

    public OldStepFunction(float threshold) {
        this.threshold = threshold;
    }

    @Override
    public float compute(float value) {
        return value >= threshold ? 1f : 0f;
    }

    @Override
    public String label() {
        return "OLD_STEP(seuil=" + threshold + ")";
    }
}
