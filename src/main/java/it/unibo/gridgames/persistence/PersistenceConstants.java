package it.unibo.gridgames.persistence;

/** 
 * PersistenceConstants defines constants used for score persistence.
 */

public enum PersistenceConstants {
    /**
     * Expected number of fields in a serialized game score record.
     */
    EXPECTED_FIELDS_COUNT(6);

    private final int value;

    PersistenceConstants(final int value) {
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
