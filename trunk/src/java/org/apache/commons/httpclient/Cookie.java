/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/Cookie.java,v 1.26 2002/11/28 00:21:14 jsdever Exp $
 * $Revision: 1.26 $
 * $Date: 2002/11/28 00:21:14 $
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 1999-2002 The Apache Software Foundation.  All rights
 * reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in
 *    the documentation and/or other materials provided with the
 *    distribution.
 *
 * 3. The end-user documentation included with the redistribution, if
 *    any, must include the following acknowlegement:
 *       "This product includes software developed by the
 *        Apache Software Foundation (http://www.apache.org/)."
 *    Alternately, this acknowlegement may appear in the software itself,
 *    if and wherever such third-party acknowlegements normally appear.
 *
 * 4. The names "The Jakarta Project", "HttpClient", and "Apache Software
 *    Foundation" must not be used to endorse or promote products derived
 *    from this software without prior written permission. For written
 *    permission, please contact apache@apache.org.
 *
 * 5. Products derived from this software may not be called "Apache"
 *    nor may "Apache" appear in their names without prior written
 *    permission of the Apache Group.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED
 * WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 * OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED.  IN NO EVENT SHALL THE APACHE SOFTWARE FOUNDATION OR
 * ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF
 * USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT
 * OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 * ====================================================================
 *
 * This software consists of voluntary contributions made by many
 * individuals on behalf of the Apache Software Foundation.  For more
 * information on the Apache Software Foundation, please see
 * <http://www.apache.org/>.
 *
 * [Additional notices, if required by prior licensing conditions]
 *
 */

package org.apache.commons.httpclient;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.RuleBasedCollator;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.StringTokenizer;



/**
 * <p>An HTTP "magic-cookie", as specified in RFC 2109.</p>
 *
 * @author	B.C. Holmes
 * @author <a href="mailto:jericho@thinkfree.com">Park, Sung-Gu</a>
 * @author <a href="mailto:dsale@us.britannica.com">Doug Sale</a>
 * @author Rod Waldhoff
 * @author dIon Gillard
 * @author Sean C. Sullivan
 * @author <a href="mailto:JEvans@Cyveillance.com">John Evans</a>
 * @author Marc A. Saegesser
 * @author <a href="mailto:oleg@ural.ru">Oleg Kalnichevski</a>
 * @version $Revision: 1.26 $ $Date: 2002/11/28 00:21:14 $
 */

public class Cookie extends NameValuePair implements Serializable, Comparator {

    // ----------------------------------------------------------- Constructors

    /**
     * Create a cookie. Default constructor 
     * 
     * The new cookie is assigned 
     */

    public Cookie() {
        this(null, "noname", null, null, null, false);
    }

    /**
     * Create a cookie.
     *
     * @param name    the cookie name
     * @param value   the cookie value
     * @param domain  the host this cookie will be sent to
     */
    public Cookie(String domain, String name, String value) {
        this(domain,name,value,null,null,false);
    }

    /**
     * Create a cookie.
     *
     * @param name    the cookie name
     * @param value   the cookie value
     * @param domain  the host this cookie will be sent to
     * @param path    the path prefix for which this cookie will be sent
     * @param expires the {@link Date} at which this cookie expires,
     *                or <tt>null</tt> if the cookie expires at the end
     *                of the session
     * @param secure  if true this cookie will only be sent over secure connections
     */
    public Cookie(String domain, String name, String value, String path, Date expires, boolean secure) {
        super(name, value);
        log.trace("enter Cookie(String, String, String, String, Date, boolean)");
        if (name == null) {
            throw new IllegalArgumentException("Cookie name may not be null");
        }
        if (name.equals("")) {
            throw new IllegalArgumentException("Cookie name may not be blank");
        }
        this.setPath(path);
        this.setDomain(domain);
        this.setExpiryDate(expires);
        this.setSecure(secure);
    }

    /**
     * Create a cookie.
     *
     * @param name    the cookie name
     * @param value   the cookie value
     * @param domain  the host this cookie will be sent to
     * @param path    the path prefix for which this cookie will be sent
     * @param maxAge  the number of seconds for which this cookie is valid
     * @param secure  if <tt>true</tt> this cookie will only be sent over secure connections
     */
    public Cookie(String domain, String name, String value, String path, int maxAge, boolean secure) {
        this(domain,name,value,path,new Date(System.currentTimeMillis() + maxAge*1000L),secure);
    }

    /**
     * Returns the comment describing the purpose of this cookie, or
     * <tt>null</tt> if no such comment has been defined.
     *
     * @see #setComment(String)
     */
    public String getComment() {
        return _comment;
    }

    /**
     * If a user agent (web browser) presents this cookie to a user, the
     * cookie's purpose will be described using this comment.
     *
     * @see #getComment()
     */
    public void setComment(String comment) {
        _comment = comment;
    }

    /**
     * Returns my expiration {@link Date}, or <tt>null</tt>
     * if none exists.
     * <p><strong>Note:</strong> the object returned by this method is 
     * considered immutable. Changing it (e.g. using setTime()) could result
     * in undefined behaviour. Do so at your peril. </p>
     * @return my expiration {@link Date}, or <tt>null</tt>.
     *
     * @see #setExpiryDate(java.util.Date)
     *
     */
    public Date getExpiryDate() {
        return _expiryDate;
    }

    /**
     * Expiration setter.
     * <p>
     * Netscape's original proposal defined an Expires header that took
     * a date value in a fixed-length variant format in place of Max-Age:
     * <br>
     * <tt>Wdy, DD-Mon-YY HH:MM:SS GMT</tt>
     * <br>
     * Note that the Expires date format contains embedded spaces, and that
     * "old" cookies did not have quotes around values.  Clients that
     * implement to this specification should be aware of "old" cookies and
     * Expires.
     * </p>
     * <p><strong>Note:</strong> the object returned by this method is considered
     * immutable. Changing it (e.g. using setTime()) could result in undefined 
     * behaviour. Do so at your peril.</p>
     *
     * @param expiryDate the {@link Date} after which this cookie is no longer valid.
     *
     * @see #getExpiryDate
     *
     */
    public void setExpiryDate (Date expiryDate) {
        _expiryDate = expiryDate;
    }


    /**
     * Returns <tt>false</tt> if I should be discarded at the end
     * of the "session"; <tt>true</tt> otherwise.
     *
     * @return <tt>false</tt> if I should be discarded at the end
     *         of the "session"; <tt>true</tt> otherwise
     */
    public boolean isPersistent() {
        return (null != _expiryDate);
    }


    /**
     * Returns my domain.
     *
     * @see #setDomain(java.lang.String)
     */
    public String getDomain() {
        return _domain;
    }

    /**
     * Sets my domain.
     * <p>
     * I should be presented only to hosts satisfying this domain
     * name pattern.  Read RFC 2109 for specific details of the syntax.
     * Briefly, a domain name name begins with a dot (".foo.com") and means
     * that hosts in that DNS zone ("www.foo.com", but not "a.b.foo.com")
     * should see the cookie.  By default, cookies are only returned to
     * the host which saved them.
     *
     * @see #getDomain
     */
    public void setDomain(String domain) {
        if (domain != null) {
            int ndx = domain.indexOf(":");
            if (ndx != -1) {
              domain = domain.substring(0, ndx);
            }
            _domain = domain.toLowerCase();
        }
    }


    /**
     * @return my path.
     * @see #setPath(java.lang.String)
     */
    public String getPath() {
        return _path;
    }

    /**
     * Sets my path.
     * <p>
     * I should be presented only with requests beginning with this path.
     * See RFC 2109 for a specification of the default behaviour. Basically, URLs
     * in the same "directory" as the one which set the cookie, and in subdirectories,
     * can all see the cookie unless a different path is set.</p>
     *
     * @see #getPath
     *
     */
    public void setPath(String path) {
        _path = path;
    }

    /**
     * @return <code>true</code> if this cookie should only be sent over secure connections.
     * @see #setSecure(boolean)
     */
    public boolean getSecure() {
        return _secure;
    }

    /**
     * Set my secure flag.
     * <p>
     * When <tt>true</tt> the cookie should only be sent
     * using a secure protocol (https).  This should only be set when
     * the cookie's originating server used a secure protocol to set the
     * cookie's value.
     *
     * @see #getSecure()
     */
    public void setSecure (boolean secure) {
        _secure = secure;
    }

    /**
     *
     * @return the version of the HTTP cookie specification that I use.
     * 
     * @see #setVersion(int)
     *
     */
    public int getVersion() {
        return _version;
    }

    /**
     * Set the version of the HTTP cookie specification I report.
     * <p>
     * The current implementation only sends version 1 cookies.
     * (See RFC 2109 for details.)</p>
     *
     * @see #getVersion
     *
     */
    public void setVersion(int version) {
        _version = version;
    }

    /**
     * 
     * @return <tt>true</tt> if I have expired.
     */
    public boolean isExpired() {
        return (_expiryDate != null  &&
            _expiryDate.getTime() <= System.currentTimeMillis());
    }

    /**
     * 
     * @return <tt>true</tt> if I have expired.
     */
    public boolean isExpired(Date now) {
        return (_expiryDate != null  &&
            _expiryDate.getTime() <= now.getTime());
    }


    /**
     * Indicates whether the cookie had a path specified in a 
     * Path attribute in the set-cookie header.  This value
     * is important for generating the cookie header because 
     * RFC 2109 sec. 4.3.4 says that the cookie header should only 
     * include a $Path attribute if the cookie's path was specified
     * in the set-cookie header.
     *
     * @see #isPathAttributeSpecified
     * @param value True if the cookie's path came from a Path attribute.
     */
    public void setPathAttributeSpecified(boolean value)
    {
        _hasPathAttribute = value;
    }

    /**
     * Returns true if cookie's path was set via a Path attribute in the
     * set-cookie header.
     *
     * @see #setPathAttributeSpecified
     * @return True if cookie's path was specified in the set-cookie header.
     */
    public boolean isPathAttributeSpecified()
    {
        return _hasPathAttribute;
    }

    /**
     * Indicates whether the cookie had a domain specified in a 
     * Domain attribute in the set-cookie header.  This value
     * is important for generating the cookie header because 
     * RFC 2109 sec. 4.3.4 says that the cookie header should only 
     * include a $Domain attribute if the cookie's domain was specified
     * in the set-cookie header.
     *
     * @see #isDomainAttributeSpecified
     * @param value True if the cookie's domain came from a Domain attribute.
     */
    public void setDomainAttributeSpecified(boolean value)
    {
        _hasDomainAttribute = value;
    }

    /**
     * Returns true if cookie's domain was set via a Domain attribute in the
     * set-cookie header.
     *
     * @see #setDomainAttributeSpecified
     * @return True if cookie's domain was specified in the set-cookie header.
     */
    public boolean isDomainAttributeSpecified()
    {
        return _hasDomainAttribute;
    }

    /**
     * Returns a hash code in keeping with the
     * {@link Object#hashCode general hashCode contract}.
     */
    public int hashCode() {
        return super.hashCode() ^
               (null == _path ? 0 : _path.hashCode()) ^
               (null == _domain ? 0 : _domain.hashCode());
    }


    /**
     * Two cookies are equal if the name, path and domain match.
     */
    public boolean equals(Object obj) {
        log.trace("enter Cookie.equals(Object)");
        if ((obj != null) && (obj instanceof Cookie)) {
            Cookie that = (Cookie) obj;
            return (null == this.getName() ? null == that.getName() : this.getName().equals(that.getName())) &&
                   (null == this.getPath() ? null == that.getPath() : this.getPath().equals(that.getPath())) &&
                   (null == this.getDomain() ? null == that.getDomain() : this.getDomain().equals(that.getDomain()));
        } else {
            return false;
        }
    }


    /**
     * Return a string suitable for sending in a Cookie header.
     * @return a string suitable for sending in a Cookie header.
     */
    public String toExternalForm() {
        StringBuffer buf = new StringBuffer();
        buf.append(getName()).append("=").append(getValue());
        if (_path != null && isPathAttributeSpecified()) {
            buf.append("; $Path=");
            buf.append(_path);
        }
        if (_domain != null && isDomainAttributeSpecified()) {
            buf.append("; $Domain=");
            buf.append(_domain);
        }
        return buf.toString();
    }

    /**
     * Return <tt>true</tt> if I should be submitted with a request with
     * given attributes, <tt>false</tt> otherwise.
     * @param domain the host to which the request is being submitted
     * @param port the port to which the request is being submitted (currenlty ignored)
     * @param path the path to which the request is being submitted
     * @param secure <tt>true</tt> if the request is using the HTTPS protocol
     * @param date the time at which the request is submitted
     */
    public boolean matches(String domain, int port, String path, boolean secure, Date date) {
        log.trace("enter Cookie.matches(Strinng, int, String, boolean, Date");
        // FIXME: RFC2109 doesn't consider ports when filtering/matching
        //        cookies. Quoting from Section 2 - Terminology:
        //          The terms request-host and request-URI refer to
        //          the values the client would send to the server
        //          as, respectively, the host (but not port) and
        //          abs_path portions of the absoluteURI (http_URL)
        //          of the HTTP request line.
        //
        //        RFC2965 includes ports in cookie-sending
        //        determination, but only when the cookie is received
        //        via a 'Set-Cookie2' header.
        //
        //        The current implementation doesn't support RFC2965,
        //        and ignores ports when matching cookies.
        if (domain == null) {
            throw new IllegalArgumentException("domain parameter may not be null");
        }
        if (path == null) {
            throw new IllegalArgumentException("path parameter may not be null");
        }
        if (date == null) {
            throw new IllegalArgumentException("date parameter may not be null");
        }
        if (getDomain() == null) {
            log.warn("Invalid cookie state: domain not specified");
            return false;
        }
        if (getPath() == null) {
            log.warn("Invalid cookie state: path not specified");
            return false;
        }
        
        domain = domain.toLowerCase();

        return (
                (getExpiryDate() == null || 
                 getExpiryDate().after(date)) &&      // only add the cookie if it hasn't yet expired
                (domainMatch(domain, getDomain())) && // and the domain pattern matches
                (pathMatch(path, getPath())) &&       // and the path is null or matching
                (getSecure() ? secure : true)         // and if the secure flag is set, only if the request is actually secure
               );
    }

    /**
     * Return <tt>true</tt> if I should be submitted with a request with
     * given attributes, <tt>false</tt> otherwise.
     * @param domain the host to which the request is being submitted
     * @param port the port to which the request is being submitted (currenlty ignored)
     * @param path the path to which the request is being submitted
     */
    public boolean matches(String domain, int port, String path, boolean secure) {
        log.trace("enter Cookie.matches(String, int, String, boolean");
        return matches(domain, port, path, secure, new Date());
    }

    /**
     * Create a <tt>Cookie</tt> header containing
     * all non-expired cookies in <i>cookies</i>,
     * associated with the given <i>domain</i> and
     * <i>path</i>, assuming the connection is not
     * secure.
     * <p>
     * If no cookies match, returns null.
     */
    public static Header createCookieHeader(String domain, String path, Cookie[] cookies) {
        log.trace("enter Cookie.createCookieHeader(String, String, Cookie[])");
        return Cookie.createCookieHeader(domain,path,false,cookies);
    }

    /**
     * Create a <tt>Cookie</tt> header containing
     * all non-expired cookies in <i>cookies</i>,
     * associated with the given <i>domain</i>, <i>path</i> and
     * <i>https</i> setting.
     * <p>
     * If no cookies match, returns null.
     * @exception java.lang.IllegalArgumentException if domain or path is null
     * @deprecated use the version which includes port number and date
     */
    public static Header createCookieHeader(String domain, String path, boolean secure, Cookie[] cookies)
    throws IllegalArgumentException {
	log.trace("enter Cookie.createCookieHeader(String, String, boolean, Cookie[])");

        // Make sure domain isn't null here.  Path will be validated in subsequent call to createCookieHeader
        if(domain == null){
            throw new IllegalArgumentException("null domain in createCookieHeader.");
        }
        // parse port from domain, if any
        int port = secure ? 443 : 80;
        int ndx = domain.indexOf(":");
        if (ndx != -1) {
            try {
                port = Integer.parseInt(domain.substring(ndx+1,domain.length()));
            } catch(NumberFormatException e){
                // ignore?, but at least log
                log.warn("Cookie.createCookieHeader():  Invalid port number in domain " + domain);
            }
        }
        return Cookie.createCookieHeader(domain,port,path,secure,cookies);
    }

    /**
     * Create a <tt>Cookie</tt> header containing
     * all non-expired cookies in <i>cookies</i>,
     * associated with the given <i>domain</i>, <i>port</i>,
     * <i>path</i> and <i>https</i> setting.
     * <p>
     * If no cookies match, returns null.
     * @exception java.lang.IllegalArgumentException if domain or path is null
     */
    public static Header createCookieHeader(String domain, int port, String path, boolean secure, Cookie[] cookies) 
    throws IllegalArgumentException {
    log.trace("enter Cookie.createCookieHeader(String, int, String, boolean, Cookie[])");
        return Cookie.createCookieHeader(domain, port, path, secure, new Date(), cookies);
    }

    /**
     * Create a <tt>Cookie</tt> header containing
     * all cookies in <i>cookies</i>,
     * associated with the given <i>domain</i>, <i>port</i>,
     * <i>path</i> and <i>https</i> setting, and which are
     * not expired according to the given <i>date</i>.
     * <p>
     * If no cookies match, returns null.
     * @exception java.lang.IllegalArgumentException if domain or path is null
     */
    public static Header createCookieHeader(String domain, int port, String path, boolean secure, Date now, Cookie[] cookies) 
    throws IllegalArgumentException {
	 log.trace("enter Cookie.createCookieHeader(String, int, String, boolean, Date, Cookie[])");

        // Validate the domain and path
        if(domain == null){
            throw new IllegalArgumentException("null domain in createCookieHeader.");
        }
        if(path == null){
            throw new IllegalArgumentException("null path in createCookieHeader.");
        }

        boolean added = false;
        StringBuffer value = new StringBuffer();

        if (cookies.length <= 0) {
            return null;
        }
        List addedCookies = new LinkedList();
        for(int i=0;i<cookies.length;i++) {
            if(cookies[i].matches(domain,port,path,secure,now)) {
                addInPathOrder(addedCookies, cookies[i]);
                added = true;
            }
        }
        if (added) {
            /* FIXME.  We assume here that all the cookies we're sending back
             * are the same version.  A better solution might be to separate
             * cookies of different versions and send them on separate cookie
             * headers.
             */
            value.append("$Version=");
            value.append(((Cookie)addedCookies.get(0)).getVersion());
            for (Iterator itr = addedCookies.iterator(); itr.hasNext(); ) {
                Cookie cookie = (Cookie)itr.next();
                value.append("; ");
                value.append(cookie.toExternalForm());
            }

            return new Header("Cookie", value.toString());
        } else {
            return null;
        }
    }

    /**
     * <p>Compares two cookies to determine order for cookie header.</p>
     * <p>Most specific should be first. </p>
     * <p>This method is implemented so a cookie can be used as a comparator for
     * a SortedSet of cookies. Specifically it's used above in the 
     * createCookieHeader method.</p>
     * <p>The compare only compares the path of the cookie, see section 4.3.4 
     * of RFC2109</p>
     */
    public int compare(Object o1, Object o2) {
	log.trace("enter Cookie.compare(Object, Object)");

        if (!(o1 instanceof Cookie)) {
            throw new ClassCastException(o1.getClass().getName());
        }
        if (!(o2 instanceof Cookie)) {
            throw new ClassCastException(o2.getClass().getName());
        }
        Cookie c1 = (Cookie)o1;
        Cookie c2 = (Cookie)o2;
        if (c1.getPath() == null && c2.getPath() == null) {
            return 0;
        } else if (c1.getPath() == null) {
            // null is assumed to be "/"
            if (c2.getPath().equals(PATH_DELIM)) {
                return 0;
            } else {
                return -1;
            }
        } else if (c2.getPath() == null) {
            // null is assumed to be "/"
            if (c1.getPath().equals(PATH_DELIM)) {
                return 0;
            } else {
                return 1;
            }
        } else {
            return stringCollator.compare(c1.getPath(), c2.getPath());
        }
    }

    /**
     * Return a {@link String} representation of me.
     * @see #toExternalForm
     */
    public String toString() {
        return toExternalForm();
    }

    /**
     * Parses the Set-Cookie {@link Header} into an array of
     * <tt>Cookie</tt>s, assuming that the cookies were recieved
     * on an insecure channel.
     *
     * @param domain the domain from which the {@link Header} was received
     * @param port the port from which the {@link Header} was received (currently ignored)
     * @param path the path from which the {@link Header} was received
     * @param setCookie the <tt>Set-Cookie</tt> {@link Header} received from the server
     * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie {@link Header}
     * @throws HttpException if an exception occurs during parsing
     * @throws java.lang.IllegalArgumentException if domain or path are null
     */
    public static Cookie[] parse(String domain, int port, String path, Header setCookie) 
    throws HttpException, IllegalArgumentException {
	 log.trace("enter Cookie.parse(String, int, String, Header)");
        return Cookie.parse(domain,port,path,false,setCookie);
    }

    /**
     * Parses the Set-Cookie {@link Header} into an array of
     * <tt>Cookie</tt>s, assuming that the cookies were recieved
     * on an insecure channel.
     *
     * @param domain the domain from which the {@link Header} was received
     * @param path the path from which the {@link Header} was received
     * @param setCookie the <tt>Set-Cookie</tt> {@link Header} received from the server
     * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie {@link Header}
     * @throws HttpException if an exception occurs during parsing
     * @throws java.lang.IllegalArgumentException if domain or path are null
     */
    public static Cookie[] parse(String domain, String path, Header setCookie) 
    throws HttpException, IllegalArgumentException {
	 log.trace("enter Cookie.parse(String, String, Header)");
        return Cookie.parse(domain,80,path,false,setCookie);
    }

    /**
     * Parses the Set-Cookie {@link Header} into an array of
     * <tt>Cookie</tt>s.
     *
     * @param domain the domain from which the {@link Header} was received
     * @param path the path from which the {@link Header} was received
     * @param secure <tt>true</tt> when the header was recieved over a secure channel
     * @param setCookie the <tt>Set-Cookie</tt> {@link Header} received from the server
     * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie {@link Header}
     * @throws HttpException if an exception occurs during parsing
     * @throws java.lang.IllegalArgumentException if domain or path are null
     */
    public static Cookie[] parse(String domain, String path, boolean secure, Header setCookie) 
    throws HttpException {
	 log.trace("enter Cookie.parse(String, String, boolean, Header)");
        return Cookie.parse(domain,(secure ? 443 : 80),path,secure,setCookie);
    }

    /**
      * Parses the Set-Cookie {@link Header} into an array of
      * <tt>Cookie</tt>s.
      *
      * <P>The syntax for the Set-Cookie response header is:
      *
      * <PRE>
      * set-cookie      =    "Set-Cookie:" cookies
      * cookies         =    1#cookie
      * cookie          =    NAME "=" VALUE * (";" cookie-av)
      * NAME            =    attr
      * VALUE           =    value
      * cookie-av       =    "Comment" "=" value
      *                 |    "Domain" "=" value
      *                 |    "Max-Age" "=" value
      *                 |    "Path" "=" value
      *                 |    "Secure"
      *                 |    "Version" "=" 1*DIGIT
      * </PRE>
      *
      * @param domain the domain from which the {@link Header} was received
      * @param path the path from which the {@link Header} was received
      * @param secure <tt>true</tt> when the {@link Header} was received over HTTPS
      * @param setCookie the <tt>Set-Cookie</tt> {@link Header} received from the server
      * @return an array of <tt>Cookie</tt>s parsed from the Set-Cookie {@link Header}
      * @throws HttpException if an exception occurs during parsing
      * @throws java.lang.IllegalArgumentException if domain or path are null
      */
    public static Cookie[] parse(String domain, int port, String path, boolean secure, Header setCookie) 
        throws HttpException, IllegalArgumentException {
	log.trace("enter Cookie.parse(String, int, String, boolean, Header)");

        // Validate domain and path
        if(domain == null){
            throw new IllegalArgumentException("domain may not be null.");
        }
        if(path == null){
            throw new IllegalArgumentException("path may not be null.");
        }
        if(setCookie == null){
            throw new IllegalArgumentException("set-cookie header may not be null.");
        }

        // Normalize domain name
        domain = domain.toLowerCase();

        /* Build the default path.  Per RFC 2109/4.3.1 this is the 
         * request path up to, but not including, the right-most / charater.
         */
        if(path.length() == 0){
            log.debug("Cookie.parse():  Fixing up empty request path.");
            path = PATH_DELIM;
        }
        String defaultPath = null;
        int lastSlashIndex = path.lastIndexOf(PATH_DELIM);
        if(lastSlashIndex == 0){
            defaultPath = PATH_DELIM;
        }else if(lastSlashIndex > 0){
            defaultPath = path.substring(0, lastSlashIndex);
        }else{
            defaultPath = path;
        }
        HeaderElement[] headerElements =
            HeaderElement.parse(setCookie.getValue());

        Cookie[] cookies = new Cookie[headerElements.length];
        int index = 0;
        for (int i = 0; i < headerElements.length; i++) {

            Cookie cookie = new Cookie(domain,
                                       headerElements[i].getName(),
                                       headerElements[i].getValue(),
                                       defaultPath, 
                                       null,
                                       false);

            // cycle through the parameters
            NameValuePair[] parameters = headerElements[i].getParameters();
            // could be null. In case only a header element and no parameters.
            if (parameters != null) {
                boolean discard_set = false, secure_set = false;
                for (int j = 0; j < parameters.length; j++) {
                    String name = parameters[j].getName().toLowerCase();

                    // check for required value parts
                    if ( (name.equals("version") || name.equals("max-age") ||
                          name.equals("domain") || name.equals("path") ||
                          name.equals("comment") || name.equals("expires")) &&
                          parameters[j].getValue() == null) {
                        if(log.isDebugEnabled()) {
                            log.debug("Cookie.parse(): Unable to parse set-cookie header \"" + setCookie.getValue() + "\" because \"" + parameters[j].getName() + "\" requires a value in cookie \"" + headerElements[i].getName() + "\".");
                        }
                        throw new HttpException(
                            "Bad Set-Cookie header: " + setCookie.getValue() +
                            "\nMissing value for " +
                            parameters[j].getName() +
                            " attribute in cookie '" +
                            headerElements[i].getName() + "'");
                    }

                    if (name.equals("version")) {
                        try {
                           cookie.setVersion(
                               Integer.parseInt(parameters[j].getValue()));
                        } catch (NumberFormatException nfe) {
                            if(log.isDebugEnabled()) {
                                log.debug("Cookie.parse(): Exception attempting to parse set-cookie header \"" + setCookie.getValue() + "\" because version attribute value \"" + parameters[j].getValue() + "\" is not a number in cookie \"" + headerElements[i].getName() + "\".",nfe);
                            }
                            throw new HttpException(
                                    "Bad Set-Cookie header: " +
                                    setCookie.getValue() + "\nVersion '" +
                                    parameters[j].getValue() + "' not a number");
                        }
                    } else if (name.equals("path")) {
                        cookie.setPath(parameters[j].getValue());
                        cookie.setPathAttributeSpecified(true);
                    } else if (name.equals("domain")) {
                        String d = parameters[j].getValue().toLowerCase();
                        // add leading dot if not present and if domain is
                        // not the full host name

                        // FIXME: Is this the right thing to do?
                        //        According to 4.3.2 of RFC 2109,
                        //        we should reject these.
                        //        I'm not sure this rejection logic
                        //        is RFC 2109 compliant otherwise either
                        //        (probably MSIE and Netscape aren't
                        //        either)

                        if (d.charAt(0) != '.' && !d.equals(domain))
                            cookie.setDomain("." + d);
                        else
                            cookie.setDomain(d);
                        cookie.setDomainAttributeSpecified(true);
                    } else if (name.equals("max-age")) {
                        int age;
                        try {
                            age = Integer.parseInt(parameters[j].getValue());
                        } catch (NumberFormatException e) {
                            if(log.isDebugEnabled()) {
                                log.debug("Cookie.parse(): Exception attempting to parse set-cookie header \"" + setCookie.getValue() + "\" because max-age attribute value \"" + parameters[j].getValue() + "\" is not a number in cookie \"" + headerElements[i].getName() + "\".",e);
                            }
                            throw new HttpException(
                                    "Bad Set-Cookie header: " +
                                    setCookie.getValue() + " Max-Age '" +
                                    parameters[j].getValue() + "' not a number");
                        }
                        cookie.setExpiryDate(new Date(System.currentTimeMillis() +
                                age * 1000L));
                    } else if (name.equals("secure")) {
                        cookie.setSecure(true);
                    } else if (name.equals("comment")) {
                        cookie.setComment(parameters[j].getValue());
                    } else if (name.equals("expires")) {
                        boolean set = false;
                        String expiryDate = parameters[j].getValue();
                        // trim single quotes around expiry if present
                        // see http://nagoya.apache.org/bugzilla/show_bug.cgi?id=5279
                        if(null != expiryDate) {
                            if(expiryDate.length() > 1 &&
                                    expiryDate.startsWith("'") &&
                                    expiryDate.endsWith("'")) {
                                expiryDate = expiryDate.substring(1,expiryDate.length()-1);
                            }
                        }
                        for(int k=0;k<expiryFormats.length;k++) {
                            try {
                                Date date = expiryFormats[k].parse(expiryDate);
                                cookie.setExpiryDate(date);
                                set = true;
                                break;
                            } catch (ParseException e) {
                                if(log.isDebugEnabled()) {
                                    log.debug("Cookie.parse(): Exception attempting to parse set-cookie header \"" + setCookie.getValue() + "\" because expires attribute value \"" + parameters[j].getValue() + "\" cannot be parsed by date format \"" + k + "\" in cookie " + headerElements[i].getName() + "\". Will try another.");
                                }
                            }
                        }
                        if(!set) {
                            if(log.isInfoEnabled()) {
                                log.info("Cookie.parse(): Unable to parse expiration date parameter: \"" + expiryDate + "\"");
                            }
                            throw new HttpException("Unable to parse expiration date parameter: \"" + expiryDate + "\"");
                        }
                    }
                }
            }

            // check version
            if (cookie.getVersion() < 0 || cookie.getVersion() > 1) {
                if(log.isInfoEnabled()) {
                    log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because it has an unrecognized version attribute (" + cookie.getVersion() + ").");
                }
                throw new HttpException(
                        "Bad Set-Cookie header: " + setCookie.getValue() +
                        " Illegal Version attribute");
            }

            // security check... we musn't allow the server to give us an
            // invalid domain scope

            // Validate the cookies domain attribute.  NOTE:  Domains without any dots are
            // allowed to support hosts on private LANs that don't have DNS names.  Since
            // they have no dots, to domain-match the request-host and domain must be identical
            // for the cookie to sent back to the origin-server.
            if (cookie.getDomain() != null && !cookie.getDomain().equals("localhost") && domain.indexOf(".") >= 0) {

                // Not required to have at least two dots.  RFC 2965.
                // A Set-Cookie2 with Domain=ajax.com will be accepted.

                // domain must domain match host
                if (!domain.endsWith(cookie.getDomain())){
                    if(log.isInfoEnabled()) {
                        log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because \"" + cookie.getName() + "\" has an illegal domain attribute (\"" + cookie.getDomain() + "\") for the domain \"" + domain + "\".");
                    }
                    throw new HttpException(
                        "Bad Set-Cookie header: " + setCookie.getValue() +
                        " Illegal domain attribute" + cookie.getDomain());
                }

                if(cookie.getVersion() == 0){
                    // Validate domain using Netscape cookie specification
                    int domainParts = new StringTokenizer(cookie.getDomain(), ".").countTokens();
                    if(isSpecialDomain(cookie.getDomain())){
                        if(domainParts < 2){
                            if(log.isInfoEnabled()) {
                                log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because \"" + cookie.getName() + "\" has an illegal domain attribute (\"" + cookie.getDomain() + "\") for the given domain \"" + domain + "\".  It violoates the Netscape cookie specification for special TLDs.");
                            }
                            throw new HttpException(
                                "Bad Set-Cookie header: " + setCookie.getValue() +
                                " Illegal domain attribute " + cookie.getDomain());
                        }
                    }else{
                        if(domainParts < 3){
                            if(log.isInfoEnabled()) {
                                log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because \"" + cookie.getName() + "\" has an illegal domain attribute (\"" + cookie.getDomain() + "\") for the given domain \"" + domain + "\".  It violoates the Netscape cookie specification for non-special TLDs.");
                            }
                            throw new HttpException(
                                "Bad Set-Cookie header: " + setCookie.getValue() +
                                " Illegal domain attribute " + cookie.getDomain());
                        }

                    }
                }else{
                    // domain must have at least one embedded dot
                    int dotIndex = cookie.getDomain().indexOf('.', 1);
                    if(dotIndex < 0 || dotIndex == cookie.getDomain().length()-1){
                        throw new HttpException("Bad set-cookie header:  " + setCookie.getValue() + 
                                                "Illegal domain attribute " + cookie.getDomain() +
                                                ".  The domain contains no embedded dots.");
                    }
                    // host minus domain may not contain any dots
                    if (domain.substring(0,
                            domain.length() -
                            cookie.getDomain().length()).indexOf('.') != -1) {
                        if(log.isInfoEnabled()) {
                            log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because \"" + cookie.getName() + "\" has an illegal domain attribute (\"" + cookie.getDomain() + "\") for the given domain \"" + domain + "\".");
                        }
                        throw new HttpException(
                            "Bad Set-Cookie header: " + setCookie.getValue() +
                            " Illegal domain attribute " + cookie.getDomain());
                    }
                }
            }

            // another security check... we musn't allow the server to give us a
            // cookie that doesn't match this path

            if(cookie.getPath() != null && (!path.startsWith(cookie.getPath()))) {
                if(log.isInfoEnabled()) {
                    log.info("Cookie.parse(): Rejecting set cookie header \"" + setCookie.getValue() + "\" because \"" + cookie.getName() + "\" has an illegal path attribute (\"" + cookie.getPath() + "\") for the given path \"" + path + "\".");
                }
                throw new HttpException(
                    "Bad Set-Cookie header: " + setCookie.getValue() +
                    " Header targets a different path, found \"" +
                    cookie.getPath() + "\" for \"" + path + "\"");
            }

            // set path if not otherwise specified
            if(null == cookie.getPath()) {
                if(null != path) {
                    if(!path.endsWith(PATH_DELIM)) {
                        int x = path.lastIndexOf(PATH_DELIM);
                        if(0 < x) {
                            cookie.setPath(path.substring(0,x));
                        } else {
                            cookie.setPath(PATH_DELIM);
                        }
                    } else {
                        cookie.setPath(path);
                    }
                }
            }

            if(log.isDebugEnabled()){
                log.debug("Cookie.parse():  Adding cookie - " + cookie.toString());
            }
            cookies[index++] = cookie;
        }

        return cookies;
    }

    /**
     * Checks if the given domain is in one of the seven special
     * top level domains defined by the Netscape cookie specification.
     */
    private static boolean isSpecialDomain(String domain)
    {
        String ucDomain = domain.toUpperCase();
        if(ucDomain.endsWith(".COM") ||
           ucDomain.endsWith(".EDU") ||
           ucDomain.endsWith(".NET") ||
           ucDomain.endsWith(".GOV") ||
           ucDomain.endsWith(".MIL") ||
           ucDomain.endsWith(".ORG") ||
           ucDomain.endsWith(".INT")){
            return true;
        }

        return false;

    }

    /**
     * Performs a domain-match as described in RFC2109.
     */
    private static boolean domainMatch(String host, String domain)
    {
        boolean match = host.equals(domain) ||
                        (domain.startsWith(".") && host.endsWith(domain));

        return match;
    }

    /**
     * Performs a path-match slightly smarter than a straight-forward startsWith check.
     */
    private static boolean pathMatch(final String path, final String topmostPath)
    {
        boolean match = path.startsWith( topmostPath );
        if (match) {
            if (!topmostPath.endsWith(PATH_DELIM)) {
                match = (path.charAt(topmostPath.length()) == PATH_DELIM_CHAR);
            }
        }
        return match;
    }

    /**
     * Adds the given cookie into the given list in descending path order.  That is, 
     * more specific path to least specific paths.  This may not be the fastest
     * algorythm, but it'll work OK for the small number of cookies we're 
     * generally dealing with.
     *
     * @param list - the list to add the cookie to
     * @param addCookie - the Cookie to add to list
     */
    private static void addInPathOrder(List list, Cookie addCookie)
    {
        int i = 0;

        for(i=0;i<list.size();i++){
            Cookie c = (Cookie)list.get(i);
            if(addCookie.compare(addCookie, c) > 0){
                break;
            }
        }
        list.add(i, addCookie);
    }

   // ----------------------------------------------------- Instance Variables

   /** My comment. */
   private String  _comment;

   /** My domain. */
   private String  _domain;

   /** My expiration {@link Date}. */
   private Date    _expiryDate;

   /** My path. */
   private String  _path;

   /** My secure flag. */
   private boolean _secure;

   /** Specifies if the set-cookie header included a Path attribute for this cookie */
   private boolean _hasPathAttribute = false;

   /** Specifies if the set-cookie header included a Domain attribute for this cookie */
   private boolean _hasDomainAttribute = false;

   /** The version of the cookie specification I was created from. */
   private int     _version = 0;

   // -------------------------------------------------------------- Constants

   /** List of valid date formats for the "expires" cookie attribute. */
   private static final DateFormat[] expiryFormats = {
       // RFC 1123, 822, Date and time specification is English.
       new SimpleDateFormat("EEE, dd-MMM-yy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE, dd-MMM-yyyy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE dd-MMM-yy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE dd-MMM-yyyy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE dd MMM yy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE dd MMM yyyy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE, dd MMM yy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US),
       new SimpleDateFormat("EEE, dd-MMM-yyyy HH-mm-ss z", Locale.US),
       new SimpleDateFormat("EEE dd-MMM-yyyy HH-mm-ss z", Locale.US)
   };

   /** Collator for Cookie comparisons.  Could be replaced with references to specific Locales. */
   private static final RuleBasedCollator stringCollator =
        (RuleBasedCollator)RuleBasedCollator.getInstance(
                                                new Locale("en", "US", ""));

   /** Path delimiter */
   private static final String PATH_DELIM = "/";
   private static final char   PATH_DELIM_CHAR = PATH_DELIM.charAt(0);

   /** Log object for this class */
   private static final Log log = LogFactory.getLog(Cookie.class);

}

