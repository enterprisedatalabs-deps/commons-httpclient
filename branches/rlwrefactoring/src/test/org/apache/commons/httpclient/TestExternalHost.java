/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestExternalHost.java,v 1.1.2.1 2001/08/13 16:02:57 rwaldhoff Exp $
 * $Revision: 1.1.2.1 $
 * $Date: 2001/08/13 16:02:57 $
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
 * A suite composed of only those tests which
 * require an external Internet connection.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestExternalHost.java,v 1.1.2.1 2001/08/13 16:02:57 rwaldhoff Exp $
 */
public class TestExternalHost extends TestCase {

    public TestExternalHost(String testName) {
        super(testName);
    }

    public static Test suite() {
        TestSuite suite = new TestSuite();
        suite.addTest(TestHttps.suite());
        suite.addTest(TestMethodsExternalHost.suite());
        return suite;
    }

    public static void main(String args[]) {
        String[] testCaseName = { TestExternalHost.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

}
