/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestAllExternal.java,v 1.3 2001/08/03 16:57:29 rwaldhoff Exp $
 * $Revision: 1.3 $
 * $Date: 2001/08/03 16:57:29 $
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
 * @author Rodney Waldhoff
 * @version $Id: TestAllExternal.java,v 1.3 2001/08/03 16:57:29 rwaldhoff Exp $
 */
public class TestAllExternal extends TestCase {

    public TestAllExternal(String testName) {
        super(testName);
    }

    public static Test suite() {
        TestSuite suite = new TestSuite();
        suite.addTest(TestBase64.suite());
        suite.addTest(TestCookie.suite());
        suite.addTest(TestHttps.suite());
        suite.addTest(TestMethodsExternalHost.suite());
        suite.addTest(TestNVP.suite());
        suite.addTest(TestHeader.suite());
        return suite;
    }

    public static void main(String args[]) {
        String[] testCaseName = { TestAllExternal.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

}
