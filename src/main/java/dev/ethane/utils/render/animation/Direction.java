package dev.ethane.utils.render.animation;

public enum Direction {
    FORWARDS,
    BACKWARDS;

    public Direction opposite() {
        return this == Direction.FORWARDS ? Direction.BACKWARDS : Direction.FORWARDS;
    }

    public boolean forwards() {
        return this == Direction.FORWARDS;
    }

    public boolean backwards() {
        return this == Direction.BACKWARDS;
    }
}
