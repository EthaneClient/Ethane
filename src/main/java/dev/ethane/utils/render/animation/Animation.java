package dev.ethane.utils.render.animation;

import dev.ethane.utils.misc.TimerUtil;

public class Animation {
    private final TimerUtil stopwatch = new TimerUtil();
    private long duration;
    private double startPoint, endPoint, value;
    private boolean finished;
    private Direction direction;
    private Easing easing = Easing.LINEAR;
    private boolean legacyMode = false;
    public boolean funny;

    public Animation(int ms, double endPoint) {
        this.duration = ms;
        this.endPoint = endPoint;
        this.value = 0;
        this.direction = Direction.FORWARDS;
    }

    public Animation(int ms, double endPoint, Direction direction) {
        this.duration = ms;
        this.endPoint = endPoint;
        this.value = direction == Direction.FORWARDS ? 0 : endPoint;
        this.direction = direction;
    }

    // Legacy API compatibility constructor.
    public Animation(Easing easing, long duration) {
        this.duration = duration;
        this.easing = easing == null ? Easing.LINEAR : easing;
        this.direction = Direction.FORWARDS;
        this.legacyMode = true;
    }

    public void setDirection(Direction direction) {
        this.legacyMode = false;
        if (this.direction != direction) {
            this.direction = direction;
            this.startPoint = this.value;
            this.stopwatch.reset();
            this.finished = false;
        }
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    protected double getEquation(double x) {
        return x;
    }

    public void run() {
        if (legacyMode) {
            runLegacy();
            return;
        }
        if (this.finished) return;
        this.finished = stopwatch.hasTimeElapsed(duration);
        double progress = getProgress();
        double eased = getEquation(progress);
        if (this.direction == Direction.FORWARDS) {
            this.value = this.startPoint + (endPoint - this.startPoint) * eased;
        } else {
            this.value = this.startPoint - (this.startPoint * eased);
        }
        if (this.finished) {
            this.value = this.direction == Direction.FORWARDS ? endPoint : 0;
        }
    }

    public Double getOutput() {
        run();
        return this.value;
    }

    public boolean finished(Direction direction) {
        return this.finished && this.direction == direction;
    }

    public boolean isDone() {
        return this.finished;
    }

    public void jumpToEnd() {
        this.finished = true;
        this.value = this.direction == Direction.FORWARDS ? endPoint : 0;
    }

    public float getFloatValue() {
        return (float) value;
    }

    // ===== Legacy API compatibility =====
    public void process(double endPoint) {
        this.legacyMode = true;
        if (this.endPoint != endPoint) {
            this.endPoint = endPoint;
            this.startPoint = this.value;
            this.stopwatch.reset();
            this.finished = false;
        }
        runLegacy();
    }

    public void setEasing(Easing easing) {
        this.legacyMode = true;
        this.easing = easing == null ? Easing.LINEAR : easing;
    }

    public boolean isFinished() {
        run();
        return this.finished;
    }

    public double getValue() {
        run();
        return this.value;
    }

    private void runLegacy() {
        if (this.finished) {
            return;
        }
        this.finished = stopwatch.hasTimeElapsed(duration);
        double progress = getProgress();
        double eased = easing.getFunction().apply(progress);
        this.value = this.startPoint + (this.endPoint - this.startPoint) * eased;
        if (this.finished) {
            this.value = this.endPoint;
        }
        if (Math.abs(this.value - this.endPoint) < 0.05 && this.funny) {
            this.value = this.endPoint;
            this.finished = true;
        }
    }

    private double getProgress() {
        if (duration <= 0L) {
            return 1.0;
        }
        return Math.min(1.0, (double) stopwatch.getElapsedTime() / (double) duration);
    }

    // Legacy mutable state helpers used by older UI code.
    public void setStartPoint(double startPoint) {
        this.startPoint = startPoint;
    }

    public void setEndPoint(double endPoint) {
        this.endPoint = endPoint;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public double getStartPoint() {
        return this.startPoint;
    }

    public double getEndPoint() {
        return this.endPoint;
    }
}
