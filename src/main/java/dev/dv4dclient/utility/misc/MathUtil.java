package dev.dv4dclient.utility.misc;

import lombok.experimental.UtilityClass;
import net.minecraft.util.math.MathHelper;

import java.math.BigDecimal;
import java.math.MathContext;

@UtilityClass
public class MathUtil {
    public Number roundAndClamp(final Number value, final Number minValue, final Number maxValue, final Number increment) {
        switch (value) {
            case Double casted -> {
                casted = Math.round(casted / increment.doubleValue()) * increment.doubleValue();
                casted = MathHelper.clamp(casted, minValue.doubleValue(), maxValue.doubleValue());
                return casted;
            }
            case Float casted -> {
                casted = Math.round(casted / increment.floatValue()) * increment.floatValue();
                casted = MathHelper.clamp(casted, minValue.floatValue(), maxValue.floatValue());
                return casted;
            }
            case Long casted -> {
                casted = Math.round((float) casted / increment.longValue()) * increment.longValue();
                casted = MathHelper.clamp(casted, minValue.longValue(), maxValue.longValue());
                return casted;
            }
            default -> {
                int casted = value.intValue();
                casted = Math.round((float) casted / increment.intValue()) * increment.intValue();
                casted = MathHelper.clamp(casted, minValue.intValue(), maxValue.intValue());
                return casted;
            }
        }
    }

    public double roundToDecimalPlace(double value, double inc) {
        final double halfOfInc = inc / 2.0D;
        final double floored = StrictMath.floor(value / inc) * inc;
        if (value >= floored + halfOfInc)
            return new BigDecimal(StrictMath.ceil(value / inc) * inc, MathContext.DECIMAL64)
                    .stripTrailingZeros()
                    .doubleValue();
        else
            return new BigDecimal(floored, MathContext.DECIMAL64)
                    .stripTrailingZeros()
                    .doubleValue();
    }
}
