package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class AnimationsModule extends Module {
    // Swinging
    public final Property<Boolean> smoothSwing = new BooleanProperty("Smooth Swing", true);
    public final Property<Boolean> oldBlocking = new BooleanProperty("1.7 Blocking", true);
    
    // Position
    public final Property<Double> offsetX = new NumberProperty("Offset X", 0.0, -2.0, 2.0, 0.1);
    public final Property<Double> offsetY = new NumberProperty("Offset Y", 0.0, -2.0, 2.0, 0.1);
    public final Property<Double> offsetZ = new NumberProperty("Offset Z", 0.0, -2.0, 2.0, 0.1);
    
    // Rotation
    public final Property<Double> rotationX = new NumberProperty("Rotation X", 0.0, -180.0, 180.0, 1.0);
    public final Property<Double> rotationY = new NumberProperty("Rotation Y", 0.0, -180.0, 180.0, 1.0);
    public final Property<Double> rotationZ = new NumberProperty("Rotation Z", 0.0, -180.0, 180.0, 1.0);
    
    // Size
    public final Property<Double> size = new NumberProperty("Size", 1.0, 0.1, 5.0, 0.1);

    public AnimationsModule() {
        super("Animations", "Customize your animations.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{
            this.smoothSwing, this.oldBlocking,
            this.offsetX, this.offsetY, this.offsetZ,
            this.rotationX, this.rotationY, this.rotationZ,
            this.size
        });
    }
}
