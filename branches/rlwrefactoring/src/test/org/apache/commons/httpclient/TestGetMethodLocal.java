/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestGetMethodLocal.java,v 1.1.2.1 2001/08/11 00:39:16 rwaldhoff Exp $
 * $Revision: 1.1.2.1 $
 * $Date: 2001/08/11 00:39:16 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import java.io.IOException;
import junit.framework.*;
import org.apache.commons.httpclient.methods.*;

/**
 * Simple tests of {@link GetMethod} hitting
 * a local webserver.
 * <p>
 * This test assumes a webserver is running on port 8080 on
 * the 127.0.0.1.
 * <p>
 * You can change the assumed port by setting the
 * "httpclient.test.localPort" property.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestGetMethodLocal.java,v 1.1.2.1 2001/08/11 00:39:16 rwaldhoff Exp $
 */
public class TestGetMethodLocal extends TestCase {


    // -------------------------------------------------------------- Constants


    private static final String host = "127.0.0.1";
    private static final int port;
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


    // ------------------------------------------------------------ Constructor


    public TestGetMethodLocal(String testName) {
        super(testName);
    }


    // ------------------------------------------------------- TestCase Methods


    public static Test suite() {
        return new TestSuite(TestGetMethodLocal.class);
    }


    // ----------------------------------------------------------- OPTIONS Test


    public void testGetSlashWithoutDisk() {
        HttpClient client = new HttpClient();
        client.startSession(host, port);

        GetMethod method = new GetMethod("/");
        method.setUseDisk(false);
        try {
            client.executeMethod(method);
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }

        try {
            String data = method.getDataAsString();
            assert("No data returned.",(data.length() > 0));
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }
        assertEquals(200,method.getStatusCode());
    }

    public void testGetSlashWithDisk() {
        HttpClient client = new HttpClient();
        client.startSession(host, port);

        GetMethod method = new GetMethod("/");
        method.setUseDisk(true);
        try {
            client.executeMethod(method);
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }

        try {
            String data = method.getDataAsString();
            assert("No data returned.",(data.length() > 0));
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }
        assertEquals(200,method.getStatusCode());
    }

    public void testRecycle() {
        HttpClient client = new HttpClient();
        client.startSession(host, port);

        GetMethod method = new GetMethod("/");
        method.setUseDisk(false);
        try {
            client.executeMethod(method);
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }

        try {
            String data = method.getDataAsString();
            assert("No data returned.",(data.length() > 0));
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }
        assertEquals(200,method.getStatusCode());

        method.recycle();
        method.setPath("/");

        try {
            client.executeMethod(method);
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }

        try {
            String data = method.getDataAsString();
            assert("No data returned.",(data.length() > 0));
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }
        assertEquals(200,method.getStatusCode());

    }

    public void test404() {
        HttpClient client = new HttpClient();
        client.startSession(host, port);

        GetMethod method = new GetMethod("/i/am/assuming/this/path/and/file/doesnt/exist/on/the/web/server.zyxxz");
        method.setUseDisk(false);
        try {
            client.executeMethod(method);
        } catch (Throwable t) {
            t.printStackTrace();
            fail("Unable to execute method : " + t.toString());
        }
        assertEquals(404,method.getStatusCode());

    }

}
