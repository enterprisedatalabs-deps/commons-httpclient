/*
 * $Header: $
 * $Revision$
 * $Date$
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
 *
 */

package org.apache.commons.httpclient.cookie;

import junit.framework.Test;
import junit.framework.TestSuite;

import org.apache.commons.httpclient.Cookie;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.NameValuePair;

/**
 * Test cases for RFC2965 cookie spec
 *
 * @author jain.samit@gmail.com (Samit Jain)
 */
public class TestCookieRFC2965Spec extends TestCookieBase {


    // ------------------------------------------------------------ Constructor

    public TestCookieRFC2965Spec(String name) {
        super(name);
    }

    // ------------------------------------------------------- TestCase Methods

    public static Test suite() {
        return new TestSuite(TestCookieRFC2965Spec.class);
    }

    public void testParseAttributeInvalidParams() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        NameValuePair attribute = new NameValuePair("name", "value");
        try {
            cookiespec.parseAttribute(null, cookie);
            fail("IllegalArgumentException must have been thrown");
        } catch (IllegalArgumentException expected) {
        }
        try {
            cookiespec.parseAttribute(attribute, null);
            fail("IllegalArgumentException must have been thrown");
        } catch (IllegalArgumentException expected) {
        }
    }

    public void testParseAttributePath() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        try {
            cookiespec.parseAttribute(new NameValuePair("path", null), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        try {
            cookiespec.parseAttribute(new NameValuePair("path", "   "), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        cookiespec.parseAttribute(new NameValuePair("path", "/"), cookie);
        assertEquals(cookie.getPath(), "/");
        // this will be ignored since path is already specified for this cookie
        cookiespec.parseAttribute(new NameValuePair("path", null), cookie);

    }

    public void testParseAttributeDomain() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        try {
            cookiespec.parseAttribute(new NameValuePair("domain", null), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        try {
            cookiespec.parseAttribute(new NameValuePair("domain", "   "), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        cookiespec.parseAttribute(new NameValuePair("domain", ".domain.com"), cookie);
        assertEquals(cookie.getDomain(), ".domain.com");
        // this will be ignored since domain is already specified for this cookie
        cookiespec.parseAttribute(new NameValuePair("domain", null), cookie);

        // puts a dot in front of domain if missing
        cookie = new Cookie();
        cookiespec.parseAttribute(new NameValuePair("domain", "domain.com"), cookie);
        assertEquals(cookie.getDomain(), ".domain.com");
    }

    public void testParseAttributePort() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();

        Cookie cookie = new Cookie();
        cookie.setPorts(new int[] {80}); //default to request port
        cookiespec.parseAttribute(new NameValuePair("port", null), cookie);
        // null port defaults to request port
        assertTrue(equalArray(cookie.getPorts(), new int[] {80}));

        cookie = new Cookie();
        cookie.setPorts(new int[] {80}); //default to request port
        cookiespec.parseAttribute(new NameValuePair("port", "  "), cookie);
        // blank port defaults to request port
        assertTrue(equalArray(cookie.getPorts(), new int[] {80}));

        try {
            cookie = new Cookie();
            cookiespec.parseAttribute(new NameValuePair("port", "nonsense"), cookie);
            // anything else not an 'int' must fail
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }

        cookie = new Cookie();
        cookiespec.parseAttribute(new NameValuePair("port", "80,8080"), cookie);
        assertTrue(equalArray(cookie.getPorts(), new int[] {80,8080}));
        // this will be ignored since port already specified for this cookie
        cookiespec.parseAttribute(new NameValuePair("port", "nonsense"), cookie);
    }

    public void testParseAttributeVersion() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        try {
            cookiespec.parseAttribute(new NameValuePair("version", null), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }

        try {
            cookiespec.parseAttribute(new NameValuePair("version", "nonsense"), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        cookiespec.parseAttribute(new NameValuePair("version", "1"), cookie);
        assertEquals(cookie.getVersion(), 1);
    }

    public void testParseAttributeMaxage() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        try {
            cookiespec.parseAttribute(new NameValuePair("max-age", null), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }

        try {
            cookiespec.parseAttribute(new NameValuePair("max-age", "nonsense"), cookie);
            fail("MalformedCookieException must have been thrown");
        } catch (MalformedCookieException expected) {
        }
        cookiespec.parseAttribute(new NameValuePair("max-age", "3600"), cookie);
        assertNotNull(cookie.getExpiryDate());
    }

    public void testParseAttributeOthers() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie cookie = new Cookie();
        // test comment
        String comment = "test cookie";
        cookiespec.parseAttribute(new NameValuePair("comment", comment), cookie);
        assertEquals(cookie.getComment(), comment);
        // test comment URL
        String commentURL = "www.sourceforge.com/cookiedesc";
        cookiespec.parseAttribute(new NameValuePair("commenturl", commentURL), cookie);
        assertEquals(cookie.getCommentURL(), commentURL);
        // test secure
        cookiespec.parseAttribute(new NameValuePair("secure", null), cookie);
        assertTrue(cookie.getSecure());
        // test discard
        cookiespec.parseAttribute(new NameValuePair("discard", null), cookie);
        assertFalse(cookie.isPersistent());
    }

    /**
     * Test domain equals host
     */
    public void testParseValidateDomainEqualsHost() throws Exception {
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=www.b.com; version=1");
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie[] parsed = cookieParse(cookiespec, "www.b.com", 80, "/", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals("www.b.com", parsed[0].getDomain());

        // test backward compatibility with Set-Cookie header
        header = new Header("Set-Cookie",
            "cookie-name=cookie-value; domain=www.b.com; version=1");
        parsed = cookieParse(cookiespec, "www.b.com", 80, "/", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals("www.b.com", parsed[0].getDomain());
    }

    /**
     * Test Domain with no leading dot in domain name
     */
    public void testParseValidateDomainLeadingDot() throws Exception {
        // set-cookie2 header works without a leading dot
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=a.b.com; version=1");
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie[] parsed = cookieParse(cookiespec, "www.a.b.com", 80, "/", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals(".a.b.com", parsed[0].getDomain());

        // test backward compatibility; set-cookie header must fail
        // without a leading dot in domain name
        header = new Header("Set-Cookie",
             "cookie-name=cookie-value; domain=a.b.com; version=1");
        try {
            parsed = cookieParse(cookiespec, "www.a.b.com", 80, "/", false, header);
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }

    /**
     * Domain must have atleast least one embedded dot
     */
    public void testParseValidateDomainEmbeddedDot() throws Exception {
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=.com; version=1");

        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "b.com", 80, "/", false, header);
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }

        // test backward compatibility with Set-Cookie header
        header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=.com; version=1");
        try {
            Cookie[] parsed = cookieParse(cookiespec, "b.com", 80, "/", false, header);
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }

    /**
     * test .local domain
     */
    public void testParseValidateDomainLocal() throws Exception {
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=.local; version=1");
        CookieSpec cookiespec = new RFC2965Spec();
        Cookie[] parsed = cookieParse(cookiespec, "host", 80, "/", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals(".local", parsed[0].getDomain());
        //TODO: however simple host name like 'host' should not be accepted if domain name is not .local
    }

    /**
     * effective host name minus domain must not contain any dots.
     */
    public void testParseValidateDomainIllegal() throws Exception {
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=.c.com; version=1");
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "a.b.c.com", 80, "/", false, header);
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }

        // test backward compatibility with Set-Cookie header
        header = new Header("Set-Cookie",
            "cookie-name=cookie-value; domain=.c.com; version=1");
        try {
            Cookie[] parsed = cookieParse(cookiespec, "a.b.c.com", 80, "/", false, header);
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }

    /**
     * test version.
     */
    public void testParseValidateVersion() throws Exception {
        Header header = new Header("Set-Cookie2", "cookie-name=cookie-value");
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "c.a.com", 80, "/", false, header);
            // version attribute is REQUIRED
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }

        // test backward compatibility with Set-Cookie header
        header = new Header("Set-Cookie", "cookie-name=cookie-value");
        try {
            Cookie[] parsed = cookieParse(cookiespec, "c.a.com", 80, "/", false, header);
            // version attribute is REQUIRED
            fail("MalformedCookieException should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }

    /**
     * test path.
     */
    public void testParseValidatePath() throws Exception {
        Header header = new Header("Set-Cookie2",
            "cookie-name=cookie-value; domain=127.0.0.1; path=/path");
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("HttpException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
        Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/path/path1", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals("/path", parsed[0].getDomain());

        // test backward compatibility with Set-Cookie header
        header = new Header("Set-Cookie",
            "cookie-name=cookie-value; domain=127.0.0.1; path=/path");
        try {
            parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("HttpException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
        parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/path/path1", false, header);
        assertNotNull(parsed);
        assertEquals(1, parsed.length);
        assertEquals("/path", parsed[0].getDomain());
    }

    /**
     * Tests if cookie constructor rejects cookie name containing blanks.
     */
    public void testCookieNameWithBlanks() throws Exception {
        Header header = new Header("Set-Cookie2", "invalid name=");
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("MalformedCookieException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }

        // backward compatibility with set-cookie
        header = new Header("Set-Cookie", "invalid name=");
        try {
            Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("MalformedCookieException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }


    /**
     * Tests if cookie constructor rejects cookie name starting with $.
     */
    public void testCookieNameStartingWithDollarSign() throws Exception {
        Header header = new Header("Set-Cookie2", "$invalid_name=");
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("MalformedCookieException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }

        // backward compatibility with set-cookie
        header = new Header("Set-Cookie", "$invalid_name=");
        try {
            Cookie[] parsed = cookieParse(cookiespec, "127.0.0.1", 80, "/", false, header);
            fail("MalformedCookieException exception should have been thrown");
        } catch (MalformedCookieException e) {
            // expected
        }
    }

    //TODO: test for cookie matching
    //TODO: test for cookie formatting
    /**
     * Tests if cookie values with embedded comma are handled correctly.
     */
    public void testCookieWithComma() throws Exception {
        Header header = new Header("Set-Cookie", "a=b,c");

        CookieSpec cookiespec = new RFC2965Spec();
        Cookie[] cookies = cookiespec.parse("localhost", 80, "/", false, header);
        assertEquals("number of cookies", 2, cookies.length);
        assertEquals("a", cookies[0].getName());
        assertEquals("b", cookies[0].getValue());
        assertEquals("c", cookies[1].getName());
        assertEquals(null, cookies[1].getValue());
    }

    public void testFormatInvalidCookies() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        try {
            String s = cookiespec.formatCookie(null);
            fail("IllegalArgumentException nust have been thrown");
        } catch (IllegalArgumentException expected) {
        }
    }

    /**
     * Tests RFC 2965 compiant cookie formatting.
     */
    public void testRFC2965CookieFormatting() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Header header = new Header("Set-Cookie",
            "name=\"value\"; version=\"1\"; path=\"/\"; domain=\".mydomain.com\"");
        Cookie[] cookies  = cookiespec.parse("myhost.mydomain.com", 80, "/", false, header );
        cookiespec.validate("myhost.mydomain.com", 80, "/", false, cookies[0]);
        String s1 = cookiespec.formatCookie(cookies[0]);
        assertEquals(s1, "$Version=\"1\"; name=\"value\"; $Domain=\".mydomain.com\"; $Path=\"/\"");

        header = new Header( "Set-Cookie",
            "name=value; path=/; domain=.mydomain.com");
        cookies = cookiespec.parse("myhost.mydomain.com", 80, "/", false, header );
        cookiespec.validate("myhost.mydomain.com", 80, "/", false, cookies[0]);
        String s2 = cookiespec.formatCookie(cookies[0]);
        assertEquals(s2, "$Version=0; name=value; $Domain=.mydomain.com; $Path=/");
    }

    public void testRFC2965CookiesFormatting() throws Exception {
        CookieSpec cookiespec = new RFC2965Spec();
        Header header = new Header("Set-Cookie",
            "name1=value1; path=/; domain=.mydomain.com, " +
            "name2=\"value2\"; version=\"1\"; path=\"/\"; domain=\".mydomain.com\"");
        Cookie[] cookies = cookieParse(cookiespec, "myhost.mydomain.com", 80, "/", false, header);
        assertNotNull(cookies);
        assertEquals(2, cookies.length);
        String s1 = cookiespec.formatCookies(cookies);
        assertEquals(s1,
            "$Version=0; name1=value1; $Domain=.mydomain.com; $Path=/; " +
            "name2=value2; $Domain=.mydomain.com; $Path=/");

        header = new Header("Set-Cookie",
            "name1=value1; version=1; path=/; domain=.mydomain.com, " +
            "name2=\"value2\"; version=\"1\"; path=\"/\"; domain=\".mydomain.com\"");
        cookies = cookieParse(cookiespec, "myhost.mydomain.com", 80, "/", false, header);
        assertNotNull(cookies);
        assertEquals(2, cookies.length);
        String s2 = cookiespec.formatCookies(cookies);
        assertEquals(s2,
            "$Version=\"1\"; name1=\"value1\"; $Domain=\".mydomain.com\"; $Path=\"/\"; " +
            "name2=\"value2\"; $Domain=\".mydomain.com\"; $Path=\"/\"");
    }

    /**
     * Tests if null cookie values are handled correctly.
     */
    public void testNullCookieValueFormatting() {
        Cookie cookie = new Cookie(".whatever.com", "name", null, "/", null, false);
        cookie.setDomainAttributeSpecified(true);
        cookie.setPathAttributeSpecified(true);

        CookieSpec cookiespec = new RFC2965Spec();
        String s = cookiespec.formatCookie(cookie);
        assertEquals("$Version=0; name=; $Domain=.whatever.com; $Path=/", s);

        cookie.setVersion(1);
        s = cookiespec.formatCookie(cookie);
        assertEquals("$Version=\"1\"; name=\"\"; $Domain=\".whatever.com\"; $Path=\"/\"", s);
    }

    public void testCookieNullDomainNullPathFormatting() {
        Cookie cookie = new Cookie(null, "name", null, "/", null, false);
        cookie.setDomainAttributeSpecified(true);
        cookie.setPathAttributeSpecified(true);

        CookieSpec cookiespec = new RFC2965Spec();
        String s = cookiespec.formatCookie(cookie);
        assertEquals("$Version=0; name=; $Path=/", s);

        cookie.setDomainAttributeSpecified(false);
        cookie.setPathAttributeSpecified(false);
        s = cookiespec.formatCookie(cookie);
        assertEquals("$Version=0; name=", s);
    }

    private boolean equalArray(int[] a1, int[] a2) {
        if (a1 == null && a2 == null)
            return true;
        if (a1 == null || a2 == null)
            return false;
        if (a1.length != a2.length)
            return false;
        for (int i = 0; i < a1.length; i++) {
            if (a1[i] != a2[i])
                return false;
        }
        return true;
    }

}

