/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestHeaderElement.java,v 1.1.2.1 2001/08/17 02:24:16 rwaldhoff Exp $
 * $Revision: 1.1.2.1 $
 * $Date: 2001/08/17 02:24:16 $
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
 * Simple tests for {@link HeaderElement}.
 *
 * @author Rodney Waldhoff
 * @author <a href="mailto:bcholmes@interlog.com">B.C. Holmes</a>
 * @author <a href="mailto:jericho@thinkfree.com">Park, Sung-Gu</a>
 * @version $Id: TestHeaderElement.java,v 1.1.2.1 2001/08/17 02:24:16 rwaldhoff Exp $
 */
public class TestHeaderElement extends TestNVP {

    // ------------------------------------------------------------ Constructor
    public TestHeaderElement(String testName) {
        super(testName);
    }

    // ------------------------------------------------------------------- Main
    public static void main(String args[]) {
        String[] testCaseName = { TestHeaderElement.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

    // ------------------------------------------------------- TestCase Methods

    public static Test suite() {
        return new TestSuite(TestHeaderElement.class);
    }

    // ------------------------------------------------------ Protected Methods

    protected NameValuePair makePair() {
        return new HeaderElement();
    }

    protected NameValuePair makePair(String name, String value) {
        return new HeaderElement(name,value);
    }


    // ----------------------------------------------------------- Test Methods

    public void testOldMain() throws Exception {
        // this is derived from the old main method in HeaderElement
        String headerValue = "name1 = value1; name2; name3=\"value3\" , name4=value4; " +
            "name5=value5, name6= ; name7 = value7; name8 = \" value8\"";
        HeaderElement[] elements = HeaderElement.parse(headerValue);
        // there are 3 elements
        assertEquals(3,elements.length);
        // 1st element
        assertEquals("name1",elements[0].getName());
        assertEquals("value1",elements[0].getValue());
        // 1st element has 2 parameters
        assertEquals(2,elements[0].parameters.length);
        assertEquals("name2",elements[0].parameters[0].getName());
        assert(null == elements[0].parameters[0].getValue());
        assertEquals("name3",elements[0].parameters[1].getName());
        assertEquals("value3",elements[0].parameters[1].getValue());
        // 2nd element
        assertEquals("name4",elements[1].getName());
        assertEquals("value4",elements[1].getValue());
        // 2nd element has 1 parameter
        assertEquals(1,elements[1].parameters.length);
        assertEquals("name5",elements[1].parameters[0].getName());
        assertEquals("value5",elements[1].parameters[0].getValue());
        // 3rd element
        assertEquals("name6",elements[2].getName());
        assert(null == elements[2].getValue());
        // 3rd element has 2 parameters
        assertEquals(2,elements[2].parameters.length);
        assertEquals("name7",elements[2].parameters[0].getName());
        assertEquals("value7",elements[2].parameters[0].getValue());
        assertEquals("name8",elements[2].parameters[1].getName());
        assertEquals(" value8",elements[2].parameters[1].getValue());
    }
}
