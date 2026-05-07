package dev.ethane;
import net.minecraft.class_2742;

public class Test {
    public static void printAction() {
        for (java.lang.reflect.Field f : class_2742.class.getFields()) {
            System.out.println(f.getName());
        }
    }
}
