package com.demo.shop.legacy.removedapi;

import javax.activation.MimetypesFileTypeMap;
import javax.annotation.PostConstruct;
import javax.xml.bind.DatatypeConverter;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.ws.WebServiceException;
import org.omg.CORBA.ORB;

import java.io.StringWriter;

/**
 * CASE A3 — Java EE / CORBA modules that shipped inside JDK 8 and were removed
 * in Java 11 (JEP 320): JAXB, JAX-WS, JAF (javax.activation), Common Annotations
 * (javax.annotation), CORBA (org.omg.*).
 *
 * Java 8 : compiles — the classes are part of the JDK.
 * Java 11+ (plain JDK): "package javax.xml.bind does not exist", etc.
 *
 * IMPORTANT for a migration tool: inside THIS Spring Boot 2.7 project the
 * javax.annotation, javax.xml.bind and javax.activation imports may still compile
 * on Java 25, because Boot 2.7 / Hibernate 5.6 pull jakarta.annotation-api 1.3.x,
 * jakarta.xml.bind-api 2.3.x and jakarta.activation-api 1.2.x (which still use the
 * javax.* package names). They break for real when moving to Spring Boot 3 /
 * Jakarta EE 9+ (package rename javax -> jakarta). JAX-WS and CORBA have no such
 * transitive provider here and fail straight away.
 *
 * Migration: add explicit dependencies (jakarta.xml.bind-api + jaxb-runtime,
 * jakarta.annotation-api, jakarta.xml.ws-api, ...) and rename javax.* -> jakarta.*;
 * replace DatatypeConverter with java.util.Base64 / HexFormat (Java 17+);
 * replace CORBA with a modern RPC (REST/gRPC) — there is no drop-in.
 */
public class LegacyJavaEeApis {

    @XmlRootElement(name = "invoice")
    public static class InvoiceXml {
        @XmlElement public String orderNumber;
        @XmlElement public String total;
    }

    private JAXBContext jaxbContext;

    @PostConstruct
    public void init() throws Exception {
        jaxbContext = JAXBContext.newInstance(InvoiceXml.class);
    }

    public String toXml(InvoiceXml invoice) throws Exception {
        Marshaller m = jaxbContext.createMarshaller();
        m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        StringWriter out = new StringWriter();
        m.marshal(invoice, out);
        return out.toString();
    }

    public String checksumHex(byte[] payload) {
        return DatatypeConverter.printHexBinary(payload);
    }

    public String encodeBase64(byte[] payload) {
        return DatatypeConverter.printBase64Binary(payload);
    }

    public String contentTypeOf(String fileName) {
        return new MimetypesFileTypeMap().getContentType(fileName);
    }

    public RuntimeException wrapSoapFailure(Exception cause) {
        return new WebServiceException("Legacy SOAP pricing service failed", cause);
    }

    public Object legacyInventoryOrb(String[] args) {
        return ORB.init(args, null);
    }
}
