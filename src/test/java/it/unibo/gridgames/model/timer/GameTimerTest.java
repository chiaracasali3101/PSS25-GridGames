package it.unibo.gridgames.model.timer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the GameTimer class.
 */
class GameTimerTest {

    private static final Duration STEP = Duration.ofSeconds(5);
    private static final Duration OTHER_STEP = Duration.ofSeconds(3);
    private static final Duration LONG_PERIOD = Duration.ofHours(1); // così nei test normali non parte mai un tick
    private static final Duration TICK_PERIOD = Duration.ofMillis(5);
    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final int WORKERS = 8;
    private static final int OPERATIONS = 500;

    // messaggi usati in più test
    private static final String RUNNING = "Il cronometro deve essere in funzione";
    private static final String NOT_RUNNING = "Il cronometro non deve essere in funzione";
    private static final String ELAPSED = "Il tempo trascorso non corrisponde";
    private static final String AT_ZERO = "Il tempo deve essere a zero";
    private static final String ONE_THREAD = "Deve esserci un solo thread dei tick";

    private FakeClock clock;
    private GameTimer timer;

    /**
     * Creates a timer with a fake clock before each test.
     */
    @BeforeEach
    void createTimer() {
        this.clock = new FakeClock();
        this.timer = new GameTimerImpl(this.clock, LONG_PERIOD);
    }

    /**
     * Stops the timer after each test.
     *
     * @throws InterruptedException if the wait for the tick thread is interrupted
     */
    // ogni test controlla anche che, fermato il cronometro, non resti nessun thread attivo
    @AfterEach
    void stopTimer() throws InterruptedException {
        this.timer.stop();
        assertNoTickThreadLeft();
    }

    /**
     * Tests that null or invalid arguments throw an exception.
     */
    @Test
    void invalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GameTimerImpl(null, LONG_PERIOD),
            "Deve lanciare IllegalArgumentException se l'orologio è nullo");
        assertThrows(IllegalArgumentException.class, () -> new GameTimerImpl(this.clock, null),
            "Deve lanciare IllegalArgumentException se il periodo è nullo");
        assertThrows(IllegalArgumentException.class, () -> new GameTimerImpl(this.clock, Duration.ZERO),
            "Deve lanciare IllegalArgumentException se il periodo è zero");
        assertThrows(IllegalArgumentException.class, () -> new GameTimerImpl(this.clock, LONG_PERIOD.negated()),
            "Deve lanciare IllegalArgumentException se il periodo è negativo");
        assertThrows(IllegalArgumentException.class, () -> this.timer.onTick(null),
            "Deve lanciare IllegalArgumentException se il listener è nullo");
    }

    /**
     * Tests that a new timer is stopped and at zero.
     */
    @Test
    void newTimerIsStoppedAtZero() {
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        this.clock.advance(STEP);
        assertEquals(Duration.ZERO, this.timer.getElapsed(), AT_ZERO);
    }

    /**
     * Tests that the timer built with the default constructor measures the real time.
     */
    @Test
    void defaultTimerMeasuresRealTime() {
        final GameTimer realTimer = new GameTimerImpl();
        realTimer.start();
        assertTrue(realTimer.isRunning(), RUNNING);
        // aspetto che passi un po' di tempo vero
        assertTimeoutPreemptively(TIMEOUT, () -> {
            while (realTimer.getElapsed().isZero()) {
                Thread.onSpinWait();
            }
        }, "Il tempo deve crescere");
        realTimer.stop();
        assertFalse(realTimer.isRunning(), NOT_RUNNING);
    }

    /**
     * Tests that the elapsed time grows while the timer is running.
     */
    @Test
    void elapsedTimeGrowsWhileRunning() {
        this.timer.start();
        assertTrue(this.timer.isRunning(), RUNNING);
        this.clock.advance(STEP);
        assertEquals(STEP, this.timer.getElapsed(), ELAPSED);
        this.clock.advance(OTHER_STEP);
        assertEquals(STEP.plus(OTHER_STEP), this.timer.getElapsed(), "Il tempo deve continuare a crescere");
    }

    /**
     * Tests that during a pause the time does not change.
     */
    @Test
    void pauseFreezesTheElapsedTime() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.clock.advance(OTHER_STEP);
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(STEP, this.timer.getElapsed(), "In pausa il tempo non deve cambiare");
    }

    /**
     * Tests that after a resume the time spent in pause is not counted.
     */
    @Test
    void resumeSkipsThePausedTime() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.clock.advance(LONG_PERIOD);
        this.timer.resume();
        this.clock.advance(OTHER_STEP);
        assertTrue(this.timer.isRunning(), RUNNING);
        assertEquals(STEP.plus(OTHER_STEP), this.timer.getElapsed(), "Il tempo in pausa non deve essere contato");
    }

    /**
     * Tests that the time is right after more than one pause.
     */
    @Test
    void severalPausesAddUp() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.timer.resume();
        this.clock.advance(STEP);
        this.timer.pause();
        this.timer.resume();
        this.clock.advance(OTHER_STEP);
        assertEquals(STEP.plus(STEP).plus(OTHER_STEP), this.timer.getElapsed(), "I tempi tra le pause si devono sommare");
    }

    /**
     * Tests that stop keeps the time reached.
     */
    @Test
    void stopKeepsTheFinalTime() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.stop();
        this.clock.advance(OTHER_STEP);
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(STEP, this.timer.getElapsed(), "Dopo stop il tempo deve restare quello raggiunto");
    }

    /**
     * Tests that stop during a pause keeps the time of the pause.
     */
    @Test
    void stopWhilePausedKeepsThePausedTime() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.clock.advance(OTHER_STEP);
        this.timer.stop();
        assertEquals(STEP, this.timer.getElapsed(), "Dopo stop in pausa il tempo deve restare quello della pausa");
    }

    /**
     * Tests that a new start after stop counts again from zero.
     */
    @Test
    void startAfterStopCountsFromZero() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.stop();
        this.timer.start();
        this.clock.advance(OTHER_STEP);
        assertEquals(OTHER_STEP, this.timer.getElapsed(), "Ripartendo il tempo deve ricominciare da zero");
    }

    /**
     * Tests that start while the timer is running does nothing.
     */
    @Test
    void startWhileRunningIsIgnored() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.start();
        this.clock.advance(OTHER_STEP);
        assertEquals(STEP.plus(OTHER_STEP), this.timer.getElapsed(), ELAPSED);
        assertEquals(1, tickThreads().size(), ONE_THREAD);
    }

    /**
     * Tests that start during a pause does nothing.
     */
    @Test
    void startWhilePausedIsIgnored() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.timer.start();
        this.clock.advance(OTHER_STEP);
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(STEP, this.timer.getElapsed(), ELAPSED);
    }

    /**
     * Tests that pause on a timer that is not running does nothing.
     */
    @Test
    void pauseWithoutARunningTimerIsIgnored() {
        this.timer.pause();
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(Duration.ZERO, this.timer.getElapsed(), AT_ZERO);
    }

    /**
     * Tests that resume without a pause does nothing.
     */
    @Test
    void resumeWithoutAPauseIsIgnored() {
        this.timer.resume();
        assertFalse(this.timer.isRunning(), "Resume senza pausa non deve far partire il cronometro");
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.resume();
        this.clock.advance(OTHER_STEP);
        assertEquals(STEP.plus(OTHER_STEP), this.timer.getElapsed(), ELAPSED);
        assertEquals(1, tickThreads().size(), ONE_THREAD);
    }

    /**
     * Tests that resume after stop does nothing.
     */
    @Test
    void resumeAfterStopIsIgnored() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.stop();
        this.timer.resume();
        this.clock.advance(OTHER_STEP);
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(STEP, this.timer.getElapsed(), ELAPSED);
    }

    /**
     * Tests that reset while running stops the timer and brings it back to zero.
     */
    @Test
    void resetWhileRunningStopsAtZero() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.reset();
        this.clock.advance(OTHER_STEP);
        assertFalse(this.timer.isRunning(), NOT_RUNNING);
        assertEquals(Duration.ZERO, this.timer.getElapsed(), AT_ZERO);
    }

    /**
     * Tests that reset during a pause stops the timer and brings it back to zero.
     */
    @Test
    void resetWhilePausedStopsAtZero() {
        this.timer.start();
        this.clock.advance(STEP);
        this.timer.pause();
        this.timer.reset();
        this.timer.resume();
        assertFalse(this.timer.isRunning(), "Dopo reset il resume non deve far ripartire il cronometro");
        assertEquals(Duration.ZERO, this.timer.getElapsed(), AT_ZERO);
    }

    /**
     * Tests that each tick receives the elapsed time.
     */
    @Test
    void ticksCarryTheElapsedTime() {
        final BlockingQueue<Duration> ticks = new LinkedBlockingQueue<>();
        this.timer = new GameTimerImpl(this.clock, TICK_PERIOD);
        this.timer.onTick(ticks::add);
        this.timer.start();
        this.clock.advance(STEP);
        assertTimeoutPreemptively(TIMEOUT, () -> {
            while (!STEP.equals(ticks.take())) {
                Thread.onSpinWait();
            }
        }, "Deve arrivare un tick con il tempo trascorso");
    }

    /**
     * Tests that the ticks stop during a pause and start again after resume.
     *
     * @throws InterruptedException if a wait is interrupted
     */
    @Test
    void ticksStopDuringAPauseAndRestartOnResume() throws InterruptedException {
        final Semaphore ticks = startTickingTimer();
        assertTick(ticks);
        this.timer.pause();
        assertNoTickThreadLeft();
        ticks.drainPermits(); // butto via i tick arrivati prima della pausa
        this.timer.resume();
        assertTick(ticks);
    }

    /**
     * Tests that stop ends the tick thread.
     *
     * @throws InterruptedException if a wait is interrupted
     */
    @Test
    void stopEndsTheTickThread() throws InterruptedException {
        assertTick(startTickingTimer());
        this.timer.stop();
        assertNoTickThreadLeft();
    }

    /**
     * Tests that reset ends the tick thread.
     *
     * @throws InterruptedException if a wait is interrupted
     */
    @Test
    void resetEndsTheTickThread() throws InterruptedException {
        assertTick(startTickingTimer());
        this.timer.reset();
        assertNoTickThreadLeft();
    }

    /**
     * Tests that the tick thread is a daemon, so it does not keep the application open.
     */
    @Test
    void tickThreadDoesNotKeepTheApplicationAlive() {
        this.timer.start();
        final List<Thread> threads = tickThreads();
        assertEquals(1, threads.size(), ONE_THREAD);
        assertTrue(threads.getFirst().isDaemon(), "Il thread dei tick deve essere daemon");
    }

    /**
     * Tests that the timer can be stopped from inside its own tick.
     *
     * @throws InterruptedException if a wait is interrupted
     */
    @Test
    void timerCanBeStoppedFromItsOwnTick() throws InterruptedException {
        final Semaphore stopped = new Semaphore(0);
        this.timer = new GameTimerImpl(this.clock, TICK_PERIOD);
        this.timer.onTick(elapsed -> {
            this.timer.stop();
            stopped.release();
        });
        this.timer.start();
        assertTick(stopped);
        assertFalse(this.timer.isRunning(), "Il cronometro fermato dal tick non deve essere in funzione");
    }

    /**
     * Tests that calls from many threads at the same time leave the timer in a valid state.
     */
    @Test
    void concurrentCallsLeaveTheTimerConsistent() {
        final GameTimer shared = new GameTimerImpl(System::nanoTime, TICK_PERIOD);
        this.timer = shared;
        final List<Runnable> actions = List.of(
            shared::start,
            shared::pause,
            shared::resume,
            shared::stop,
            shared::reset,
            () -> assertFalse(shared.getElapsed().isNegative(), "Il tempo non deve mai essere negativo")
        );
        // più thread chiamano insieme i metodi del cronometro
        assertTimeoutPreemptively(TIMEOUT, () -> {
            try (ExecutorService executor = Executors.newFixedThreadPool(WORKERS)) {
                final List<Future<?>> results = new ArrayList<>();
                for (int worker = 0; worker < WORKERS; worker++) {
                    final int offset = worker;
                    results.add(executor.submit(() -> runOperations(actions, offset)));
                }
                for (final Future<?> result : results) {
                    result.get();
                }
            }
        }, "Le chiamate da più thread non devono bloccare il cronometro");
        shared.stop();
        assertFalse(shared.isRunning(), NOT_RUNNING);
    }

    private static void runOperations(final List<Runnable> actions, final int offset) {
        for (int operation = 0; operation < OPERATIONS; operation++) {
            actions.get((operation + offset) % actions.size()).run();
        }
    }

    // cronometro con tick veloci: il semaforo conta i tick arrivati
    private Semaphore startTickingTimer() {
        final Semaphore ticks = new Semaphore(0);
        this.timer = new GameTimerImpl(this.clock, TICK_PERIOD);
        this.timer.onTick(elapsed -> ticks.release());
        this.timer.start();
        return ticks;
    }

    private static void assertTick(final Semaphore ticks) throws InterruptedException {
        assertTrue(ticks.tryAcquire(TIMEOUT.toSeconds(), TimeUnit.SECONDS), "Deve arrivare almeno un tick");
    }

    private static void assertNoTickThreadLeft() throws InterruptedException {
        for (final Thread thread : tickThreads()) {
            thread.join(TIMEOUT.toMillis());
            assertFalse(thread.isAlive(), "Il thread dei tick deve essere terminato");
        }
    }

    // cerca i thread dei tick tra quelli attivi
    private static List<Thread> tickThreads() {
        return Thread.getAllStackTraces().keySet().stream()
            .filter(thread -> GameTimerImpl.TICK_THREAD_NAME.equals(thread.getName()))
            .toList();
    }

    // orologio finto, il tempo avanza solo quando lo dice il test
    private static final class FakeClock implements LongSupplier {

        // non parte da zero, così i test falliscono se il cronometro si dimentica di sottrarre l'inizio
        private static final long START = 1_000L;

        private final AtomicLong nanos = new AtomicLong(START);

        void advance(final Duration time) {
            this.nanos.addAndGet(time.toNanos());
        }

        @Override
        public long getAsLong() {
            return this.nanos.get();
        }
    }
}
