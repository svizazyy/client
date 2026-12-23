package dev.ather.gui;

public class GuiAnimator {
    private float value;

    public GuiAnimator(float initial) {
        this.value = initial;
    }

    public float lerpTo(float target, float speed) {
        value += (target - value) * Math.min(1.0f, speed);
        return value;
    }

    public float get() {
        return value;
    }
}
