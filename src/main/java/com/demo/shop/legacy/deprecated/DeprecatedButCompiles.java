package com.demo.shop.legacy.deprecated;

import java.applet.Applet;
import java.net.URL;
import java.util.Locale;
import java.util.Observable;
import java.util.Observer;

/**
 * CASES D1-D10 — Java 8 code that still compiles on Java 25 but produces
 * deprecation / "deprecated for removal" warnings. A build with -Werror (or
 * -Xlint:all -Werror) fails, and most of these APIs are scheduled for deletion.
 *
 *  D1  new Integer/Long/Double/Boolean(..)   deprecated (Java 9; flagged "for removal" in 16-21)
 *  D2  Object.finalize() override            deprecated for removal (Java 18, JEP 421)
 *  D3  Runtime.runFinalization()             deprecated for removal (Java 18)
 *  D4  Class.newInstance()                   deprecated (Java 9)
 *  D5  Thread.getId()                        deprecated (Java 19) -> threadId()
 *  D6  new Locale(String, String)            deprecated (Java 19) -> Locale.of(..)
 *  D7  new URL(String)                       deprecated (Java 20) -> URI.create(..).toURL()
 *  D8  java.util.Observable / Observer       deprecated (Java 9)
 *  D9  java.applet.Applet                    deprecated for removal (Java 17), removed in Java 26
 *  D10 strictfp                              redundant warning (Java 17, JEP 306)
 */
public class DeprecatedButCompiles {

    // D1 — boxing constructors
    public Object[] boxedPrices() {
        Integer qty = new Integer(3);
        Long id = new Long(42L);
        Double price = new Double("19.99");
        Boolean active = new Boolean(true);
        return new Object[] { qty, id, price, active };
    }

    // D2 — finalizer used to release a native/file handle
    public static class ReportFile {
        private boolean open = true;

        @Override
        protected void finalize() throws Throwable {
            open = false;
            super.finalize();
        }

        public boolean isOpen() {
            return open;
        }
    }

    // D3
    public void flushFinalizers() {
        System.gc();
        Runtime.getRuntime().runFinalization();
    }

    // D4 — reflective instantiation of pluggable price rules
    public Object loadRule(String className) throws Exception {
        return Class.forName(className).newInstance();
    }

    // D5
    public long currentThreadId() {
        return Thread.currentThread().getId();
    }

    // D6
    public Locale indiaLocale() {
        return new Locale("en", "IN");
    }

    // D7
    public URL paymentGatewayUrl() throws Exception {
        return new URL("https://payments.example.com/api/v1/charge");
    }

    // D8 — stock change notifications
    public static class StockLevel extends Observable {
        private int quantity;

        public void setQuantity(int quantity) {
            this.quantity = quantity;
            setChanged();
            notifyObservers(quantity);
        }

        public int getQuantity() {
            return quantity;
        }
    }

    public static class LowStockAlert implements Observer {
        public int lastSeen = -1;

        public void update(Observable o, Object arg) {
            lastSeen = (Integer) arg;
        }
    }

    // D9 — old in-browser catalogue viewer
    public static class CatalogueApplet extends Applet {
        @Override
        public void init() {
            setName("catalogue-viewer");
        }
    }

    // D10
    public strictfp double taxFor(double amount, double rate) {
        return amount * rate;
    }
}
