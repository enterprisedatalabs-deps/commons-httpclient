/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestHeader.java,v 1.1.2.3 2001/08/17 19:21:34 rwaldhoff Exp $
 * $Revision: 1.1.2.3 $
 * $Date: 2001/08/17 19:21:34 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import junit.framework.*;

/**
 * Simple tests for {@link NameValuePair}.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestHeader.java,v 1.1.2.3 2001/08/17 19:21:34 rwaldhoff Exp $
 */
public class TestHeader extends TestNVP {

    // ------------------------------------------------------------ Constructor
    public TestHeader(String testName) {
        super(testName);
    }

    // ------------------------------------------------------------------- Main
    public static void main(String args[]) {
        String[] testCaseName = { TestHeader.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

    // ------------------------------------------------------- TestCase Methods

    public static Test suite() {
        return new TestSuite(TestHeader.class);
    }

    // ------------------------------------------------------ Protected Methods

    protected NameValuePair makePair() {
        return new Header();
    }

    protected NameValuePair makePair(String name, String value) {
        return new Header(name,value);
    }


    // ----------------------------------------------------------- Test Methods

    public void testToExternalFormNull() {
        Header header = (Header)makePair();
        assertEquals(": \r\n",header.toExternalForm());
    }

    public void testToExternalFormNullName() {
        Header header = (Header)makePair(null,"value");
        assertEquals(": value\r\n",header.toExternalForm());
    }

    public void testToExternalFormNullValue() {
        Header header = (Header)makePair("name",null);
        assertEquals("name: \r\n",header.toExternalForm());
    }

    public void testToExternalForm() {
        Header header = (Header)makePair("a","b");
        assertEquals("a: b\r\n",header.toExternalForm());
    }

    public void testNotEqualToNVP() {
        NameValuePair header = makePair("a","b");
        NameValuePair pair = new NameValuePair("a","b");
        assert(!header.equals(pair));
        assert(!pair.equals(header));
    }
}
