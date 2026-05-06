package dev.ethane.utils.render.animation;

public class ContinualAnimation {
    private float output;
    private float endpoint;
    private Animation animation = new SmoothStepAnimation(0, 0, Direction.FORWARDS);

    public void animate(float destination, int ms) {
        if (Math.abs(destination - endpoint) > 0.001f || animation.isDone()) {
            output = getOutput();
            endpoint = destination;
            animation = new SmoothStepAnimation(ms, endpoint, Direction.FORWARDS);
        }
    }

    public boolean isDone() {
        return Math.abs(getOutput() - endpoint) < 0.001f || animation.isDone();
    }

    public void setOutput(float value) {
        output = value;
        endpoint = value;
        animation = new SmoothStepAnimation(0, value, Direction.FORWARDS);
    }

    public float getOutput() {
        return animation.getOutput().floatValue();
    }
}
