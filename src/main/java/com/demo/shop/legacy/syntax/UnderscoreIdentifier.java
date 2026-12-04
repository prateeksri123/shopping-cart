package com.demo.shop.legacy.syntax;

/**
 * CASE S1 — '_' used as an identifier.
 *
 * Java 8 : compiles (warning: "'_' used as an identifier").
 * Java 9+: error — '_' became a keyword.
 * Java 22+: '_' is the "unnamed variable", so declaring it is legal again but
 *           READING it, or naming a method/field '_', is still an error.
 *
 * Migration: rename every '_' identifier (e.g. to 'unused', 'ignored', 'value').
 */
public class UnderscoreIdentifier {

    private int _ = 0;                       // field named _

    public int _() {                         // method named _
        return _;
    }

    public int sumQuantities(int[] quantities) {
        int _ = 0;                           // local named _ (shadows the field)
        for (int q : quantities) {
            _ += q;                          // read + write of _
        }
        return _;
    }

    public String firstSku(String[] skus) {
        try {
            return skus[0];
        } catch (ArrayIndexOutOfBoundsException _) {   // catch parameter named _
            return "NONE";
        }
    }
}
