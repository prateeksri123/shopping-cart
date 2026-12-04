package com.demo.shop.legacy.removedapi;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;
import sun.reflect.Reflection;

import java.io.IOException;

/**
 * CASE A4 — JDK-internal sun.* classes that disappeared.
 *
 *   sun.misc.BASE64Encoder / BASE64Decoder   removed in Java 9
 *   sun.reflect.Reflection.getCallerClass    moved to jdk.internal (not exported) in Java 9
 *
 * Java 8 : compiles (warning: "is internal proprietary API and may be removed").
 * Java 9+: "package sun.misc ... cannot find symbol" / "package sun.reflect does not exist".
 *
 * Migration: java.util.Base64 (Java 8+), StackWalker.getCallerClass() (Java 9+).
 */
public class LegacyInternalApis {

    public String encodeToken(byte[] raw) {
        return new BASE64Encoder().encode(raw);
    }

    public byte[] decodeToken(String token) throws IOException {
        return new BASE64Decoder().decodeBuffer(token);
    }

    public String callerName() {
        Class<?> caller = Reflection.getCallerClass(2);
        return caller == null ? "unknown" : caller.getName();
    }
}
