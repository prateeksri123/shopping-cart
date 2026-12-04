package com.demo.shop.legacy.removedapi;

import jdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.ScriptEngine;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.rmi.activation.Activatable;
import java.rmi.activation.ActivationID;
import java.util.jar.JarFile;
import java.util.jar.Pack200;

/**
 * CASE A6 — whole JDK features/packages that were deleted.
 *
 *   jdk.nashorn.* (Nashorn JavaScript engine)       removed in Java 15 (JEP 372)
 *   java.util.jar.Pack200                           removed in Java 14 (JEP 367)
 *   java.rmi.activation.* (RMI Activation)          removed in Java 17 (JEP 407)
 *   com.sun.awt.AWTUtilities                        removed in Java 11
 *
 * Java 8 : compiles.
 * Java 25: "package ... does not exist" / "cannot find symbol".
 *
 * Migration: Nashorn -> standalone org.openjdk.nashorn:nashorn-core or GraalJS;
 * Pack200 -> plain jar/zip compression; RMI Activation -> no replacement
 * (re-architect, e.g. REST + a process supervisor); AWTUtilities -> java.awt.Window APIs.
 */
public class LegacyMiscApis {

    /** Discount rules written in JavaScript, evaluated with Nashorn. */
    public Object evaluateDiscountRule(String js, double orderTotal) throws Exception {
        ScriptEngine engine = new NashornScriptEngineFactory().getScriptEngine();
        engine.put("total", orderTotal);
        return engine.eval(js);
    }

    /** Compresses the catalogue export jar for the legacy sync client. */
    public void packCatalogue(File jar, File out) throws Exception {
        Pack200.Packer packer = Pack200.newPacker();
        packer.properties().put(Pack200.Packer.EFFORT, "9");
        OutputStream os = new FileOutputStream(out);
        try {
            packer.pack(new JarFile(jar), os);
        } finally {
            os.close();
        }
    }

    /** Remote inventory service using RMI Activation. */
    public static abstract class ActivatableInventory extends Activatable {
        protected ActivatableInventory(ActivationID id, int port) throws java.rmi.RemoteException {
            super(id, port);
        }
    }

    /** Old translucent splash screen for the desktop admin client. */
    public void makeTranslucent(java.awt.Window splash) {
        com.sun.awt.AWTUtilities.setWindowOpacity(splash, 0.85f);
    }
}
