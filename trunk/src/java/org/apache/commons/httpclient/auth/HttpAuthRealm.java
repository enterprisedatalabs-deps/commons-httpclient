/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/auth/HttpAuthRealm.java,v 1.5 2004/02/04 20:52:33 olegk Exp $
 * $Revision: 1.5 $
 * $Date: 2004/02/04 20:52:33 $
 *
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 1999-2003 The Apache Software Foundation.  All rights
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
 * 4. The names "The Jakarta Project", "Commons", and "Apache Software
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

package org.apache.commons.httpclient.auth;

/** The key used to look up authentication credentials.
 * 
 * @author <a href="mailto:oleg@ural.ru">Oleg Kalnichevski</a>
 * @author <a href="mailto:adrian@intencha.com">Adrian Sutton</a>
 */
public class HttpAuthRealm {
    
    /** The authentication scheme the credentials apply to. */
    private String scheme = null;
    
    /** The realm the credentials apply to. */
    private String realm = null;
    
    /** The host the credentials apply to. */
    private String host = null;
        
    /** The port the credentials apply to. */
    private int port = -1;
        
    /** Creates a new authentication realm token for the given 
     * <tt>host</tt>, <tt>port</tt>, <tt>realm</tt>, and 
     * <tt>authentication scheme</tt>.
     * 
     * @param host the host the credentials apply to. May be set
     *   to <tt>null</tt> if credenticals are applicable to
     *   any host. 
     * @param port the port the credentials apply to. May be set
     *   to negative value if credenticals are applicable to
     *   any port. 
     * @param realm the realm the credentials apply to. May be set 
     *   to <tt>null</tt> if credenticals are applicable to
     *   any realm. 
     * @param scheme the authentication scheme the credentials apply to. 
     *   May be set to <tt>null</tt> if credenticals are applicable to
     *   any authentication scheme. 
     */
    public HttpAuthRealm(final String host, int port, 
        final String realm, final String scheme)
    {
        this.host = host;
        this.port = port;
        this.realm = realm;
        this.scheme = scheme;
    }
    
    /** Creates a new authentication realm token  for the given 
     * <tt>host</tt>, <tt>port</tt>, <tt>realm</tt>, and any
     * authentication scheme.
     * 
     * @param host the host the credentials apply to. May be set
     *   to <tt>null</tt> if credenticals are applicable to
     *   any host. 
     * @param port the port the credentials apply to. May be set
     *   to negative value if credenticals are applicable to
     *   any port. 
     * @param realm the realm the credentials apply to. May be set 
     *   to <tt>null</tt> if credenticals are applicable to
     *   any realm. 
     */
    public HttpAuthRealm(final String host, int port, final String realm) {
        this(host, port, realm, null);
    }
    
    /** Creates a new authentication realm token for the given 
     * <tt>host</tt>, <tt>port</tt>, any realm name, and any
     * authentication scheme.
     * 
     * @param host the host the credentials apply to. May be set
     *   to <tt>null</tt> if credenticals are applicable to
     *   any host. 
     * @param port the port the credentials apply to. May be set
     *   to negative value if credenticals are applicable to
     *   any port. 
     */
    public HttpAuthRealm(final String host, int port) {
        this(host, port, null, null);
    }
    
    /** Creates a new authentication realm token  for the given 
     * <tt>host</tt>, <tt>realm</tt>, any port, and any authentication
     * scheme. 
     * 
     * @param host the host the credentials apply to. May be set
     *   to <tt>null</tt> if credenticals are applicable to
     *   any host. 
     * @param realm the realm the credentials apply to. May be set 
     *   to <tt>null</tt> if credenticals are applicable to
     *   any realm. 
     */
    public HttpAuthRealm(final String host, final String realm) {
        this(host, -1, realm, null);
    }
    
    /** 
     * Creates a new authentication realm token that matches any 
     * authentication realm.
     */
    public HttpAuthRealm() {
        this(null, -1, null, null);
    }
    
    /** 
     * Creates a copy of the given authentication realm token.
     */
    public HttpAuthRealm(final HttpAuthRealm token) {
        this(token.host, token.port, token.realm, token.scheme);
    }
    
    /**
     * @return the host
     */
    public String getHost() {
        return this.host;
    }

    /**
     * @return the port
     */
    public int getPort() {
        return this.port;
    }

    /**
     * @return the realm name
     */
    public String getRealm() {
        return this.realm;
    }

    /**
     * @return the scheme type
     */
    public String getScheme() {
        return this.scheme;
    }

    /** Determines if the given parameters match.  Note that <tt>null</tt> acts as a
     * wildcard so if either of the parameters are <tt>null</tt>, it is considered a match.
     * 
     * @param p1 the parameter
     * @param p2 the other parameter
     * @return boolean true if the parameters match, otherwise false.
     */
    private static boolean paramsMatchIgnoreCase(final String p1, final String p2) {
        return p1 == null || p2 == null || p1.equalsIgnoreCase(p2);
    }

    /** Determines if the given parameters match.  Note that <tt>null</tt> acts as a
     * wildcard so if either of the parameters are <tt>null</tt>, it is considered a match.
     * 
     * @param p1 the parameter
     * @param p2 the other parameter
     * @return boolean true if the parameters match, otherwise false.
     */
    private static boolean paramsMatch(final String p1, final String p2) {
        return p1 == null || p2 == null || p1.equals(p2);
    }

    /** Determines if the given parameters match.  Note that negative value acts as a
     * wildcard so if either of the parameters are negative, it is considered a match.
     * 
     * @param p1 the parameter
     * @param p2 the other parameter
     * @return boolean true if the parameters match, otherwise false.
     */
    private static boolean paramsMatch(int p1, int p2) {
        return p1 < 0 || p2 < 0 || p1 == p2;
    }

    /**
     * @see java.lang.Object#equals(Object)
     */
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof HttpAuthRealm)) {
            return super.equals(o);
        }
        HttpAuthRealm that = (HttpAuthRealm) o;
        return 
        paramsMatchIgnoreCase(this.host, that.host) 
          && paramsMatch(this.port, that.port)
          && paramsMatch(this.realm, that.realm)
          && paramsMatchIgnoreCase(this.scheme, that.scheme);
    }

    /**
     * @see java.lang.Object#toString()
     */
    public String toString() {
        StringBuffer buffer = new StringBuffer();
        if (this.scheme != null) {
            buffer.append(this.scheme);
            buffer.append(' ');
        }
        if (this.realm != null) {
            buffer.append("authentication realm '");
            buffer.append(this.realm);
            buffer.append("'");
        } else {
            buffer.append("default authentication realm ");
        }
        if (this.host != null) {
            buffer.append('@');
            buffer.append(this.host);
            if (this.port >= 0) {
                buffer.append(':');
                buffer.append(this.port);
            }
        }
        return buffer.toString();
    }
    /**
     * @see java.lang.Object#hashCode()
     */
    public int hashCode() {
        return ((this.host != null) ? this.host.toLowerCase().hashCode() : 0) + 
               ((this.port >= 0) ? this.port : -1) +
               ((this.realm != null) ? this.realm.hashCode() : 0) +
               ((this.scheme != null) ? this.scheme.toLowerCase().hashCode() : 0);
    }
}
