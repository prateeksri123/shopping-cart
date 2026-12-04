package com.demo.shop.legacy.syntax;

import java.util.ArrayList;

/**
 * CASE S5 — user methods that clash with methods the JDK added later.
 *
 * Code that subclasses a JDK type and happens to declare a method with the same
 * name as a newer JDK method stops compiling:
 *
 *  - Thread.threadId()                    added in Java 19 as FINAL
 *        -> "threadId() in Worker cannot override threadId() in Thread; overridden method is final"
 *  - List.reversed() / addFirst() / getFirst()  added in Java 21 (SequencedCollection)
 *        -> "return type String is not compatible with List<String>" etc.
 *
 * Java 8 : compiles.
 * Java 19+/21+: compile errors.
 *
 * Migration: rename the user methods (e.g. threadId -> workerId, reversed -> reversedLabel)
 * and update their callers.
 */
public class NewJdkMethodClashes {

    /** Worker thread that tracks its own id — clashes with final Thread.threadId() (19+). */
    public static class OrderWorker extends Thread {
        private final long workerId;

        public OrderWorker(long workerId) {
            this.workerId = workerId;
        }

        public long threadId() {
            return workerId;
        }
    }

    /** Custom SKU list — clashes with List.reversed()/addFirst()/getFirst() (21+). */
    public static class SkuList extends ArrayList<String> {

        /** Returns the SKUs joined in reverse order as a display label. */
        public String reversed() {
            StringBuilder sb = new StringBuilder();
            for (int i = size() - 1; i >= 0; i--) {
                sb.append(get(i));
                if (i > 0) {
                    sb.append(',');
                }
            }
            return sb.toString();
        }

        /** Adds at the front and reports whether the list changed. */
        public boolean addFirst(String sku) {
            add(0, sku);
            return true;
        }

        /** Returns the first SKU, or an empty string. */
        public Object getFirst() {
            return isEmpty() ? "" : get(0);
        }
    }

    public String demo() {
        SkuList list = new SkuList();
        list.add("BK-2001");
        list.addFirst("EL-1001");
        OrderWorker w = new OrderWorker(7L);
        return list.reversed() + " first=" + list.getFirst() + " worker=" + w.threadId();
    }
}
