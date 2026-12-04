package com.demo.shop.legacy.removedapi;

import java.security.Principal;
import java.security.acl.Acl;
import java.security.acl.AclEntry;
import java.security.acl.Group;

/**
 * CASE A5 — security APIs that were deleted.
 *
 *   java.security.acl.* (Acl, Group, Owner, Permission ...)   removed in Java 14
 *   javax.security.auth.Policy                                removed in Java 17
 *   SecurityManager.getInCheck() / inCheck field              removed in Java 10
 *   SecurityManager.checkTopLevelWindow / checkSystemClipboardAccess /
 *       checkAwtEventQueueAccess / checkMemberAccess          removed in Java 11
 *
 * Java 8 : compiles (deprecation warnings).
 * Java 25: "package java.security.acl does not exist" / "cannot find symbol".
 *
 * Migration: java.security.acl -> application-level roles (e.g. Spring Security
 * authorities); javax.security.auth.Policy -> java.security.Policy (itself deprecated);
 * SecurityManager checks -> remove (the Security Manager is permanently disabled
 * in Java 24, JEP 486).
 */
@SuppressWarnings("deprecation")
public class LegacySecurityApis {

    public boolean canRefund(Acl acl, Principal user, java.security.acl.Permission refund) {
        return acl.checkPermission(user, refund);
    }

    public boolean isAdmin(Group admins, Principal user) {
        return admins.isMember(user);
    }

    public int entryCount(Acl acl) {
        int n = 0;
        java.util.Enumeration<AclEntry> e = acl.entries();
        while (e.hasMoreElements()) {
            e.nextElement();
            n++;
        }
        return n;
    }

    public Object currentAuthPolicy() {
        return javax.security.auth.Policy.getPolicy();
    }

    public boolean securityCheckInProgress(SecurityManager sm) {
        return sm.getInCheck();
    }

    public boolean mayOpenWindow(SecurityManager sm) {
        return sm.checkTopLevelWindow(null);
    }

    public void verifyReflectionAccess(SecurityManager sm) {
        sm.checkMemberAccess(LegacySecurityApis.class, java.lang.reflect.Member.DECLARED);
    }
}
