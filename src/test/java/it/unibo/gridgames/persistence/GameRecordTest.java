package it.unibo.gridgames.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import it.unibo.gridgames.TestConstants;
import it.unibo.gridgames.model.score.GameRecordImpl;
import it.unibo.gridgames.model.score.GameType;

/**
 * Unit tests for the GameRecord class.
 */
class GameRecordTest {

    /**
     * Tests that all getter methods return the correct values set during initialization.
     */
    @Test
    void testGetters() {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final GameRecordImpl record = new GameRecordImpl(
            TestConstants.PLAYER_NAME, TestConstants.SCORE, GameType.GAME_2048, TestConstants.MOVES, TestConstants.DURATION, now
        );

        assertEquals(TestConstants.PLAYER_NAME, record.getPlayerName(), "Il nome del giocatore non corrisponde");
        assertEquals(TestConstants.SCORE, record.getScore(), "Il punteggio non corrisponde");
        assertEquals(GameType.GAME_2048, record.getGameType(), "Il gioco non corrisponde");
        assertEquals(TestConstants.MOVES, record.getMoves(), "Il numero di mosse non corrisponde");
        assertEquals(TestConstants.DURATION, record.getDurationSeconds(), "La durata non corrisponde");
        assertEquals(now, record.getDateTime(), "La data non corrisponde");
    }

    /**
     * Tests the equality and hashCode contract for GameRecord instances.
     */
    @Test
    void testEqualsAndHashCode() {
        final LocalDateTime now = LocalDateTime.now().withNano(0);

        final GameRecordImpl record1 = new GameRecordImpl(
            TestConstants.PLAYER_NAME, TestConstants.SCORE, GameType.GAME_2048, TestConstants.MOVES, TestConstants.DURATION, now
        );
        final GameRecordImpl recordIdentical = new GameRecordImpl(
            TestConstants.PLAYER_NAME, TestConstants.SCORE, GameType.GAME_2048, TestConstants.MOVES, TestConstants.DURATION, now
        );
        final GameRecordImpl recordDifferent = new GameRecordImpl(
            "Bob", TestConstants.SCORE, GameType.GAME_2048, TestConstants.MOVES, TestConstants.DURATION, now
        );

        assertEquals(record1, recordIdentical, "Record con stessi campi devono essere uguali");
        assertEquals(record1.hashCode(), recordIdentical.hashCode(), "Due record uguali devono avere lo stesso hashCode");
        assertEquals(record1, record1, "Un record deve essere uguale a se stesso");
        assertNotEquals(record1, recordDifferent, "Record con campi diversi non devono essere uguali");
        assertNotEquals(null, record1, "Un record non deve essere uguale a null");
        assertNotEquals("AltroTipo", record1, "Un record non deve essere uguale a un oggetto di tipo diverso");
    }

    /**
     * Tests that toString returns a non-null string containing the key record information.
     */
    @Test
    void testToString() {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final GameRecordImpl record = new GameRecordImpl(
            TestConstants.PLAYER_NAME, TestConstants.SCORE, GameType.GAME_2048, TestConstants.MOVES, TestConstants.DURATION, now
        );

        final String stringRepresentation = record.toString();

        assertNotNull(stringRepresentation, "La rappresentazione testuale non deve essere nulla");
        assertTrue(stringRepresentation.contains(TestConstants.PLAYER_NAME), "La stringa deve contenere il nome del giocatore");
        assertTrue(stringRepresentation.contains(String.valueOf(TestConstants.SCORE)), "La stringa deve contenere il punteggio");
    }

    /**
     * Tests that instantiating a record with a null player name throws an exception.
     */
    @Test
    void testNullPlayerThrowsException() {
        final LocalDateTime now = LocalDateTime.now().withNano(0);

        assertThrows(
            IllegalArgumentException.class,
            () -> new GameRecordImpl(null, 
                TestConstants.SCORE, 
                GameType.GAME_2048, 
                TestConstants.MOVES, 
                TestConstants.DURATION, now),
            "Deve lanciare IllegalArgumentException se il nome è nullo"
        );
    }
}
