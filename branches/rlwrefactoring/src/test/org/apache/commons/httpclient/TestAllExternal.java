/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestAllExternal.java,v 1.4.2.1 2001/08/13 16:02:57 rwaldhoff Exp $
 * $Revision: 1.4.2.1 $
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
 * A suite composed of {@link TestExternalHost} and {@link TestNoHost}.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestAllExternal.java,v 1.4.2.1 2001/08/13 16:02:57 rwaldhoff Exp $
 */
public class TestAllExternal extends TestCase {

    public TestAllExternal(String testName) {
        super(testName);
    }

    public static Test suite() {
        TestSuite suite = new TestSuite();
        suite.addTest(TestNoHost.suite());
        suite.addTest(TestExternalHost.suite());
        return suite;
    }

    public static void main(String args[]) {
        String[] testCaseName = { TestAllExternal.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

}
