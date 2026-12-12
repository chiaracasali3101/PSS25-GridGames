package it.unibo.gridgames.model;

/** 
 * ModelConstants defines constants used in the model.
 */
public class ModelConstants {

    private final int value;

    ModelConstants(final int value) {
        this.value = value;
    }

    /**
     * Returns the integer value associated with the constant.
     * 
     * @return value 
     */
    public int getValue() {
        return value;
    }
}
