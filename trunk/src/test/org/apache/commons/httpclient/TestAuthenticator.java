/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/Attic/TestAuthenticator.java,v 1.3 2001/08/08 16:51:05 rwaldhoff Exp $
 * $Revision: 1.3 $
 * $Date: 2001/08/08 16:51:05 $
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
 * @version $Id: TestAuthenticator.java,v 1.3 2001/08/08 16:51:05 rwaldhoff Exp $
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

    // ----------------------------------------------------------- Test Methods

    public void testBasicAuthenticationWithNoCreds() {
        State state = new State();
        state.setAuthenticateToken("Basic realm=\"realm1\"");
        try {
            Authenticator.challengeResponse(state);
            fail("Should have thrown HttpException");
        } catch(HttpException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithNoRealm() {
        State state = new State();
        state.setAuthenticateToken("Basic");
        try {
            Authenticator.challengeResponse(state);
            fail("Should have thrown HttpException");
        } catch(HttpException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithNoChallenge() throws Exception {
        State state = new State();
        assert(null == Authenticator.challengeResponse(state));
    }

    public void testBasicAuthenticationWithNullState() throws Exception {
        try {
            Authenticator.challengeResponse(null);
            fail("Should have thrown NullPointerException");
        } catch(NullPointerException e) {
            // expected
        }
    }

    public void testBasicAuthenticationWithDefaultCreds() throws Exception {
        State state = new State();
        state.setAuthenticateToken("Basic realm=\"realm1\"");
        state.setDefaultCredentials(new Credentials("username","password"));
        String response = Authenticator.challengeResponse(state);
        String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
        assertEquals(expected,response);
    }

    public void testBasicAuthentication() throws Exception {
        State state = new State();
        state.setAuthenticateToken("Basic realm=\"realm1\"");
        state.setCredentials("realm1",new Credentials("username","password"));
        String response = Authenticator.challengeResponse(state);
        String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
        assertEquals(expected,response);
    }

    public void testBasicAuthenticationWithMutlipleRealms() throws Exception {
        State state = new State();
        state.setCredentials("realm1",new Credentials("username","password"));
        state.setCredentials("realm2",new Credentials("uname2","password2"));
        {
            state.setAuthenticateToken("Basic realm=\"realm1\"");
            String response = Authenticator.challengeResponse(state);
            String expected = "Basic " + new String(Base64.encode("username:password".getBytes()));
            assertEquals(expected,response);
        }
        {
            state.setAuthenticateToken("Basic realm=\"realm2\"");
            String response = Authenticator.challengeResponse(state);
            String expected = "Basic " + new String(Base64.encode("uname2:password2".getBytes()));
            assertEquals(expected,response);
        }
    }

}
