/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestNoHost.java,v 1.43 2004/10/07 16:14:15 olegk Exp $
 * $Revision: 1.43 $
 * $Date: 2004/10/07 16:14:15 $
 * ====================================================================
 *
 *  Copyright 1999-2004 The Apache Software Foundation
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 * ====================================================================
 *
 * This software consists of voluntary contributions made by many
 * individuals on behalf of the Apache Software Foundation.  For more
 * information on the Apache Software Foundation, please see
 * <http://www.apache.org/>.
 */

package org.apache.commons.httpclient;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

import org.apache.commons.httpclient.auth.TestBasicAuth;
import org.apache.commons.httpclient.auth.TestChallengeParser;
import org.apache.commons.httpclient.auth.TestChallengeProcessor;
import org.apache.commons.httpclient.cookie.TestCookieAll;
import org.apache.commons.httpclient.params.TestHttpParams;

/**
 * Tests that don't require any external host.
 * I.e., that run entirely within this JVM.
 *
 * (True unit tests, by some definitions.)
 *
 * @author Rodney Waldhoff
 * @author <a href="mailto:jsdever@apache.org">Jeff Dever</a>
 * @version $Revision: 1.43 $ $Date: 2004/10/07 16:14:15 $
 */
public class TestNoHost extends TestCase {

    public TestNoHost(String testName) {
        super(testName);
    }

    public static Test suite() {
        TestSuite suite = new TestSuite();
        // Fundamentals
        suite.addTest(TestHttpMethodFundamentals.suite());
        suite.addTest(TestHttpStatus.suite());
        suite.addTest(TestStatusLine.suite());
        suite.addTest(TestRequestLine.suite());
        suite.addTest(TestHeader.suite());
        suite.addTest(TestHeaderElement.suite());
        suite.addTest(TestResponseHeaders.suite());
        suite.addTest(TestRequestHeaders.suite());
        suite.addTest(TestStreams.suite());
        suite.addTest(TestParameterParser.suite());
        suite.addTest(TestNVP.suite());
        suite.addTest(TestMethodCharEncoding.suite());
        suite.addTest(TestHttpVersion.suite());
        suite.addTest(TestEffectiveHttpVersion.suite());
        suite.addTest(TestHttpParser.suite());
        suite.addTest(TestBadContentLength.suite());
        suite.addTest(TestEquals.suite());
        // Exceptions
        suite.addTest(TestExceptions.suite());        
        // HTTP state management
        suite.addTest(TestHttpState.suite());
        suite.addTest(TestCookieAll.suite());
        // Authentication 
        suite.addTest(TestChallengeParser.suite());
        suite.addTest(TestChallengeProcessor.suite());
        suite.addTest(TestAuthenticator.suite());
        suite.addTest(TestBasicAuth.suite());
        // Redirects
        suite.addTest(TestRedirects.suite());
        // Connection management
        suite.addTestSuite(TestIdleConnectionTimeout.class);
        suite.addTest(TestMethodAbort.suite());
        // Preferences
        suite.addTest(TestHttpParams.suite());
        suite.addTest(TestVirtualHost.suite());        
        // URIs
        suite.addTest(TestURI.suite());
        suite.addTest(TestURIUtil.suite());
        suite.addTest(TestURIUtil2.suite());
        // Method specific
        suite.addTest(TestPostMethod.suite());
        suite.addTest(TestPartsNoHost.suite());
        suite.addTest(TestMultipartPost.suite());
        return suite;
    }

    public static void main(String args[]) {
        String[] testCaseName = { TestNoHost.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

}
