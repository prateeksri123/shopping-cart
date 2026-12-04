package com.demo.shop.legacy.syntax;

import java.util.ArrayList;
import java.util.List;

/**
 * CASE S4 — overload ambiguity introduced by a new JDK method.
 *
 * Java 8 : list.toArray(null) resolves to toArray(T[]) (and throws NPE at runtime,
 *          but it compiles; it shows up in old tests and "defensive" code).
 * Java 11+: Collection.toArray(IntFunction) was added, so the call is ambiguous
 *          -> "reference to toArray is ambiguous".
 *
 * Migration: cast the argument, e.g. toArray((Object[]) null), or remove the call.
 */
public class AmbiguousToArrayNull {

    public Object[] toArrayOrNull(List<String> skus) {
        try {
            return skus.toArray(null);           // ambiguous on 11+
        } catch (NullPointerException expected) {
            return null;
        }
    }

    public int count() {
        List<String> skus = new ArrayList<String>();
        skus.add("EL-1001");
        Object[] result = toArrayOrNull(skus);
        return result == null ? 0 : result.length;
    }
}
