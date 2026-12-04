package com.demo.shop.legacy.removedapi;

/**
 * CASE A1 — Thread / ThreadGroup methods that were deleted from the JDK.
 *
 *   Thread.stop(Throwable)              removed in Java 11
 *   Thread.destroy()                    removed in Java 11
 *   Thread.countStackFrames()           removed in Java 14
 *   Thread.suspend() / resume()         removed in Java 23
 *   ThreadGroup.stop/suspend/resume()   removed in Java 23
 *   ThreadGroup.allowThreadSuspension() removed in Java 21
 *
 * Java 8 : compiles (deprecation warnings).
 * Java 25: "cannot find symbol".
 *
 * Migration: cooperative cancellation — interrupt() + an isInterrupted()/volatile flag
 * check, or ExecutorService.shutdownNow() / Future.cancel(true).
 */
@SuppressWarnings("deprecation")
public class LegacyThreadControl {

    public void abortImport(Thread importThread) {
        importThread.stop(new IllegalStateException("import aborted by admin"));
    }

    public void killHungWorker(Thread worker) {
        worker.destroy();
    }

    public int stackDepth(Thread t) {
        t.suspend();
        try {
            return t.countStackFrames();
        } finally {
            t.resume();
        }
    }

    public void pauseAllWorkers(ThreadGroup workers) {
        workers.allowThreadSuspension(true);
        workers.suspend();
    }

    public void resumeAllWorkers(ThreadGroup workers) {
        workers.resume();
    }

    public void stopAllWorkers(ThreadGroup workers) {
        workers.stop();
    }
}
