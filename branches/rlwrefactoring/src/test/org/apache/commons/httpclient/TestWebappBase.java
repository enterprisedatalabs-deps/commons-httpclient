/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestWebappBase.java,v 1.1.2.1 2001/08/17 01:42:03 rwaldhoff Exp $
 * $Revision: 1.1.2.1 $
 * $Date: 2001/08/17 01:42:03 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import junit.framework.*;
import org.apache.commons.httpclient.methods.*;

/**
 * This suite of tests depends upon the httpclienttest webapp,
 * which is available in the httpclient/src/test-webapp
 * directory in the CVS tree.
 * <p>
 * The webapp should be deployed in the context "httpclienttest"
 * on a servlet engine running on port 8080 on the localhost
 * (IP 127.0.0.1).
 * <p>
 * You can change the assumed port by setting the
 * "httpclient.test.localPort" property.
 * You can change the assumed host by setting the
 * "httpclient.test.localHost" property.
 * You can change the assumed context by setting the
 * "httpclient.test.webappContext" property.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestWebappBase.java,v 1.1.2.1 2001/08/17 01:42:03 rwaldhoff Exp $
 */
public abstract class TestWebappBase extends TestCase {

    public TestWebappBase(String testName) {
        super(testName);
    }

    // -------------------------------------------------------------- Constants

    protected static final String context = System.getProperty("httpclient.test.webappContext","httpclienttest");
    protected static final String host = System.getProperty("httpclient.test.localHost","127.0.0.1");
    protected static final int port;
    static {
        String portString = System.getProperty("httpclient.test.localPort","8080");
        int tempPort = 8080;
        try {
            tempPort = Integer.parseInt(portString);
        } catch(Exception e) {
            tempPort = 8080;
        }
        port = tempPort;
    }

}

