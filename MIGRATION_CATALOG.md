# Java 8 → Java 25 migration test cases

Everything under `src/main/java/com/demo/shop/legacy/` and `scripts/run-legacy.sh` **compiles and runs on Java 8** and **breaks on Java 25**. It is source-level code (syntax, JDK APIs, runtime behaviour, JVM flags), separate from library upgrades such as Spring Boot 2 → 3 or `javax` → `jakarta`.

All cases were checked with real compilers (OpenJDK 1.8.0_514 and 25.0.5); run `scripts/verify-legacy.sh` to repeat the checks.

## 1. Syntax: compiles on 8, compile error on 25 (`legacy/syntax`)

| ID | File | Java 8 construct | Breaks since | javac 25 error | Expected fix |
|---|---|---|---|---|---|
| S1 | `UnderscoreIdentifier` | `_` as field, method, local, catch parameter | 9 | `underscore not allowed here` | Rename (`ignored`, `total`, ...) |
| S2 | `RestrictedTypeNames` | Types named `var`, `yield`, `record`, `sealed`, `permits` | 10 / 14 / 16 / 17 / 17 | `'var' not allowed here` | Rename the type and all its usages; leave same-named variables/methods alone |
| S3 | `UnqualifiedYieldCall` | Unqualified `yield(..)` call (own method, or `Thread.yield()` inside a `Thread` subclass) | 14 | `invalid use of a restricted identifier 'yield'` | Qualify: `this.yield(..)`, `Thread.yield()` |
| S4 | `AmbiguousToArrayNull` | `list.toArray(null)` | 11 | `reference to toArray is ambiguous` | `toArray((Object[]) null)` or remove |
| S5 | `NewJdkMethodClashes` | User `threadId()` in a `Thread` subclass; `reversed()` / `addFirst()` / `getFirst()` in an `ArrayList` subclass | 19 / 21 | `cannot override ... overridden method is final`, `cannot implement reversed() in List` | Rename the user methods and their callers |

## 2. Removed JDK APIs: compiles on 8, "cannot find symbol" / "package does not exist" on 25 (`legacy/removedapi`)

| ID | File | APIs used | Removed in | Expected fix |
|---|---|---|---|---|
| A1 | `LegacyThreadControl` | `Thread.stop(Throwable)`, `destroy()`, `countStackFrames()`, `suspend()/resume()`; `ThreadGroup.stop/suspend/resume/allowThreadSuspension` | 11, 11, 14, 23; 21–23 | `interrupt()` plus a cancellation flag, `ExecutorService.shutdownNow()`, `Future.cancel(true)` |
| A2 | `LegacyRuntimeApis` | `Runtime/System.runFinalizersOnExit`, `Runtime.traceInstructions/traceMethodCalls`, `java.lang.Compiler` | 11, 13, 21 | Delete; use shutdown hooks or `Cleaner` |
| A3 | `LegacyJavaEeApis` | JAXB (`javax.xml.bind`), `javax.annotation.PostConstruct`, JAX-WS (`javax.xml.ws`), `javax.activation`, CORBA (`org.omg`) | 11 (JEP 320) | Add jakarta API + runtime dependencies; `DatatypeConverter` → `java.util.Base64` / `HexFormat`; CORBA has no drop-in replacement |
| A4 | `LegacyInternalApis` | `sun.misc.BASE64Encoder/Decoder`, `sun.reflect.Reflection.getCallerClass` | 9 | `java.util.Base64`, `StackWalker.getInstance(RETAIN_CLASS_REFERENCE).getCallerClass()` |
| A5 | `LegacySecurityApis` | `java.security.acl.*`, `javax.security.auth.Policy`, `SecurityManager.getInCheck/checkTopLevelWindow/checkMemberAccess` | 14, 17, 10/11 | Application-level roles; remove Security Manager checks (JEP 486) |
| A6 | `LegacyMiscApis` | Nashorn (`jdk.nashorn.*`), `java.util.jar.Pack200`, RMI Activation, `com.sun.awt.AWTUtilities` | 15, 14, 17, 11 | Nashorn → `org.openjdk.nashorn:nashorn-core` or GraalJS; Pack200 → plain jar; RMI Activation → redesign; `AWTUtilities` → `Window.setOpacity` |

> **Classpath caveat (A3):** in this Spring Boot 2.7 project, the `javax.annotation`, `javax.xml.bind` and `javax.activation` imports can still compile on Java 25. Boot 2.7 and Hibernate 5.6 pull in jakarta API jars 1.x/2.x, which still use the `javax.*` package names. With plain `javac` they fail; inside the Maven build they fail only after the move to Spring Boot 3 / Jakarta EE 9+. JAX-WS and CORBA fail in both cases. Your tool needs the resolved classpath to classify these correctly.

## 3. Runtime: compiles on both, fails when run on 25 (`legacy/runtime/RuntimeBreakages`)

Same `.class` files, two JVMs:

| ID | Code | Java 8 | Java 25 | Expected fix |
|---|---|---|---|---|
| R1 | `(URLClassLoader) ClassLoader.getSystemClassLoader()` | works | `ClassCastException` | Read `System.getProperty("java.class.path")` or use ClassGraph |
| R2 | `java.version.split("\\.")[1]` as the major version | `8` | `0`, so the version check fails | `Runtime.version().feature()` |
| R3 | `System.getProperty("sun.boot.class.path")` | value | `null`, then `NullPointerException` | Remove; use the module/jrt APIs |
| R4 | `String.class.getDeclaredField("value").setAccessible(true)` | works | `InaccessibleObjectException` | Remove the deep reflection (or `--add-opens` as a stop-gap) |
| R5 | `System.setSecurityManager(..)` | works | `UnsupportedOperationException` | Remove (JEP 486) |
| R6 | `getEngineByName("nashorn")` | engine | `null`, then `NullPointerException` | Add a standalone Nashorn or GraalJS dependency |
| R7 | `thread.stop()` | stops the thread | `UnsupportedOperationException` | `interrupt()` plus a cancellation flag |
| R8 | `new Locale("iw").getLanguage()` | `"iw"` | `"he"` | Compare against `"he"`, or normalise both |
| R9 | `DateFormat` MEDIUM/US parsing `"Jan 15, 2026 1:30:00 PM"` | parses | `ParseException` (CLDR adds a comma and U+202F before PM) | Fixed `DateTimeFormatter` patterns; or `-Djava.locale.providers=COMPAT` (removed in 23, so not an option for 25) |

Not reproducible as a single test case but worth a rule: **default charset is UTF-8 since Java 18 (JEP 400)**. `new String(bytes)`, `getBytes()`, `FileReader`/`FileWriter` and `Scanner(File)` without an explicit charset change behaviour on platforms whose old default wasn't UTF-8 (typically Windows).

## 4. Deprecated: compiles on 25 with warnings, fails under `-Werror` (`legacy/deprecated/DeprecatedButCompiles`)

| ID | Construct | Expected fix |
|---|---|---|
| D1 | `new Integer/Long/Double/Boolean(..)` | `valueOf(..)` / autoboxing |
| D2 | `finalize()` override | `Cleaner` / try-with-resources |
| D3 | `Runtime.runFinalization()` | Remove |
| D4 | `Class.newInstance()` | `getDeclaredConstructor().newInstance()` |
| D5 | `Thread.getId()` | `threadId()` |
| D6 | `new Locale(lang, country)` | `Locale.of(lang, country)` |
| D7 | `new URL(String)` | `URI.create(..).toURL()` |
| D8 | `java.util.Observable` / `Observer` | `PropertyChangeSupport` or `java.util.concurrent.Flow` |
| D9 | `java.applet.Applet` | Remove (Applet API removed in Java 26) |
| D10 | `strictfp` | Remove the modifier |

## 5. JVM flags (`scripts/run-legacy.sh`)

| Flag | Java 8 | Java 25 | Expected fix |
|---|---|---|---|
| `-XX:PermSize`, `-XX:MaxPermSize` | warning, ignored | `Unrecognized VM option`; JVM won't start | Remove (or `-XX:MaxMetaspaceSize`) |
| `-XX:+UseConcMarkSweepGC`, `-XX:+UseParNewGC`, `-XX:+UseCMSInitiatingOccupancyOnly` | OK | JVM won't start | Remove; G1 is the default (or `-XX:+UseZGC`) |
| `-XX:+AggressiveOpts` | OK | JVM won't start | Remove |
| `-XX:+PrintGCDateStamps` | OK | JVM won't start | `-Xlog:gc*:file=gc.log:time,uptime` |
| `-XX:+PrintGCDetails`, `-Xloggc:` | OK | deprecation warning | `-Xlog:gc*` |
