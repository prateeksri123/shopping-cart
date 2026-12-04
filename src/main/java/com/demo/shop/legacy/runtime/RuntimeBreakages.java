package com.demo.shop.legacy.runtime;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Permission;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * CASES R1-R9 — code that compiles on BOTH Java 8 and Java 25 but fails or
 * behaves differently at RUNTIME on Java 25. A migration tool that only checks
 * compilation will miss all of these.
 *
 * Run it:  java com.demo.shop.legacy.runtime.RuntimeBreakages
 * Each case prints OK (Java 8 behaviour) or BROKEN (with the exception/result).
 */
public class RuntimeBreakages {

    /** R1 — system class loader is no longer a URLClassLoader (Java 9+). -> ClassCastException */
    static String r1ClasspathScan() {
        URL[] urls = ((URLClassLoader) ClassLoader.getSystemClassLoader()).getURLs();
        return urls.length + " classpath entries";
    }

    /** R2 — version-string parsing that assumes "1.x". Java 9+ returns "25.0.x". -> wrong major version */
    static String r2JavaVersionCheck() {
        String version = System.getProperty("java.version");          // "1.8.0_392" vs "25.0.1"
        int major = Integer.parseInt(version.split("\\.")[1]);           // 8 on Java 8, 0 on Java 25
        if (major < 8) {
            throw new IllegalStateException("Java 8+ required, detected major=" + major
                    + " from java.version=" + version);
        }
        return "major=" + major;
    }

    /** R3 — boot class path property is gone (Java 9+). -> NullPointerException */
    static String r3BootClassPath() {
        String[] entries = System.getProperty("sun.boot.class.path").split(File.pathSeparator);
        return entries.length + " boot entries";
    }

    /** R4 — deep reflection into JDK internals; strong encapsulation (Java 16+). -> InaccessibleObjectException */
    static String r4ReflectIntoString() throws Exception {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);
        char[] chars = (char[]) value.get("SKU-1");                      // also byte[] since Java 9
        return "read " + chars.length + " chars";
    }

    /** R5 — Security Manager permanently disabled (Java 24, JEP 486). -> UnsupportedOperationException */
    static String r5SecurityManager() {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything; a real app would restrict file/network access here
            }
        });
        System.setSecurityManager(null);
        return "installed and removed";
    }

    /** R6 — Nashorn removed (Java 15); lookup by name returns null. -> NullPointerException */
    static String r6ScriptEngine() throws Exception {
        ScriptEngine js = new ScriptEngineManager().getEngineByName("nashorn");
        Object result = js.eval("var total = 120; total > 100 ? total * 0.9 : total");
        return "discounted total=" + result;
    }

    /** R7 — Thread.stop() still compiles but always throws (Java 20+). -> UnsupportedOperationException */
    @SuppressWarnings("deprecation")
    static String r7ThreadStop() throws Exception {
        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException ignored) {
                    // exit
                }
            }
        });
        worker.setDaemon(true);
        worker.start();
        worker.stop();
        worker.join(2000);
        return "worker stopped";
    }

    /** R8 — legacy ISO-639 code "iw" (Hebrew) now maps to "he" (Java 17+). -> different value */
    static String r8LegacyLocaleCode() {
        @SuppressWarnings("deprecation")
        Locale hebrew = new Locale("iw", "IL");
        String lang = hebrew.getLanguage();
        if (!"iw".equals(lang)) {
            throw new IllegalStateException("expected 'iw' but got '" + lang + "'");
        }
        return "language=" + lang;
    }

    /** R9 — CLDR locale data (default since Java 9; CLDR 42 in Java 20) changes formatted dates.
     *  Java 20+ adds a comma and uses a NARROW NO-BREAK SPACE before AM/PM, so hard-coded
     *  strings no longer parse. -> ParseException */
    static String r9DateFormatting() throws Exception {
        DateFormat fmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2026, Calendar.JANUARY, 15, 13, 30, 0);
        String formatted = fmt.format(cal.getTime());
        Date parsed = fmt.parse("Jan 15, 2026 1:30:00 PM");               // string stored by the Java 8 app
        return "formatted='" + formatted.replace(' ', '_') + "' parsed=" + (parsed != null);
    }

    public static void main(String[] args) {
        System.out.println("Running on Java " + System.getProperty("java.version"));
        Map<String, Case> cases = new LinkedHashMap<String, Case>();
        cases.put("R1 URLClassLoader cast", new Case() { public String run() { return r1ClasspathScan(); } });
        cases.put("R2 java.version parse", new Case() { public String run() { return r2JavaVersionCheck(); } });
        cases.put("R3 sun.boot.class.path", new Case() { public String run() { return r3BootClassPath(); } });
        cases.put("R4 reflect String.value", new Case() { public String run() throws Exception { return r4ReflectIntoString(); } });
        cases.put("R5 SecurityManager", new Case() { public String run() { return r5SecurityManager(); } });
        cases.put("R6 Nashorn by name", new Case() { public String run() throws Exception { return r6ScriptEngine(); } });
        cases.put("R7 Thread.stop()", new Case() { public String run() throws Exception { return r7ThreadStop(); } });
        cases.put("R8 Locale \"iw\"", new Case() { public String run() { return r8LegacyLocaleCode(); } });
        cases.put("R9 date format/parse", new Case() { public String run() throws Exception { return r9DateFormatting(); } });

        List<String> broken = new ArrayList<String>();
        for (Map.Entry<String, Case> e : cases.entrySet()) {
            String line;
            try {
                line = "OK      " + e.getValue().run();
            } catch (Throwable t) {
                line = "BROKEN  " + t.getClass().getSimpleName() + ": " + t.getMessage();
                broken.add(e.getKey());
            }
            System.out.printf("%-24s %s%n", e.getKey(), line);
        }
        System.out.println(broken.isEmpty() ? "All cases behave as on Java 8."
                : broken.size() + " case(s) broken: " + broken);
    }

    interface Case {
        String run() throws Exception;
    }
}
