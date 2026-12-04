package com.demo.shop.legacy.syntax;

/**
 * CASE S3 — calling a method named 'yield' without a qualifier.
 *
 * Java 8 : compiles.
 * Java 14+: error "invalid use of a restricted identifier 'yield'"
 *           ('yield' is now a statement inside switch expressions).
 *
 * Migration: qualify the call — this.yield(..), Thread.yield(), ClassName.yield(..).
 */
public class UnqualifiedYieldCall {

    /** Own method called 'yield'. */
    static double yield(double cost, double price) {
        return (price - cost) / price * 100;
    }

    public double marginFor(double cost, double price) {
        return yield(cost, price);               // unqualified call -> error on 14+
    }

    /** Very common in old code: a Thread subclass calling yield() directly. */
    public static class StockSyncWorker extends Thread {
        private volatile boolean running = true;

        @Override
        public void run() {
            while (running) {
                syncOnce();
                yield();                         // unqualified Thread.yield() -> error on 14+
            }
        }

        private void syncOnce() {
            running = false;
        }
    }
}
