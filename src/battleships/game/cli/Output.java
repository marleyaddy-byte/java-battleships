package battleships.game.cli;

import java.util.concurrent.locks.ReentrantLock;

public class Output {

    public static final Output INSTANCE = new Output();


    // ReentrantLock inherently tracks thread ownership and handles blocking
    private final ReentrantLock controlLock = new ReentrantLock();

    /**
     * Call this to claim exclusive rights over the target method.
     * If another thread has control, this will block until it is released.
     */
    public void takeControl(String message) {
        this.controlLock.lock();
        if (message != null) { println(message); }
    }

    /**
     * Call this to release exclusive control so other threads can claim it.
     */
    public void releaseControl(String message) {
        // Checking ensures a thread doesn't accidentally unlock if it doesn't own it
        if (this.controlLock.isHeldByCurrentThread()) {
            if (message != null) { println(message); }
            this.controlLock.unlock();
        }
    }

    /**
     * The protected target method.
     */
    public void print(Object o) {
        // Optional Safety Guard: Ensures a thread hasn't forgotten to call takeControl()
        if (!this.controlLock.isHeldByCurrentThread()) {
            System.out.println("Tried to print: " + o);
            throw new IllegalStateException("Current thread must call takeControl() before invoking this method.");
        }

        System.out.print(o);
    }

    public void println(Object o) {
        print(o);
        System.out.println();
    }


}
