package com.demo.shop.legacy.removedapi;

/**
 * CASE A2 — java.lang.Runtime / System / Compiler APIs that were deleted.
 *
 *   Runtime.runFinalizersOnExit / System.runFinalizersOnExit   removed in Java 11
 *   Runtime.traceInstructions / traceMethodCalls              removed in Java 13
 *   java.lang.Compiler (whole class)                           removed in Java 21
 *
 * Java 8 : compiles (deprecation warnings).
 * Java 25: "cannot find symbol".
 *
 * Migration: delete the calls (they were no-ops or unsafe); use shutdown hooks,
 * try-with-resources or java.lang.ref.Cleaner instead of finalizers-on-exit.
 */
@SuppressWarnings("deprecation")
public class LegacyRuntimeApis {

    public void configureShutdown() {
        Runtime.runFinalizersOnExit(true);
        System.runFinalizersOnExit(true);
    }

    public void enableTracing(boolean on) {
        Runtime.getRuntime().traceInstructions(on);
        Runtime.getRuntime().traceMethodCalls(on);
    }

    public void tuneJit() {
        Compiler.disable();
        Compiler.compileClass(LegacyRuntimeApis.class);
        Compiler.enable();
    }
}
