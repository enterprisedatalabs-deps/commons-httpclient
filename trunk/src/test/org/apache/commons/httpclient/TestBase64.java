/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/Attic/TestBase64.java,v 1.1 2001/08/02 16:27:06 rwaldhoff Exp $
 * $Revision: 1.1 $
 * $Date: 2001/08/02 16:27:06 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import junit.framework.*;
import java.util.Random;

/**
 * Simple tests of Base64.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestBase64.java,v 1.1 2001/08/02 16:27:06 rwaldhoff Exp $
 */
public class TestBase64 extends TestCase {

    // ------------------------------------------------------------ Constructor
    public TestBase64(String testName) {
        super(testName);
    }

    // ------------------------------------------------------------------- Main
    public static void main(String args[]) {
        String[] testCaseName = { TestBase64.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

    // ------------------------------------------------------- TestCase Methods
    public static Test suite() {
        return new TestSuite(TestBase64.class);
    }

    public void setUp() throws Exception {
    }

    private Random _rand = new Random();

    // encode/decode random arrays from size 1 to size 11
    public void testEncodeDecodeSmall() {
        for(int i=1;i<12;i++) {
            byte[] data = new byte[i];
            _rand.nextBytes(data);
            byte[] enc =  Base64.encode(data);
            assert(Base64.isBase64(new String(enc)));
            byte[] data2 = Base64.decode(enc);
            assert(toString(data) + ";" +  toString(data2),isEqual(data,data2));
        }
    }

    // encode/decode a large random array
    public void testEncodeDecodeRandom() {
        for(int i=1;i<5;i++) {
            byte[] data = new byte[_rand.nextInt(10000)+1];
            _rand.nextBytes(data);
            byte[] enc =  Base64.encode(data);
            assert(Base64.isBase64(new String(enc)));
            byte[] data2 = Base64.decode(enc);
            assert(isEqual(data,data2));
        }
    }

    public void testBrownFox() {
        String str = "The quick brown fox jumped over the lazy dogs.";
        byte[] strbytes = str.getBytes();
        String enc = "VGhlIHF1aWNrIGJyb3duIGZveCBqdW1wZWQgb3ZlciB0aGUgbGF6eSBkb2dzLg==";
        byte[] encbytes = enc.getBytes();

        assert(!Base64.isBase64(str));
        assert(Base64.isBase64(enc));

        byte[] encstrbytes = Base64.encode(strbytes);

        assertEquals(enc,new String(encstrbytes));

        assert(isEqual(strbytes,Base64.decode(encstrbytes)));

        assertEquals(enc,new String(encstrbytes));
    }

    // --------------------------------------------------------- Privae Methods
    private boolean isEqual(byte[] a, byte[] b) {
        if(a.length < 1) { return false; }
        if(a.length != b.length) { return false; }
        for(int i=0;i<a.length;i++) {
            if(a[i] != b[i]) { return false; }
        }
        return true;
    }

    private String toString(byte[] data) {
        StringBuffer buf = new StringBuffer();
        for(int i=0;i<data.length;i++) {
            buf.append(data[i]);
            if(i != data.length-1) {
                buf.append(",");
            }
        }
        return buf.toString();
    }
}
