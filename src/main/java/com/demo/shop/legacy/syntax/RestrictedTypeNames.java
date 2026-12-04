package com.demo.shop.legacy.syntax;

/**
 * CASE S2 — types named after words that later became restricted identifiers.
 *
 * Java 8 : all compile (they were ordinary identifiers).
 * Java 10+: 'var'     can no longer name a type.
 * Java 14+: 'yield'   can no longer name a type.
 * Java 16+: 'record'  can no longer name a type.
 * Java 17+: 'sealed' and 'permits' can no longer name a type.
 *
 * Note: these words are still legal as VARIABLE and METHOD names, so a migration
 * tool must rename only the type declarations and their usages.
 *
 * Migration: rename the types (e.g. var -> Variable, record -> AuditRecord).
 */
public class RestrictedTypeNames {

    /** A "variable" used by a pricing rule engine. */
    public static class var {
        public String name;
        public double value;
    }

    /** Yield (profit margin) of a product. */
    public static class yield {
        public double percent;
    }

    /** An audit record row. */
    public static class record {
        public String action;
        public long timestamp;
    }

    public static class sealed {
        public boolean tamperProof = true;
    }

    public static class permits {
        public String[] roles = new String[0];
    }

    public double apply() {
        var discount = new var();            // in Java 8 this is "a variable of type var"
        discount.name = "WINTER";
        discount.value = 0.15;

        yield margin = new yield();
        margin.percent = 22.5;

        record audit = new record();
        audit.action = "PRICE_RULE_APPLIED";
        audit.timestamp = System.currentTimeMillis();

        sealed seal = new sealed();
        permits access = new permits();

        return seal.tamperProof && access.roles.length == 0
                ? margin.percent * (1 - discount.value)
                : 0;
    }
}
