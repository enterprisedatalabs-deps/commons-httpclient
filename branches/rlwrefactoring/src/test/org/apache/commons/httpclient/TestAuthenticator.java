/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/Attic/TestAuthenticator.java,v 1.4.2.1 2001/08/27 15:33:00 rwaldhoff Exp $
 * $Revision: 1.4.2.1 $
 * $Date: 2001/08/27 15:33:00 $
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
 * Unit tests for {@link Authenticator}.
 *
 * @author Rodney Waldhoff
 * @version $Id: TestAuthenticator.java,v 1.4.2.1 2001/08/27 15:33:00 rwaldhoff Exp $
 */
public class TestAuthenticator extends TestCase {

    // ------------------------------------------------------------ Constructor
    public TestAuthenticator(String testName) {
        super(testName);
    }

    // ------------------------------------------------------------------- Main
    public static void main(String args[]) {
        String[] testCaseName = { TestAuthenticator.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

    // ------------------------------------------------------- TestCase Methods

    public static Test suite() {
        return new TestSuite(TestAuthenticator.class);
    }

    // ------------------------------------------------------------ Inner Class

    // HttpMethodBase.responseHeaders is private,
    // so this extension adds a mechanism for setting
    // a response header
    private class SimpleHttpMethod extends HttpMethodBase {
        Header _header = null;
        public SimpleHttpMethod(Header header) {
            _header = header;
        }
        public String getName() { return "simple"; }

        public Header getResponseHeader(String name) {
            try {
                if(name.equalsIgnoreCase(_header.getName())) {
                    return _header;
                } else {
                    return super.getResponseHeader(name);
                }
            } catch(NullPointerException e) {
                return super.getResponseHeader(name);
            }
        }
    }

    // ----------------------------------------------------------- Test Methods

    public void testBasicAuthenticationWithNoCreds() {
        HttpState state = new HttpStateImpl();
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm1\""));
        try {
            Authenticator.authenticate(method,state);
            fail("Should have thrown HttpException");
        } catch(HttpException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithNoRealm() {
        HttpState state = new HttpStateImpl();
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic"));
        try {
            Authenticator.authenticate(method,state);
            fail("Should have thrown HttpException");
        } catch(HttpException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithNoRealm2() {
        HttpState state = new HttpStateImpl();
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic "));
        try {
            Authenticator.authenticate(method,state);
            fail("Should have thrown HttpException");
        } catch(HttpException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithNoChallenge() throws Exception {
        HttpState state = new HttpStateImpl();
        HttpMethod method = new SimpleHttpMethod(null);
        assert(false == Authenticator.authenticate(method,state));
    }

    public void testBasicAuthenticationWithNullHttpState() throws Exception {
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm1\""));
        try {
            Authenticator.authenticate(method,(HttpState)null);
            fail("Should have thrown NullPointerException");
        } catch(NullPointerException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithDefaultCreds() throws Exception {
        HttpState state = new HttpStateImpl();
        state.setCredentials(null,new UsernamePasswordCredentials("username","password"));
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm1\""));
        assert(Authenticator.authenticate(method,state));
        assert(null != method.getRequestHeader("Authorization"));
        String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
        assertEquals(expected,method.getRequestHeader("Authorization").getValue());
    }

    public void testBasicAuthentication() throws Exception {
        HttpState state = new HttpStateImpl();
        state.setCredentials("realm1",new UsernamePasswordCredentials("username","password"));
        HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm1\""));
        assert(Authenticator.authenticate(method,state));
        assert(null != method.getRequestHeader("Authorization"));
        String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
        assertEquals(expected,method.getRequestHeader("Authorization").getValue());
    }

    public void testBasicAuthenticationWithMutlipleRealms() throws Exception {
        HttpState state = new HttpStateImpl();
        state.setCredentials("realm1",new UsernamePasswordCredentials("username","password"));
        state.setCredentials("realm2",new UsernamePasswordCredentials("uname2","password2"));
        {
            HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm1\""));
            assert(Authenticator.authenticate(method,state));
            assert(null != method.getRequestHeader("Authorization"));
            String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
            assertEquals(expected,method.getRequestHeader("Authorization").getValue());
        }
        {
            HttpMethod method = new SimpleHttpMethod(new Header("WWW-Authenticate","Basic realm=\"realm2\""));
            assert(Authenticator.authenticate(method,state));
            assert(null != method.getRequestHeader("Authorization"));
            String expected = "Basic " + new String(Base64.encode("uname2:password2".getBytes()));
            assertEquals(expected,method.getRequestHeader("Authorization").getValue());
        }
    }
}
