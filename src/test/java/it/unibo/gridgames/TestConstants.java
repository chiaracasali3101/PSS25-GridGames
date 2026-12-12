package it.unibo.gridgames;

/**
 * TestConstants defines common fixture constants used across unit tests.
 */
public final class TestConstants {

    /** Default player name used in tests. */
    public static final String PLAYER_NAME = "Alice";
    /** First player name used in tests. */
    public static final String P1 = "Alice";
    /** Second player name used in tests. */
    public static final String P2 = "Bob";
    /** Third player name used in tests. */
    public static final String P3 = "Charlie";

    /** Default score value used in tests. */
    public static final int SCORE = 100;
    /** Test score value of 20. */
    public static final int SCORE_20 = 20;
    /** Test score value of 100. */
    public static final int SCORE_100 = 100;
    /** Test score value of 200. */
    public static final int SCORE_200 = 200;
    /** Test score value of 300. */
    public static final int SCORE_300 = 300;

    /** Default number of moves used in tests. */
    public static final int MOVES = 15;
    /** Test moves value of 10. */
    public static final int MOVES_10 = 10;
    /** Test moves value of 20. */
    public static final int MOVES_20 = 20;
    /** Test moves value of 30. */
    public static final int MOVES_30 = 30;

    /** Default game duration in seconds used in tests. */
    public static final long DURATION = 60L;
    /** Test duration of 60 seconds. */
    public static final long DURATION_60 = 60L;
    /** Test duration of 120 seconds. */
    public static final long DURATION_120 = 120L;
    /** Test duration of 180 seconds. */
    public static final long DURATION_180 = 180L;

    /** Expected average score of 200.0 in ScoreManager tests. */
    public static final double EXPECTED_AVERAGE = 200.0;
    /** Expected average score of 1500.0 in ScoreStats tests. */
    public static final double EXPECTED_STATS_AVERAGE = 1500.0;
    /** Tolerance delta for floating-point assertions in tests. */
    public static final double DELTA = 0.001;
    /** Expected total number of saved records in tests. */
    public static final int EXPECTED_TOTAL_RECORDS = 3;

    private TestConstants() {
        // Utility class: prevent instantiation
    }
}
