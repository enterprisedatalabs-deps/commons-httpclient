/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/Attic/Authenticator.java,v 1.16 2002/07/16 03:46:53 jsdever Exp $
 * $Revision: 1.16 $
 * $Date: 2002/07/16 03:46:53 $
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 1999 The Apache Software Foundation.  All rights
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

import org.apache.commons.httpclient.log.Log;
import org.apache.commons.httpclient.log.LogSource;

import java.util.Hashtable;
import java.security.MessageDigest;

/**
 * <p>Utility methods for HTTP authorization and authentication.</p>
 * <p>
 * This class provides utility methods for generating
 * responses to HTTP www and proxy authentication challenges.
 * </p>
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rodney Waldhoff
 * @author <a href="mailto:jsdever@sympatico.ca">Jeff Dever</a>
 * @version $Revision: 1.16 $ $Date: 2002/07/16 03:46:53 $
 */
class Authenticator {
    
    /** <tt>org.apache.commons.httpclient.Authenticator</tt> log. */
    private static final Log log = LogSource.getInstance("org.apache.commons.httpclient.Authenticator");

    /** Base 64 encoder. */
    private static Base64 base64 = new Base64();

    /**
     * The www authenticate challange header
     */
    public static final String WWW_AUTH = "WWW-Authenticate";

    /**
     * The www authenticate response header
     */
    public static final String WWW_AUTH_RESP = "Authorization";

    /**
     * The proxy authenticate challange header
     */
    public static final String PROXY_AUTH = "Proxy-Authenticate";

    /**
     * The proxy authenticate response header
     */
    public static final String PROXY_AUTH_RESP = "Proxy-Authorization";

    /**
     * Add requisite authentication credentials to the given
     * {@link HttpMethod}, if possible.
     *
     * @see HttpState#setCredentials(String, Credentials) HttpState.setCredentials
     * @see #authenticate(HttpMethod,HttpState,Header,String)
     *
     * @param method a {@link HttpMethod} which requires authentication
     * @param state a {@link HttpState} object providing {@link Credentials}
     *
     * @throws HttpException when a parsing or other error occurs
     * @throws UnsupportedOperationException when the given challenge type is not supported
     * @return true if only if a response header was added
     */
    static boolean authenticate(HttpMethod method, HttpState state) 
        throws HttpException, UnsupportedOperationException {

        log.debug("Authenticator.authenticate(HttpMethod, HttpState)");

        Header challengeHeader = method.getResponseHeader(WWW_AUTH);
        if(null == challengeHeader) { return false; }

        return authenticate(method, state, challengeHeader, WWW_AUTH_RESP);
    }

    /**
     * Add requisite proxy authentication credentials to the given
     * {@link HttpMethod}, if possible.
     *
     * @see HttpState#setProxyCredentials(String, Credentials) HttpState.setProxyCredentials
     * @see #authenticate(HttpMethod,HttpState,Header,String)
     *
     * @param method a {@link HttpMethod} which requires authentication
     * @param state a {@link HttpState} object providing {@link Credentials}
     *
     * @throws HttpException when a parsing or other error occurs
     * @throws UnsupportedOperationException when the given challenge type is not supported
     * @return true if only if a response header was added
     */
    static boolean authenticateProxy(HttpMethod method, HttpState state) 
        throws HttpException, UnsupportedOperationException {

        log.debug("Authenticator.authenticateProxy(HttpMethod, HttpState)");

        Header challengeHeader = method.getResponseHeader(PROXY_AUTH);
        if (null == challengeHeader) { return false; }
        return authenticate(method, state, challengeHeader, PROXY_AUTH_RESP);
    }

    /**
     * Add requisite authentication credentials to the given
     * {@link HttpMethod}, if possible, using the given response header
     *
     * Currently only <b>Basic</b> authentication is supported.
     *
     * @param method the {@link HttpMethod http method} to add the authentication
     *      details to
     * @param challengeHeader the header the web server created to challenge the
     *      credentials
     * @param state a {@link HttpState} object providing {@link Credentials}
     * @param respHeader the response header to add (e.g. proxy or standard)
     *
     * @throws HttpException when an error occurs parsing the challenge
     * @throws UnsupportedOperationException when the given challenge type is not supported
     * @return true if only if a response header was added
     */
    private static boolean authenticate(HttpMethod method, HttpState state, Header challengeHeader, String respHeader)
        throws HttpException, UnsupportedOperationException {

        String challenge = challengeHeader.getValue();
        if(null == challenge) { return false; }

        int space = challenge.indexOf(' ');
        if(space < 0) {
            throw new HttpException("Unable to parse authentication challenge \"" + challenge + "\", expected space");
        }
        String authScheme = challenge.substring(0, space);

        if ("basic".equalsIgnoreCase(authScheme)) {
            // FIXME: Note that this won't work if there
            //        is more than one realm within
            //        the challenge
            // FIXME: We could probably make it a bit
            //        more flexible in parsing as well.

            // parse the realm from the authentication challenge
            if(challenge.length() < space + 1) {
                throw new HttpException("Unable to parse authentication challenge \"" + challenge + "\", expected realm");
            }
            String realmstr = challenge.substring(space+1,challenge.length());
            realmstr.trim();
            if(realmstr.length()<"realm=\"\"".length()) {
                throw new HttpException("Unable to parse authentication challenge \"" + challenge + "\", expected realm");
            }
            String realm = realmstr.substring("realm=\"".length(),realmstr.length()-1);
            log.debug("Parsed realm \"" + realm + "\" from challenge \"" + challenge + "\".");
           Header header = Authenticator.basic(realm, state, respHeader);
            if(null != header) {
                method.addRequestHeader(header);
                return true;
            } else {
                return false;
            }
        } else if ("digest".equalsIgnoreCase(authScheme)) {
            // FIXME: Note that this won't work if there
            //        is more than one realm within
            //        the challenge
            // FIXME: We could probably make it a bit
            //        more flexible in parsing as well.

            // parse the realm from the authentication challenge
            if(challenge.length() < space + 1) {
                throw new HttpException("Unable to parse authentication challenge \"" + challenge + "\", expected realm");
            }
            String realmstr = challenge.substring(space+1,challenge.length());
            realmstr.trim();
            if(realmstr.length()<"realm=\"\"".length()) {
                throw new HttpException("Unable to parse authentication challenge \"" + challenge + "\", expected realm");
            }
            String realm = realmstr.substring("realm=\"".length(),realmstr.length()-1);
            log.debug("Parsed realm \"" + realm + "\" from challenge \"" + challenge + "\".");
            Header header = Authenticator.digest(realm, method, state, respHeader);
            if(null != header) {
                method.addRequestHeader(header);
                return true;
            } else {
                return false;
            }
        } else {
            throw new UnsupportedOperationException("Authentication type \"" + authScheme + "\" is not recognized.");
        }
    }

    /**
     * Create a Basic <tt>Authorization</tt> header for the given
     * <i>realm</i> and <i>state</i> to the given <i>method</i>.
     *
     * @param realm the basic realm to authenticate to
     * @param state a {@link HttpState} object providing {@link Credentials}
     * @param respHeader the header's name to store the authentication response
     * in. PROXY_AUTH_RESP will force the proxy credentials to be used.
     *
     * @return a basic <tt>Authorization</tt> header
     *
     * @throws HttpException when no matching credentials are available
     */
    static Header basic(String realm, HttpState state, String respHeader) throws HttpException {
        log.debug("Authenticator.basic(String,HttpState)");
        boolean proxy = PROXY_AUTH_RESP.equals(respHeader);
        UsernamePasswordCredentials cred = null;
        try {
            cred = (UsernamePasswordCredentials) ( proxy ?
                    state.getProxyCredentials(realm) :
                    state.getCredentials(realm));
        } catch(ClassCastException e) {
            throw new HttpException("UsernamePasswordCredentials required for Basic authentication.");
        }
        if(null == cred) {
            if(log.isInfoEnabled()) {
                log.info("No credentials found for realm \"" + realm + "\", attempting to use default credentials.");
            }
            try {
                cred = (UsernamePasswordCredentials)( proxy ?
                        state.getProxyCredentials(null) :
                        state.getCredentials(null));
            } catch(ClassCastException e) {
                throw new HttpException("UsernamePasswordCredentials required for Basic authentication.");
            }
        }
        if(null == cred) {
            throw new HttpException("No credentials available for the Basic authentication realm \"" + realm + "\"/");
        } else {
            return new Header(respHeader, Authenticator.basic(cred));
        }
    }

    /**
     * Return a Basic <tt>Authorization</tt> header value for the
     * given {@link UsernamePasswordCredentials}.
     */
    static String basic(UsernamePasswordCredentials cred) throws HttpException {
        String authString = cred.getUserName() + ":" + cred.getPassword();
        return "Basic " + new String(base64.encode(authString.getBytes()));
    }

    /**
     * Create a Digest <tt>Authorization</tt> header for the given
     * <i>realm</i> and <i>state</i> to the given <i>method</i>.
     *
     * @param realm the basic realm to authenticate to
     * @param state a {@link HttpState} object providing {@link Credentials}
     * @param respHeader the header's name to store the authentication response
     * in. PROXY_AUTH_RESP will force the proxy credentials to be used.
     *
     * @return a digest <tt>Authorization</tt> header
     *
     * @throws HttpException when no matching credentials are available
     */
    static Header digest(String realm, HttpMethod method, HttpState state, String respHeader) throws HttpException {
        log.debug("Authenticator.digest(String,HttpState)");
        boolean proxy = PROXY_AUTH_RESP.equals(respHeader);
        UsernamePasswordCredentials cred = null;
        try {
            cred = (UsernamePasswordCredentials) ( proxy ?
                    state.getProxyCredentials(realm) :
                    state.getCredentials(realm));
        } catch(ClassCastException e) {
            throw new HttpException("UsernamePasswordCredentials required for Digest authentication.");
        }
        if(null == cred) {
            if(log.isInfoEnabled()) {
                log.info("No credentials found for realm \"" + realm + "\", attempting to use default credentials.");
            }
            try {
                cred = (UsernamePasswordCredentials)( proxy ?
                        state.getProxyCredentials(null) :
                        state.getCredentials(null));
            } catch(ClassCastException e) {
                throw new HttpException("UsernamePasswordCredentials required for Digest authentication.");
            }
        }
        if(null == cred) {
            throw new HttpException("No credentials available for the Digest authentication realm \"" + realm + "\"/");
        } else {
            method.addRequestHeader(new Header("cnonce","\""+createCnonce()+"\""));
            method.addRequestHeader(new Header("nc", "00000001"));
            Hashtable headers = getHTTPDigestCredentials(method);
            String digest = createDigest(cred.getUserName(), cred.getPassword(), headers);
            return new Header(respHeader, Authenticator.digest(cred, headers, digest));
        }
    }

    /**
     * Return a Digest <tt>Authorization</tt> header value for the
     * given {@link UsernamePasswordCredentials}.
     */
    static String digest(UsernamePasswordCredentials cred, Hashtable headers, String digest) throws HttpException {
        return "Digest " + createDigestHeader(cred.getUserName(), headers, digest);
    }

    /**
     * @todo + Add createDigest() method
     * Creates an MD5 response digest.
     *
     * @param uname Username
     * @param pwd Password
     * @param dCreds Hashtable containing necessary header parameters to
     * construct the digest. It must/can contain: uri, realm, nonce, cnonce,
     * qop, nc.
     * @return The created digest as string. This will be the response tag's
     * value in the Authentication HTTP header.
     */
    private static String createDigest(String uname, String pwd, Hashtable dCreds) throws HttpException {
        String digAlg = "MD5";
        String method = "POST";

        // Collecting required tokens
        String uri = removeQuotes((String)dCreds.get("uri"));
        String realm = removeQuotes((String)dCreds.get("realm"));
        String nonce = removeQuotes((String)dCreds.get("nonce"));
        String nc = removeQuotes((String)dCreds.get("nc"));
        String cnonce = removeQuotes((String)dCreds.get("cnonce"));
        String qop = removeQuotes((String)dCreds.get("qop"));
        if (qop!=null) qop = "auth";

        MessageDigest md5Helper;
        try {
          md5Helper = MessageDigest.getInstance(digAlg);
        } catch (Exception e) {
            System.out.println("ERROR! Unsupported algorithm in HTTP Digest authentication: "+digAlg);
            HttpException he = new HttpException("Unsupported algorithm in HTTP Digest authentication: "+digAlg);
            throw he;
        }

        // Calculating digest according to rfc 2617
        String a2 = method + ":" + uri;
        String md5a2 = encode(md5Helper.digest(a2.getBytes()));
        String digestValue = uname + ":" + realm + ":" + pwd;
        String md5a1 = encode(md5Helper.digest(digestValue.getBytes()));
        String serverDigestValue;
        if (qop==null) serverDigestValue = md5a1 + ":" + nonce + ":" + md5a2;
        else serverDigestValue = md5a1 + ":" + nonce + ":" + nc + ":" +
                                   cnonce + ":" + qop + ":" + md5a2;
        String serverDigest = encode(md5Helper.digest(serverDigestValue.getBytes()));
        return serverDigest;
    }

    /**
     * @todo + Add createCnonce() method
     * Creates a random cnonce value based on the current time.
     *
     * @return The cnonce value as String.
     * @throws AxisFault if MD5 algorithm is not supported.
     */
    private static String createCnonce() throws HttpException {
        String cnonce;
        String digAlg = "MD5";
        MessageDigest md5Helper;
        try {
          md5Helper = MessageDigest.getInstance(digAlg);
        } catch (Exception e) {
            System.out.println("ERROR! Unsupported algorithm in HTTP Digest authentication: "+digAlg);
            HttpException he = new HttpException("Unsupported algorithm in HTTP Digest authentication: "+digAlg);
            throw he;
        }
        cnonce = Long.toString(System.currentTimeMillis());
        cnonce = encode(md5Helper.digest(cnonce.getBytes()));
        return cnonce;
    }

    /**
     * @todo + Add createDigestHeader() method
     * Creates the header information that must be specified after the "Digest"
     * string in the HTTP Authorization header (digest-response in RFC2617).
     *
     * @param uname Username
     * @param dCreds Hashtable containing header information (uri, realm,
     * nonce, nc, cnonce, opaque, qop).
     * @digest The response tag's value as String.
     * @return The digest-response as String.
     */
    private static String createDigestHeader(String uname, Hashtable dCreds, String digest) {
        StringBuffer sb = new StringBuffer();
        String uri = removeQuotes((String)dCreds.get("uri"));
        String realm = removeQuotes((String)dCreds.get("realm"));
        String nonce = removeQuotes((String)dCreds.get("nonce"));
        String nc = removeQuotes((String)dCreds.get("nc"));
        String cnonce = removeQuotes((String)dCreds.get("cnonce"));
        String opaque = removeQuotes((String)dCreds.get("opaque"));
        String response = digest;
        String qop= removeQuotes((String)dCreds.get("qop"));
        if (qop!=null) qop = "auth";    //we only support auth
        String algorithm = "MD5";       //we only support MD5

        sb.append("username=\""+uname+"\"")
        .append(", realm=\""+realm+"\"")
        .append(", nonce=\""+nonce+"\"")
        .append(", uri=\""+uri+"\"")
        .append((qop==null?"":", qop=\""+qop+"\""))
        .append(", algorithm=\""+algorithm+"\"")
        .append((qop==null?"":", nc="+nc))
        .append((qop==null?"":", cnonce=\""+cnonce+"\""))
        .append(", response=\""+response+"\"")
        .append(", opaque=\""+opaque+"\"");
        return sb.toString();
    }

    /**
     * Takes a <CODE>String</CODE> and cuts its prefix until the first double
     * quotation mark and its suffix from the last double quotation mark (and cuts
     * also the quotation marks).
     *
     * @param str the <CODE>String</CODE> from which the prefix and suffix is to
     *    be cut.
     *
     * @return the stumped <CODE>String</CODE> if the format of <CODE>str</CODE>
     * is <CODE>*"*"*</CODE>. Otherwise the return value is same as
     * <CODE>str</CODE>
     */
    private static String removeQuotes(String str) {
      if (str == null)
        return null;

      int fqpos = str.indexOf("\"")+1;
      int lqpos = str.lastIndexOf("\"");
      if (fqpos > 0 && lqpos > fqpos)
        return str.substring(fqpos,lqpos);
      else
        return str;
    }

    /**
     * @todo + Add encode() method
     * Encodes the 128 bit (16 bytes) MD5 digest into a 32 characters log
     * <CODE>String</CODE> according to RFC 2617.
     *
     * @param binaryData array containing the digest
     * @return encoded MD5, or <CODE>null</CODE> if encoding failed
     */
    private static String encode( byte[] binaryData ) {

      if (binaryData.length != 16)
          return null;

      char[] buffer = new char[32];

      for (int i=0; i<16; i++) {
          int low = (int) (binaryData[i] & 0x0f);
          int high = (int) ((binaryData[i] & 0xf0) >> 4);
          buffer[i*2] = hexadecimal[high];
          buffer[i*2 + 1] = hexadecimal[low];
      }

      return new String(buffer);
    }

    /**
     * Hexa values used when creating 32 character long digest in HTTP Digest in
     * case of authentication.
     *
     * @see #encode(byte[])
     */
    private static final char[] hexadecimal =
            {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
             'a', 'b', 'c', 'd', 'e', 'f'};

    /**
     * Processes the www-authenticate HTTP header received from the server that
     * requires Digest authentication.
     *
     * @param headers The HTTP headers.
     * @return The parameters from www-authenticate header as a Hashtable
     */
    private static Hashtable getHTTPDigestCredentials(HttpMethod method) {
        String authHeader = method.getResponseHeader("www-authenticate").getValue();
        Hashtable ht = new Hashtable(15);
        if (authHeader == null) return ht;
        authHeader = authHeader.substring(7).trim();
        int i = 0;
        int j = authHeader.indexOf(",");
        while(j >= 0) {
            processDigestToken(authHeader.substring(i,j),ht);
            i = j+1;
            j = authHeader.indexOf(",",i);
        }

        if (i < authHeader.length())
            processDigestToken(authHeader.substring(i),ht);
        return ht;
    }

    /**
     * @todo + Add processDigestToken() method
     * Takes an entry of <CODE>"xxx=yyy"</CODE> format, partitions into a key and
     * a value (key will be the left side, value will be the right side of the
     * equal sign) and places that into a <CDE>Hashtable</CODE>.
     *
     * @param token the entry to be processed
     * @param ht the <CODE>java.util.Hashtable</CODE> into which the processed
     *    entry is placed (only if it has <CODE>"xxx=yyy"</CODE> format).
     */
    private static void processDigestToken(String token, Hashtable ht) {
      int eqpos = token.indexOf("=");

      if (eqpos > 0 && eqpos < token.length()-1)
        ht.put(token.substring(0,eqpos).trim(),token.substring(eqpos+1).trim());
    }
}
