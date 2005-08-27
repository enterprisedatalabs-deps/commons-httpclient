/*
 * $HeadURL$
 * $Revision$
 * $Date$
 * 
 * ====================================================================
 *
 *  Copyright 2002-2004 The Apache Software Foundation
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

import org.apache.commons.httpclient.NameValuePair;
import org.apache.commons.httpclient.Cookie;
import org.apache.commons.httpclient.HeaderElement;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.util.ParameterFormatter;

import java.util.*;

//TODO: make sure that the syntaz confirms to java 1.2/1.3 spec and does not include 1.4/1.4 features.
//TODO: refacortinf and naming for easy readabale code
//TODO: exception handling control flow problem in many parts of code. At many places we dont want to stop processing
// when an exception occirs. we want to catch the exception and continie processing
/**
 * <p>RFC 2965 specific cookie management functions
 *
 * @author <a href="mailto:jain.samit@gmail.com">Samit Jain</a>
 *
 * @since 3.0
 */

// TODO: revise all comments and documentation

// TODO: refactoring

public class RFC2965Spec extends CookieSpecBase {

    private final ParameterFormatter formatter;

    /** Default constructor */
    public RFC2965Spec() {
        super();
        this.formatter = new ParameterFormatter();
        this.formatter.setAlwaysUseQuotes(true);
    }

    /**
     * Parses the Set-Cookie2 value into an array of <tt>Cookie</tt>s.
     *
     * <P>The syntax for the Set-Cookie2 response header is:
     *
     * <PRE>
     * set-cookie      =    "Set-Cookie:" cookies
     * cookies         =    1#cookie
     * cookie          =    NAME "=" VALUE * (";" cookie-av)
     * NAME            =    attr
     * VALUE           =    value
     * cookie-av       =    "Comment" "=" value
     *                 |    "CommentURL" "=" <"> http_URL <">
     *                 |    "Discard"
     *                 |    "Domain" "=" value
     *                 |    "Max-Age" "=" value
     *                 |    "Path" "=" value
     *                 |    "Port" [ "=" <"> portlist <"> ]
     *                 |    "Secure"
     *                 |    "Version" "=" 1*DIGIT
     * portlist        =       1#portnum
     * portnum         =       1*DIGIT
     * </PRE>
     *
     * @param host the host from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param port the port from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param path the path from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param secure <tt>true</tt> when the <tt>Set-Cookie2</tt> value was
     * received over secure conection
     * @param header the <tt>Set-Cookie2</tt> <tt>Header</tt> received from the server
     * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie2 value
     * @throws MalformedCookieException if an exception occurs during parsing
     */
    public Cookie[] parse(
            String host, int port, String path, boolean secure, final Header header)
            throws MalformedCookieException {
            //TODO (jain): should not throw MalformedCookieException since that is for a cookie
            // should throw a more general exception -- like MalformedHeaderException or something ...
        LOG.trace("enter RFC2965.parse("
                  + "String, port, path, boolean, String)");

        if (header == null) {
            throw new IllegalArgumentException("Header may not be null.");
        }
        Cookie[] cookies = null;
        String headerName;

        if (header.getName().equalsIgnoreCase(Header.SET_COOKIE2_KEY)) {
            cookies = parse(host, port, path, secure, header.getValue());
            headerName = Header.SET_COOKIE2_KEY;
        }
        else if (header.getName().equalsIgnoreCase(Header.SET_COOKIE_KEY)) {
            CookieSpec rfc2109Spec = CookiePolicy.getCookieSpec(CookiePolicy.RFC_2109);
            cookies = rfc2109Spec.parse(host, port, path, secure, header.getValue());
            headerName = Header.SET_COOKIE_KEY;
        }
        else {
            throw new MalformedCookieException("Header name is not valid. " +
                                               "RFC 2965 supports \"set-cookie\" " +
                                               "and \"set-cookie2\" headers.");
        }

        // set header name of cookies so we can identify later whether cookie
        // came from set-cookie header or set-cookie2 header or ...
        for (int i = 0; i < cookies.length; i++) {
            cookies[i].setHeaderName(headerName);
        }
        return cookies;
    }

    /**
     * Parses the Set-Cookie2 value into an array of <tt>Cookie</tt>s.
     *
     * <P>The syntax for the Set-Cookie2 response header is:
     *
     * <PRE>
     * set-cookie      =    "Set-Cookie:" cookies
     * cookies         =    1#cookie
     * cookie          =    NAME "=" VALUE * (";" cookie-av)
     * NAME            =    attr
     * VALUE           =    value
     * cookie-av       =    "Comment" "=" value
     *                 |    "CommentURL" "=" <"> http_URL <">
     *                 |    "Discard"
     *                 |    "Domain" "=" value
     *                 |    "Max-Age" "=" value
     *                 |    "Path" "=" value
     *                 |    "Port" [ "=" <"> portlist <"> ]
     *                 |    "Secure"
     *                 |    "Version" "=" 1*DIGIT
     * portlist        =       1#portnum
     * portnum         =       1*DIGIT
     * </PRE>
     *
     * @param host the host from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param port the port from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param path the path from which the <tt>Set-Cookie2</tt> value was
     * received
     * @param secure <tt>true</tt> when the <tt>Set-Cookie2</tt> value was
     * received over secure conection
     * @param header the <tt>Set-Cookie2</tt> header string received from the server
     * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie2 value
     * @throws MalformedCookieException if an exception occurs during parsing
     */
    public Cookie[] parse(String host, int port, String path,
                          boolean secure, final String header)
            throws MalformedCookieException {

        LOG.trace("enter RFC2965Spec.parse("
                  + "String, port, path, boolean, Header)");

        checkCommonArguments(host, port, path);

        if (header == null) {
            throw new IllegalArgumentException("Header may not be null.");
        }

        if (path.trim().equals("")) {
            path = PATH_DELIM;
        }
        host = host.toLowerCase();

        HeaderElement[] headerElements =
                HeaderElement.parseElements(header.toCharArray());

        List cookies = new ArrayList();

        for (int i = 0; i < headerElements.length; i++) {
            HeaderElement headerelement = headerElements[i];
            Cookie cookie = null;
            try {
                cookie = new Cookie(host,
                                    headerelement.getName(),
                                    headerelement.getValue(),
                                    path,
                                    null,
                                    false,
                                    new int[] {port});

                // cycle through the parameters
                NameValuePair[] parameters = headerelement.getParameters();
                // could be null. In case only a header element and no parameters.
                if (parameters != null) {
                    for (int j = 0; j < parameters.length; j++) {
                        parseAttribute(parameters[j], cookie);
                    }
                }
                cookies.add(cookie);
            }
            catch (Exception e) {
                // TODO (jain): Not sure what to do here? Oleg suggested stop processing
                // when a cookie is malformed. However continue processing when cookie is well formed but there
                // was a problem in parsing an attribute. How to implement this?

                // log the error and continue processing other cookies in header
                if (LOG.isDebugEnabled())
                    LOG.debug("Error occured while parsing cookie: \"" +
                              headerelement + "\". " + e);
            }
        }
        return (Cookie[]) cookies.toArray(new Cookie[0]);
    }

    private void checkCommonArguments(String host, int port, String path) {
        if (host == null) {
            throw new IllegalArgumentException(
                    "Host of origin may not be null");
        }
        if (host.trim().equals("")) {
            throw new IllegalArgumentException(
                    "Host of origin may not be blank");
        }
        if (port < 0) {
            throw new IllegalArgumentException("Invalid port: " + port);
        }
        if (path == null) {
            throw new IllegalArgumentException(
                    "Path of origin may not be null.");
        }
    }

    /**
     * Parse RFC 2965 specific cookie attribute and update the corresponsing
     * {@link org.apache.commons.httpclient.Cookie} properties.
     *
     * @param attribute {@link org.apache.commons.httpclient.NameValuePair} cookie attribute from the
     * <tt>Set-Cookie2</tt> header or <tt>Set-Cookie</tt> header (in case no Set-Cookie2 header was
     * received).
     * @param cookie {@link org.apache.commons.httpclient.Cookie} to be updated
     * @throws MalformedCookieException if an exception occurs during parsing
     */
    public void parseAttribute(
            final NameValuePair attribute, final Cookie cookie)
            throws MalformedCookieException {

        if (attribute == null) {
            throw new IllegalArgumentException("Attribute may not be null.");
        }
        if (cookie == null) {
            throw new IllegalArgumentException("Cookie may not be null.");
        }
        final String paramName = attribute.getName().toLowerCase();
        final String paramValue = attribute.getValue();

        if (paramName.equals("path")) {
            //TODO: if Path attribute is specified in header without any value, what to do?
            if (!cookie.isPathAttributeSpecified()) {
                if (paramValue == null) {
                    throw new MalformedCookieException(
                            "Missing value for path attribute");
                }
                if (paramValue.trim().equals("")) {
                    throw new MalformedCookieException(
                            "Blank value for path attribute");
                }
                cookie.setPath(paramValue);
                cookie.setPathAttributeSpecified(true);
            }
        }
        else if (paramName.equals("domain")) {
            //TODO: if Domain attribute is specified in header without any value, what to do?
            if (!cookie.isDomainAttributeSpecified()) {
                if (paramValue == null) {
                    throw new MalformedCookieException(
                            "Missing value for domain attribute");
                }
                if (paramValue.trim().equals("")) {
                    throw new MalformedCookieException(
                            "Blank value for domain attribute");
                }
                // domain is lowercased before storing in cookie since
                // domain matching is case-insensitive
                String domain = paramValue.toLowerCase();
                if (!domain.startsWith("."))
                    domain = "." + domain;
                cookie.setDomain(domain);
                cookie.setDomainAttributeSpecified(true);
            }

        }
        else if (paramName.equals("max-age")) {

            if (cookie.getExpiryDate() == null) {
                if (paramValue == null) {
                    throw new MalformedCookieException(
                            "Missing value for max-age attribute");
                }
                int age;
                try {
                    age = Integer.parseInt(paramValue);
                } catch (NumberFormatException e) {
                    throw new MalformedCookieException ("Invalid max-age "
                                                        + "attribute: " + e.getMessage());
                }
                cookie.setExpiryDate(
                        new Date(System.currentTimeMillis() + age * 1000L));
            }
        }
        else if (paramName.equals("comment")) {

            if (cookie.getComment() == null)
                cookie.setComment(paramValue);

        }
        else if (paramName.equals("secure")) {

            cookie.setSecure(true);

        }
        else if (paramName.equals("version")) {
            if (cookie.getVersion() == -1) {
                if (paramValue == null) {
                    throw new MalformedCookieException(
                            "Missing value for version attribute");
                }
                try {
                    cookie.setVersion(Integer.parseInt(paramValue));
                } catch (NumberFormatException e) {
                    throw new MalformedCookieException("Invalid version: "
                                                       + e.getMessage());
                }
            }
        }
        else if (paramName.equals("port")) {

            if (!cookie.isPortAttributeSpecified()) {
                if ((paramValue == null) || (paramValue.trim().equals(""))) {
                    // If the Port attribute is present but has no value, the
                    // cookie MUST only be sent to the request-port it was received from.
                    // Since the default port list only contains request-port, we don't
                    // need to do anything here.
                    cookie.setPortAttributeBlank(true);
                }
                else {
                    int[] ports = parsePortAttribute(paramValue);
                    cookie.setPorts(ports);
                }
                cookie.setPortAttributeSpecified(true);
            }
        }
        else if (paramName.equals("commenturl")) {

            if (cookie.getCommentURL() == null)
                cookie.setCommentURL(paramValue);

        }
        else if (paramName.equals("Discard")) {
            cookie.setDiscard(true);

        }
        else {
            //TODO: should we throw an exception here?
            //should the header be considered malformed
            if (LOG.isDebugEnabled())
                LOG.debug("Unrecognized cookie attribute: " +
                          attribute.toString());
        }
    }

    private int[] parsePortAttribute(final String paramValue)
            throws MalformedCookieException {
        StringTokenizer st = new StringTokenizer(paramValue, ",");
        int[] ports = new int[st.countTokens()];

        try {
            int i = 0;
            while(st.hasMoreTokens()) {
                ports[i] = Integer.parseInt(st.nextToken().trim());
                ++i;
            }
        } catch (NumberFormatException e) {
            throw new MalformedCookieException ("Invalid Port "
                                                + "attribute: " + e.getMessage());
        }
        return ports;
    }

    /**
     * Performs RFC 2965 compliant {@link org.apache.commons.httpclient.Cookie} validation
     *
     * @param host the host from which the {@link org.apache.commons.httpclient.Cookie} was received
     * @param port the port from which the {@link org.apache.commons.httpclient.Cookie} was received
     * @param path the path from which the {@link org.apache.commons.httpclient.Cookie} was received
     * @param secure <tt>true</tt> when the {@link org.apache.commons.httpclient.Cookie} was received using a
     * secure connection
     * @param cookie The cookie to validate
     * @throws MalformedCookieException if an exception occurs during
     * validation
     */
    public void validate(String host, int port, String path,
                         boolean secure, final Cookie cookie) throws MalformedCookieException {

        LOG.trace("enter RFC2965Spec.validate(String, int, String, "
                  + "boolean, Cookie)");

        if (cookie.getHeaderName().equalsIgnoreCase(Header.SET_COOKIE_KEY)) {
            // old-style cookies are validated according to the old rules
            CookieSpec rfc2109Spec = CookiePolicy.getCookieSpec(CookiePolicy.RFC_2109);
            rfc2109Spec.validate(host, port, path, secure, cookie);
        }
        else if (cookie.getHeaderName().equalsIgnoreCase(Header.SET_COOKIE2_KEY)) {
            // check validity of arguments
            checkCommonArguments(host, port, path);

            if (path.trim().equals("")) {
                path = PATH_DELIM;
            }
            host = host.toLowerCase();

            // validate cookie name
            if (cookie.getName().indexOf(' ') != -1) {
                throw new MalformedCookieException("Cookie name may not contain blanks");
            }
            if (cookie.getName().startsWith("$")) {
                throw new MalformedCookieException("Cookie name may not start with $");
            }

            // validate cookie Version attribute. A user agent rejects
            // cookie if the Version attribute is missing.
            if (cookie.getVersion() == -1) {
                throw new MalformedCookieException(
                        "Missing value for Version attribute. Violates RFC 2965.");
            }

            // validate cookie Path attribute. The value for the Path
            // attribute must be a prefix of the request-URI (case-sensitive).
            // TODO (jain): refactor into pathMatch method for clarity
            if (!pathMatch(path, cookie.getPath())) {
                throw new MalformedCookieException(
                        "Illegal path attribute \"" + cookie.getPath()
                        + "\". Path of origin: \"" + path + "\"");
            }

            // validate cookie Domain attribute.
            final String cookieDomain = cookie.getDomain().toLowerCase();

            if (cookie.isDomainAttributeSpecified()) {
                // Domain attribute must start with a dot
                if (!cookieDomain.startsWith(".")) {
                    throw new MalformedCookieException("Domain attribute \""
                                                       + cookie.getDomain()
                                                       + "\" violates RFC 2109: domain must start with a dot");
                }

                // Domain attribute must contain atleast one embedded dot,
                // or the value must be equal to .local.
                int dotIndex = cookieDomain.indexOf('.', 1);
                if ((dotIndex < 0 || dotIndex == cookieDomain.length() - 1)
                    && (!cookieDomain.equals(".local"))) {

                    throw new MalformedCookieException(
                            "Domain attribute \"" + cookie.getDomain()
                            + "\" violates RFC 2965: the value contains no embedded dots "
                            + "and the value is not .local");
                }

                // The effective host name must domain-match domain attribute.
                String effectiveHost = getEffectiveHost(host, cookieDomain);
                if (!domainMatch(effectiveHost, cookieDomain)) {
                    throw new MalformedCookieException(
                            "Domain attribute \"" + cookie.getDomain()
                            + "\" violates RFC 2965: effective host name does not "
                            + "domain-match domain attribute.");
                }

                // effective host name minus domain must not contain any dots
                String effectiveHostWithoutDomain =
                        effectiveHost.substring(0, effectiveHost.length()
                                                   - cookieDomain.length());
                if (effectiveHostWithoutDomain.indexOf('.') != -1) {
                    throw new MalformedCookieException("Domain attribute \""
                                                       + cookie.getDomain() + "\" violates RFC 2965: "
                                                       + "effective host minus domain may not contain any dots");
                }
            }
            else {
                // Domain was not specified in header. In this case, domain must
                // string match request host (case-insensitive).
                if (!cookie.getDomain().equals(host)) {
                    throw new MalformedCookieException("Illegal domain attribute: \""
                                                       + cookie.getDomain() + "\"."
                                                       + "Domain of origin: \""
                                                       + host + "\"");
                }
            }

            // validate cookie Port attribute.
            // If the Port attribute is not specified in header, the
            // cookie can be sent to any port. Otherwise, the request port
            // must be in the cookie's port list.
            if (cookie.isPortAttributeSpecified()) {
                if (!portMatch(port, cookie.getPorts())) {
                    throw new MalformedCookieException(
                            "Port attribute violates RFC 2965: "
                            + "Request port not found in cookie's port list.");
                }
            }
        }
        else {
            throw new MalformedCookieException("RFC 2956 violation. Header name of cookie must be either " +
                                               "\"set-cookie\" or \"set-cookie2\".");
        }
    }

    private String getEffectiveHost(String host, final String cookieDomain) {
        String effectiveHost = host;
        if (cookieDomain.equals(".local") && (host.indexOf('.') < 0)) {
            effectiveHost += cookieDomain;
        }
        return effectiveHost;
    }

    /**
     * Returns <tt>true</tt> if the given port exists in the given
     * ports list. Used to validate cookie.
     *
     * @param port
     * @param ports
     * @return true returns <tt>true</tt> if the given port exists in
     *         the given ports list; <tt>false</tt> otherwise.
     */
    private boolean portMatch(int port, int[] ports) {
        boolean portInList = false;
        for (int i = 0, len = ports.length; i < len; i++) {
            if (port == ports[i]) {
                portInList = true;
                break;
            }
        }
        return portInList;
    }

    /**
     * Return <tt>true</tt> if the cookie should be submitted with a request
     * with given attributes, <tt>false</tt> otherwise.
     * @param host the host to which the request is being submitted
     * @param port the port to which the request is being submitted (ignored)
     * @param path the path to which the request is being submitted
     * @param secure <tt>true</tt> if the request is using a secure connection
     * @param cookie {@link Cookie} to be matched
     * @return true if the cookie matches the criterium
     */
    public boolean match(String host, int port, String path,
                         boolean secure, final Cookie cookie) {

        LOG.trace("enter RFC2965.match("
                  + "String, int, String, boolean, Cookie");

        if (cookie.getHeaderName().equalsIgnoreCase(Header.SET_COOKIE_KEY)) {

            // old-style cookies are matched according to the old rules
            CookieSpec rfc2109Spec = CookiePolicy.getCookieSpec(CookiePolicy.RFC_2109);
            return rfc2109Spec.match(host, port, path, secure, cookie);
        }
        else if (cookie.getHeaderName().equalsIgnoreCase(Header.SET_COOKIE2_KEY)) {
            checkCommonArguments(host, port, path);

            if (cookie == null) {
                throw new IllegalArgumentException("Cookie may not be null");
            }
            if (path.trim().equals("")) {
                path = PATH_DELIM;
            }
            if (cookie.getDomain() == null) {
                LOG.warn("Invalid cookie state: domain not specified");
                return false;
            }
            if (cookie.getPath() == null) {
                LOG.warn("Invalid cookie state: path not specified");
                return false;
            }
            host = host.toLowerCase();

            // match cookie Domain attribute.
            String cookieDomain = cookie.getDomain();
            String effectiveHost = getEffectiveHost(host, cookieDomain);

            // The effective host name MUST domain-match the Domain
            // attribute of the cookie.
            if (!domainMatch(effectiveHost, cookieDomain)) {
                return false;
            }

            // match cookie Port attribute.
            if (cookie.isPortAttributeSpecified()) {
                // If Port attribute is specified, the port must be in
                // the cookie port list.
                if (!portMatch(port, cookie.getPorts())) {
                    return false;
                }
            }

            // match cookie Path attribute. The request-URI MUST path-match
            // the Path attribute of the cookie.
            if (!pathMatch(path, cookie.getPath())) {
                return false;
            }

            // validate cookie's age
            if (cookie.getExpiryDate() != null
                && !cookie.getExpiryDate().after(new Date())) {
                return false;
            }

            // finally make sure that if cookie Secure attribute is set, then this
            // request is using a secure connection
            if (cookie.getSecure()) {
                return secure;
            }

            return true;
        }
        else {
            return false;
        }
    }

    /**
     * Compares the given cookies and returns <tt>true</tt> if they match
     * according to the rules specified in RFC 2965 (section 3.3.3); otherwise
     * returns false.
     *
     * @param cookie1
     * @param cookie2
     * @return <tt>true</tt> if cookies match; otherwise false.
     */
    public boolean cookieMatch(Cookie cookie1, Cookie cookie2) {
        //TODO (jain): how is the cookie name compared
        return cookie1.getName().equals(cookie2.getName()) &&
               cookie1.getDomain().equalsIgnoreCase(cookie2.getDomain()) &&
               cookie1.getPath().equals(cookie2.getPath());
    }

    /**
     * Return a string suitable for sending in a <tt>"Cookie"</tt> header 
     * as defined in RFC 2965.
     * @param buffer The string buffer to use for output
     * @param cookie The {@link org.apache.commons.httpclient.Cookie} to be formatted as string
     */
    private void formatCookieAttributes(final StringBuffer buffer, final Cookie cookie) {
        String value = cookie.getValue();
        if (value == null) {
            value = "";
        }
        this.formatter.format(buffer, new NameValuePair(cookie.getName(), value));

        if (cookie.getDomain() != null
            && cookie.isDomainAttributeSpecified()) {
            buffer.append("; ");
            this.formatter.format(buffer, new NameValuePair("$Domain", cookie.getDomain()));
        }
        if (cookie.getPath() != null && cookie.isPathAttributeSpecified()) {
            buffer.append("; ");
            this.formatter.format(buffer, new NameValuePair("$Path", cookie.getPath()));
        }

        if (cookie.isPortAttributeSpecified()) {
            buffer.append("; ");
            String portValue = "";
            if (!cookie.isPortAttributeBlank()) {
                portValue = createPortAttributeValue(cookie.getPorts());
            }
            this.formatter.format(buffer, new NameValuePair("$Port", portValue));
        }
    }

    private String createPortAttributeValue(int[] ports) {
        StringBuffer portValue = new StringBuffer();
        for (int i = 0, len = ports.length; i < len; i++) {
            if (i > 0) {
                portValue.append(",");
            }
            portValue.append(ports[i]);
        }
        return portValue.toString();
    }

    /**
     * Return a string suitable for sending in a <tt>"Cookie"</tt> header as
     * defined in RFC 2965
     * @param cookie a {@link org.apache.commons.httpclient.Cookie} to be formatted as string
     * @return a string suitable for sending in a <tt>"Cookie"</tt> header.
     */
    public String formatCookie(Cookie cookie) {
        LOG.trace("enter RFC2965Spec.formatCookie(Cookie)");

        if (cookie == null) {
            throw new IllegalArgumentException("Cookie may not be null");
        }
        int version = cookie.getVersion();
        if (version < 1 ||
            cookie.getHeaderName().equalsIgnoreCase(Header.SET_COOKIE_KEY)) {
            // delegate cookie formatting to rfc2109Spec
            CookieSpec rfc2109Spec = CookiePolicy.getCookieSpec(CookiePolicy.RFC_2109);
            return rfc2109Spec.formatCookie(cookie);
        }

        StringBuffer buffer = new StringBuffer();
        this.formatter.format(buffer,
                              new NameValuePair("$Version", Integer.toString(version)));
        buffer.append("; ");
        formatCookieAttributes(buffer, cookie);

        return buffer.toString();
    }

    /**
     * Create a RFC 2965 compliant <tt>"Cookie"</tt> header value containing all
     * {@link org.apache.commons.httpclient.Cookie}s in <i>cookies</i> suitable for sending in a <tt>"Cookie"
     * </tt> header
     * @param cookies an array of {@link org.apache.commons.httpclient.Cookie}s to be formatted
     * @return a string suitable for sending in a Cookie header.
     */
    public String formatCookies(Cookie[] cookies) {
        LOG.trace("enter RFC2965Spec.formatCookieHeader(Cookie[])");

        if (cookies == null) {
            throw new IllegalArgumentException("Cookies may not be null");
        }
        int lowestVersion = Integer.MAX_VALUE;
        // pick the lowest version
        for (int i = 0; i < cookies.length; i++) {
            Cookie cookie = cookies[i];
            if (cookie.getVersion() < lowestVersion) {
                lowestVersion = cookie.getVersion();
            }
        }

        boolean hasOldStyleCookie = false;
        // check if cookies array contains set-cookie (old style) cookie
        for (int i = 0; i < cookies.length; i++) {
            if (cookies[i].getHeaderName().equalsIgnoreCase(Header.SET_COOKIE_KEY)) {
                hasOldStyleCookie = true;
                break;
            }
        }

        if ((lowestVersion < 1) || hasOldStyleCookie) {
            // delegate cookie formatting to rfc2109Spec
            CookieSpec rfc2109Spec = CookiePolicy.getCookieSpec(CookiePolicy.RFC_2109);
            return rfc2109Spec.formatCookies(cookies);
        }

        final StringBuffer buffer = new StringBuffer();
        this.formatter.format(buffer,
            new NameValuePair("$Version", Integer.toString(lowestVersion)));

        for (int i = 0; i < cookies.length; i++) {
            buffer.append("; ");
            formatCookieAttributes(buffer, cookies[i]);
        }
        return buffer.toString();
    }

    /**
     * Gets the highest cookie version supported by this cookie specification.
     *
     * @return highest cookie version supported.
     */
    public int getCookieVersion() {
        return 1;
    }
}
