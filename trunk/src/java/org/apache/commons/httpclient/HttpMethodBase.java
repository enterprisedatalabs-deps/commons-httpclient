/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethodBase.java,v 1.42 2002/08/02 11:40:45 jsdever Exp $
 * $Revision: 1.42 $
 * $Date: 2002/08/02 11:40:45 $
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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.StringTokenizer;

/**
 * <p>An abstract base implementation of {@link HttpMethod}.</p>
 * <p>At minimum, subclasses will need to override</p>
 * <ul><dl>
 *  <dt>{@link #getName}</dt>
 *  <dd>to return the approriate name for this method</dd>
 * </dl></ul>
 * <p>When a method's request may contain a body,
 * subclasses will typically want to override:</p>
 * <ul><dl>
 *  <dt>{@link #getRequestContentLength}</dt>
 *  <dd>to indicate the length (in bytes) of that body</dd>
 *  <dt>{@link #writeRequestBody writeRequestBody(HttpState,HttpConnection)}</dt>
 *  <dd>to write the body</dd>
 * </dl></ul>
 * <p>When a method requires additional request headers,
 * subclasses will typically want to override:</p>
 * <ul><dl>
 *  <dt>{@link #addRequestHeaders addRequestHeaders(HttpState,HttpConnection)}</dt>
 *  <dd>to write those headers</dd>
 * </dl></ul>
 * <p>When a method expects specific response headers,
 * subclasses may want to override:</p>
 * <ul><dl>
 *  <dt>{@link #processResponseHeaders processResponseHeaders(HttpState,HttpConnection)}</dt>
 *  <dd>to handle those headers</dd>
 * </dl></ul>
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rodney Waldhoff
 * @author Sean C. Sullivan
 * @author <a href="mailto:dion@apache.org">dIon Gillard</a>
 * @author <a href="mailto:jsdever@apache.org">Jeff Dever</a>
 * @author <a href="mailto:dims@apache.org">Davanum Srinivas</a>
 * @author Ortwin Glück
 * @version $Revision: 1.42 $ $Date: 2002/08/02 11:40:45 $
 */
public abstract class HttpMethodBase implements HttpMethod {

    // ----------------------------------------------------------- Constructors

    /**
     * No-arg constructor.
     */
    public HttpMethodBase() {
    }

    /**
     * Path-specifying constructor.
     *
     * @param path my path
     */
    public HttpMethodBase(String path) {
        setPath(path);
    }

    // ------------------------------------------- Property Setters and Getters

    /**
     * Obtain the name of this method, suitable for use in the "request line",
     * for example <tt>GET</tt> or <tt>POST</tt>.
     * @return the name of this method
     */
    public abstract String getName();

    /**
     * Set the path part of my request.
     * @param path the path to request
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Get the path part of my request.
     * @return the path to request or "/" if the path is blank.
     */
    public String getPath() {
        return (path == null || path.equals("")) ? "/" : path;
    }

    /**
     * Turns strict mode on or off.  In strict mode (the default)
     * we following the letter of RFC 2616, the Http 1.1 specification.
     * If strict mode is turned off we attempt to violate the specification
     * in the same way that most Http user agent's do (and many HTTP servers
     * expect.
     *
     * NOTE:  StrictMode is currently experimental and its functionlaity may
     *        change in the future.
     *
     */
    public void setStrictMode(boolean strictMode) {
        this.strictMode = strictMode;
    }

    /**
     * Returns the value of strictMode.
     *
     * NOTE:  StrictMode is currently experimental and its functionlaity may 
     *        change in the future.
     *
     * @return true if strict mode is enabled.
     */
    public boolean isStrictMode() {
        return strictMode;
    }

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * Note that header-name matching is case-insensitive.
     * @param headerName the header's name
     * @param headerValue the header's value
     */
    public void setRequestHeader(String headerName, String headerValue) {
        Header header = new Header(headerName, headerValue);
        setRequestHeader(header);
    }

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * Note that header-name matching is case insensitive.
     * @param header the header
     */
    public void setRequestHeader(Header header) {
        requestHeaders.put(header.getName().toLowerCase(),header);
    }

    /**
     * Add the specified request header, NOT overwriting any
     * previous value.
     * Note that header-name matching is case insensitive.
     * @param headerName the header's name
     * @param headerValue the header's value
     */
    public void addRequestHeader(String headerName, String headerValue) {
        // "It must be possible to combine the multiple header fields into
        // one "field-name: field-value" pair, without changing the
        // semantics of the message, by appending each subsequent field-value
        // to the first, each separated by a comma."
        //   - HTTP/1.0 (4.3)
        Header header = (Header)(requestHeaders.get(headerName.toLowerCase()));
        if (null == header) {
            // header doesn't exist already, simply create with name and value
            header = new Header(headerName, headerValue);
        } else {
            // header exists, add this value to the comma separated list
            header.setValue(getNewHeaderValue(header, headerValue));
        }
        setRequestHeader(header);
    }

    /**
     * "It must be possible to combine the multiple header fields into
     * one "field-name: field-value" pair, without changing the
     * semantics of the message, by appending each subsequent field-value
     * to the first, each separated by a comma."
     */
    private String getNewHeaderValue(Header existingHeader, String value) {
        String existingValue = existingHeader.getValue();
        if (existingValue == null) {
            existingValue = "";
        }
        String newValue = value;
        if (value == null) {
            newValue = "";
        }
        return existingValue + ", " + newValue;
    }
    
    /**
     * Add the specified request header.
     *
     * If a header of the same name already exists, the new value will be
     * appended onto the the existing value list. 
     * A <i>header</i> value of <code>null</code> will be ignored. 
     * Note that header-name matching is case insensitive.
     *
     * @param header the header to add to the request
     */
    public void addRequestHeader(Header header) {
        log.trace("HttpMethodBase.addRequestHeader(Header)");

        if (header == null) {
          log.debug("null header value ignored");
        } else {
            addRequestHeader(header.getName(), header.getValue());
        }
    }

    /**
     * Get the request header associated with the given name.
     * Note that header-name matching is case insensitive.
     * @param headerName the header name
     * @return the header
     */
    public Header getRequestHeader(String headerName) {
        return (Header)(requestHeaders.get(headerName.toLowerCase()));
    }

    /**
     * Remove the request header associated with the given name.
     * Note that header-name matching is case insensitive.
     * @param headerName the header name
     */
    public void removeRequestHeader(String headerName) {
        requestHeaders.remove(headerName.toLowerCase());
    }

    /**
     * Whether or not I should automatically follow
     * HTTP redirects (status code 302, etc.)
     * @return <tt>true</tt> if I will automatically follow HTTP redirects
     */
    public boolean getFollowRedirects() {
        return this.followRedirects;
    }

    /**
     * Set whether or not I should automatically follow
     * HTTP redirects (status code 302, etc.)
     */
    public void setFollowRedirects(boolean followRedirects) {
        this.followRedirects = followRedirects;
    }

    /**
     * Set my query string.
     * @param queryString the query string
     */
    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    /**
     * Set my query string.
     * @param params an array of {@link NameValuePair}s
     *               to add as query string parameterss
     */
    public void setQueryString(NameValuePair[] params) {
        log.trace("enter HttpMethodBase.setQueryString(NameValuePair[])");
        StringBuffer buf = new StringBuffer();
        boolean needAmp = false;
        for(int i = 0;i < params.length; i++) {
            if (params[i].getName() != null) {
                if (needAmp) {
                    buf.append("&");
                } else {
                    needAmp = true;
                }
                buf.append(URIUtil.encode(params[i].getName()))
                    .append("=");
                if (params[i].getValue() != null) {
                    buf.append(URIUtil.encode(params[i].getValue()));
                }
            }
        }
        queryString = buf.toString();
    }

    /**
     * Get my query string.
     */
    public String getQueryString() {
        return queryString;
    }

    /**
     * Return an array of my request headers.
     */
    public Header[] getRequestHeaders() {
        return (Header[])(requestHeaders.values().toArray(
            new Header[requestHeaders.size()]));
    }

    // ---------------------------------------------------------------- Queries

    /**
     * Confirm that I am ready to execute.
     * <p>
     * This implementation always returns <tt>true</tt>.
     * @return <tt>true</tt>
     */
    public boolean validate() {
        return true;
    }

    /**
     * Return the status code associated with the latest response.
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Return the status text (or "reason phrase") associated with the latest
     * response.
     */
    public String getStatusText() {
        return statusText;
    }

    /**
     * Return an array my response headers.
     */
    public Header[] getResponseHeaders() {
        return (Header[])(responseHeaders.values().toArray(
            new Header[responseHeaders.size()]));
    }

    /**
     * Return the specified response headers.
     */
    public Header getResponseHeader(String headerName) {
        return (Header)(responseHeaders.get(headerName.toLowerCase()));
    }

    /**
     * Return my response body, if any,
     * as a byte array.
     * Otherwise return <tt>null</tt>.
     */
    public byte[] getResponseBody() {
        return responseBody;
    }

    /**
     * Return my response body, if any,
     * as a {@link String}.
     * Otherwise return <tt>null</tt>.
     */
    public String getResponseBodyAsString() {
        return null == responseBody ? null : new String(responseBody);
    }

    /**
     * Return my response body, if any,
     * as an {@link InputStream}.
     * Otherwise return <tt>null</tt>.
     */
    public InputStream getResponseBodyAsStream() throws IOException {
        return null == responseBody ? null : 
            new ByteArrayInputStream(responseBody);
    }

    /**
     * Return <tt>true</tt> if I have been {@link #execute executed}
     * but not recycled.
     */
    public boolean hasBeenUsed() {
       return used;
    }

    /**
     * Write a request and read the response. Retry, if needed, up to 
     * {@link #maxRetries} times.
     *
     * @param state the current state
     * @param connection the connection for communication
     * @throws HttpException when errors occur as part of the HTTP protocol
     *      conversation
     * @throws IOException when an I/O error occurs communicating with the 
     *      server
     */
    private void processRequest(HttpState state, HttpConnection connection)
    throws HttpException, IOException {
        for (int retryCount = 1; retryCount <= maxRetries; retryCount++) {
            try {
                if (!connection.isOpen()) {
                    log.debug("HttpMethodBase.execute(): opening connection.");
                    connection.open();
                }
                writeRequest(state, connection);
                used = true;
                readResponse(state,connection);
                return;
            } catch (HttpRecoverableException e) {
                connection.close();
                log.debug("HttpMethodBase.processRequest():  retrying...");
                if (retryCount == maxRetries) {
                    throw e;
                }
            }
        }
        // should never happen
        throw new HttpException("HttpMethodBase.processRequest(): retry count"
            + " exceeded");
    }
    
    /**
     * On a {@link HttpStatus#SC_CONTINUE continue}, if there are more request
     * bytes to be sent, write them to the connection
     *
     * @param state the current state
     * @param connection the connection for communication
     * @throws HttpException when errors occur as part of the HTTP protocol
     *      conversation
     * @throws IOException when an I/O error occurs communicating with the 
     *      server
     */
    private void writeRemainingRequestBody(HttpState state, 
    HttpConnection connection) throws HttpException, IOException {
        if (HttpStatus.SC_CONTINUE == statusCode) {
            if (!bodySent) {
                bodySent = writeRequestBody(state, connection);
            } else {
                log.warn("HttpMethodBase.execute(): received 100 response, "
                    + "but I've already sent the response. Ignoring.");
                // According to RFC 2616 this respose should be ignored
            }
            readResponse(state,connection);
        }
    }

    /**
     * Close the provided HTTP connection, if:
     *  http 1.0 and not using the 'connect' method, or
     *  http 1.1 and the Connection: close header is sent
     *
     * @param connection the HTTP connection to process
     */
    private void closeConnection(HttpConnection connection) {
        if (!http11) {
            if (getName().equals(ConnectMethod.NAME) 
                && (statusCode == HttpStatus.SC_OK)) {
                log.debug("HttpMethodBase.execute(): leaving connection "
                    + "open for tunneling");
            } else {
                log.debug("HttpMethodBase.execute(): closing connection "
                    + "since we're using HTTP/1.0");
                connection.close();
            }
        } else {
            Header connectionHeader = getResponseHeader("connection");
            if (null != connectionHeader
                && "close".equalsIgnoreCase(connectionHeader.getValue())) {
                log.debug("HttpMethodBase.execute(): closing connection "
                    + "since \"Connection: close\" header found.");
                connection.close();
            }
        }

    }
    
    /**
     * process a response that requires authentication
     *
     * @param state the current state
     * @param connection the connection for communication
     * @return true if the request has completed process, false if more attempts
     *      are needed
     */
    private boolean processAuthenticationResponse(HttpState state, 
    HttpConnection connection) {

        Set realms = new HashSet();
        Set proxyRealms = new HashSet();

        // handle authentication required
        Header wwwauth = null;
        Set realmsUsed = null;
        switch (statusCode) {
            case HttpStatus.SC_UNAUTHORIZED:
                wwwauth = getResponseHeader(Authenticator.WWW_AUTH);
                realmsUsed = realms;
                break;

            case HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED:
                wwwauth = getResponseHeader(Authenticator.PROXY_AUTH);
                realmsUsed = proxyRealms;
                break;
        }
        boolean authenticated = false;
        // if there was a header requesting authentication
        if (null != wwwauth) {
            String pathAndCreds = getPath() + ":" + wwwauth.getValue();
            if (realmsUsed.contains(pathAndCreds)) {
                if (log.isInfoEnabled()) {
                    log.info("Already tried to authenticate to \"" 
                        + wwwauth.getValue() + "\" but still receiving "
                        + statusCode + ".");
                }
                return true;
            } else {
                realmsUsed.add(pathAndCreds);
            }

            try {
                //remove preemptive header and reauthenticate
                switch (statusCode) {
                    case HttpStatus.SC_UNAUTHORIZED:
                        removeRequestHeader(Authenticator.WWW_AUTH_RESP);
                        authenticated = Authenticator.authenticate(this, state);
                        break;
                    case HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED:
                        removeRequestHeader(Authenticator.PROXY_AUTH_RESP); 
                        authenticated = Authenticator.authenticateProxy(this,state);
                        break;
                }
            } catch (HttpException httpe) {
                log.warn("Exception thrown authenticating", httpe);
                return true; // finished request
            } catch (UnsupportedOperationException uoe) {
                log.warn("Exception thrown authenticating", uoe);
                return true; // finished request
            }

            if (!authenticated) {
                // won't be able to authenticate to this challenge
                // without additional information
                log.debug("HttpMethodBase.execute(): Server demands "
                    + "authentication credentials, but none are "
                    + "available, so aborting.");
            } else {
                log.debug("HttpMethodBase.execute(): Server demanded "
                    + "authentication credentials, will try again.");
                // let's try it again, using the credentials
            }
        }
        
        return !authenticated; // finished processing if we aren't authenticated
    }
    
    // --------------------------------------------------------- Action Methods


    /**
     * Execute this method.
     *
     * @param state {@link HttpState} information to associate with this 
     *      request. Must be non-null.
     * @param connection the {@link HttpConnection} to write to/read from.
     *      Must be non-null.
     *
     * @throws IOException if an I/O error occurs
     * @throws HttpException  if an protocol exception occurs
     *
     * @return the integer status code if one was obtained, or <tt>-1</tt>
     */
    public int execute(HttpState state, HttpConnection connection) 
    throws HttpException, IOException {
        // FIXME: This method is too large
        log.trace("enter HttpMethodBase.execute(HttpState, HttpConnection)");


        if (null == state) {
            throw new NullPointerException("HttpState parameter");
        }

        if (null == connection) {
            throw new NullPointerException("HttpConnection parameter");
        }

        if (hasBeenUsed()) {
            throw new HttpException("Already used, but not recycled.");
        }

        if (!validate()) {
            throw new HttpException("Not valid");
        }

        //pre-emptively add the authorization header, if required.
        Authenticator.authenticate(this, state);
        if (connection.isProxied()) {
            Authenticator.authenticateProxy(this, state);
        }

        Set visited = new HashSet();
        retryCount = 0;
        for(;;) {
            visited.add(connection.getHost() + ":" + connection.getPort() + "|"
                + HttpMethodBase.generateRequestLine(
                connection, getName(), getPath(), getQueryString(), 
                (http11 ? "HTTP/1.1" : "HTTP/1.0")));

            log.debug("HttpMethodBase.execute(): looping.");

            processRequest(state, connection);
            writeRemainingRequestBody(state, connection);
            closeConnection(connection); // if needed

            // process authentication response
            if ((HttpStatus.SC_UNAUTHORIZED == statusCode)
                || (HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED == statusCode)) {
                if (processAuthenticationResponse(state, connection)) {
                    break;
                } else {
                    continue;
                }
            } else if (HttpStatus.SC_MOVED_TEMPORARILY == statusCode ||
                HttpStatus.SC_MOVED_PERMANENTLY == statusCode ||
                HttpStatus.SC_TEMPORARY_REDIRECT == statusCode) {
                // process redirect
                if (getFollowRedirects()) {
                    //
                    // Note that we cannot currently support
                    // redirects that change the HttpConnection
                    // parameters (host, port, protocol)
                    // because we don't yet have a good way to
                    // get the new connection.
                    //
                    // For the time being, we just return
                    // the 302 response, and allow the user
                    // agent to resubmit if desired.
                    //
                    Header location = getResponseHeader("location");
                    if (location != null) {
                        URL url = null;
                        try {
                            if (location.getValue().startsWith("/")) {
                                if (log.isDebugEnabled()) {
                                    log.debug("Following relative Location header \"" + location + "\".");
                                }
                                String protocol = connection.isSecure() ? "https" : "http";
                                int port = connection.getPort();
                                if (-1 == port) {
                                    port = connection.isSecure() ? 443 : 80;
                                }
                                url = new URL(protocol,connection.getHost(),port,location.getValue());                                
                            } else if(!isStrictMode() && location.getValue().indexOf("://") < 0) {
                                /*
                                 * Location doesn't start with / but it doesn't contain a protocol.
                                 * Per RFC 2616, that's an error.  In non-strict mode we'll try
                                 * to build a URL relative to the current path.
                                 */
                                String protocol = connection.isSecure() ? "https" : "http";
                                int port = connection.getPort();
                                if(-1 == port) {
                                    port = connection.isSecure() ? 443 : 80;
                                }
                                if (log.isDebugEnabled()) {
                                    log.debug("building current URL as " +
                                        "protocol=" + protocol + 
                                        ", host=" + connection.getHost() +
                                        ", port=" + port +
                                        ", port=" + getPath()
                                        );
                                }
                                URL currentUrl = new URL(protocol,connection.getHost(),port,getPath());
                                url = new URL(currentUrl, location.getValue());
                            } else {
                                if (log.isDebugEnabled()) {
                                    log.debug("building url from :" + location.getValue() +
                                        ", strict = " + isStrictMode());
                                }
                                url = new URL(location.getValue());
                            }                            
                        } catch(MalformedURLException e) {
                            log.error("Exception while parsing location header \"" + location + "\"",e);
                            throw new HttpException(e.toString());
                        }
                        if ("http".equalsIgnoreCase(url.getProtocol())) {
                            if (connection.isSecure()) {
                                log.info("Server is attempting to redirect an HTTPS request to an HTTP one.");
                                throw new HttpException("Server is attempting to redirect an HTTPS request to an HTTP one.");
                            }
                        } else if ("https".equalsIgnoreCase(url.getProtocol())) {
                            if (!connection.isSecure()) {
                                log.info("Server is attempting to convert an HTTP request to an HTTP one, which is currently not supported. Returning " + statusCode + ".");
                                break;
                            }
                        }
                        if (!connection.getHost().equalsIgnoreCase(url.getHost())) {
                            log.info("Server is attempting to redirect a different host, which is currently not supported. Returning " + statusCode + ".");
                            break;
                        }
                        if (url.getPort() == -1) {
                            if (connection.isSecure()) {
                                if (connection.getPort() != 443) {
                                    log.info("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                                    break;
                                }
                            } else {
                                if (connection.getPort() != 80) {
                                    log.info("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                                    break;
                                }
                            }
                        } else if (connection.getPort() != url.getPort()) {
                            log.info("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                            break;
                        }
                        String absolutePath = URIUtil.getPath(url.toString());
                        String qs = URIUtil.getQueryString(url.toString());

                        // if we haven't already, let's try it again with the new path
                        if (visited.contains(connection.getHost() + ":" + connection.getPort() + "|" + HttpMethodBase.generateRequestLine(connection, getName(),absolutePath,qs,(http11 ? "HTTP/1.1" : "HTTP/1.0")))) {
                            throw new HttpException("Redirect going into a loop, visited \"" + absolutePath + "\" already.");
                        } else {
                            if (log.isDebugEnabled()) {
                                log.debug("Changing path from \"" + getPath() + "\" to \"" + absolutePath + "\" in response to " + statusCode + " response.");
                                log.debug("Changing query string from \"" + getQueryString() + "\" to \"" + qs + "\" in response to " + statusCode + " response.");
                            }
                            setPath(URIUtil.decode(absolutePath));
                            setQueryString(qs);
                            continue;
                        }
                    } else {
                        // got a redirect response, but no location header
                        if (log.isInfoEnabled()) {
                            log.info("HttpMethodBase.execute(): Received " + statusCode + " response, but no \"Location\" header. Returning " + statusCode + ".");
                        }
                        break;
                    }
                } else {
                    // got a redirect response,
                    // but followRedirects is false
                    log.info("HttpMethodBase.execute(): Received " + statusCode + " response, but followRedirects is false. Returning " + statusCode + ".");
                    break;
                }
            } else {
                // neither an UNAUTHORIZED nor a redirect response
                // so exit
                break;
            }
        }

        return statusCode;
    }

    // ------------------------------------------------------ Protected Methods

    /**
     * <p>Writes my request to the given {@link HttpConnection}.</p>
     * <p>The request is written according to the following logic:</p>
     * <ol>
     * <li>
     *   {@link #writeRequestLine writeRequestLine(HttpState, HttpConnection)}
     *   is invoked to write the request line.
     * </li>
     * <li>
     *   {@link #writeRequestHeaders writeRequestHeaders(HttpState, HttpConnection)}
     *   is invoked to write the associated headers.</li>
     * <li>
     *   <tt>\r\n</tt> is sent to close the head part of the request.
     * </li>
     * <li>
     *  {@link #writeRequestBody writeRequestBody(HttpState, HttpConnection)}
     *  is invoked to write the body part of the request.
     * </li>
     * </ol>
     * <p>Subclasses may want to override one or more of the above methods to
     * to customize the processing. (Or they may choose to override this method
     * if dramatically different processing is required.)</p>
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to write the request to
     */
    protected void writeRequest(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.writeRequest(HttpState, HttpConnection)");
        writeRequestLine(state,conn);
        writeRequestHeaders(state,conn);
        conn.writeLine(); // close head
        bodySent = writeRequestBody(state,conn);
    }


    /**
     * Writes the "request line" to the given {@link HttpConnection}.
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #generateRequestLine
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to write to
     */
    protected void writeRequestLine(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.writeRequestLine(HttpState, HttpConnection)");
        String requestLine = HttpMethodBase.generateRequestLine(conn, getName(),
            getPath(),getQueryString(),(http11 ? "HTTP/1.1" : "HTTP/1.0"));
        conn.print(requestLine);
    }

    /**
     * Writes the request headers to the given {@link HttpConnection}.
     * <p>
     * This implementation invokes
     * {@link #addRequestHeaders addRequestHeaders(HttpState,HttpConnection)},
     * and then writes each header to the request stream.
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #addRequestHeaders
     * @see #getRequestHeaders
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to write to
     */
    protected void writeRequestHeaders(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.writeRequestHeaders(HttpState,HttpConnection)");
        addRequestHeaders(state,conn);
        Iterator it = requestHeaders.values().iterator();
        while(it.hasNext()) {
            conn.print(((Header)it.next()).toExternalForm());
        }
    }

    /**
     * Populates the request headers map to
     * with additional {@link Header headers} to be
     * submitted to the given {@link HttpConnection}.
     * <p>
     * This implementation adds <tt>User-Agent</tt>,
     * <tt>Host</tt>, <tt>Cookie</tt>, <tt>Content-Length</tt>,
     * <tt>Transfer-Encoding</tt>, and <tt>Authorization</tt>
     * headers, when appropriate.
     * <p>
     * Subclasses may want to override this method to
     * to add additional headers, and may choose to
     * invoke this implementation (via <tt>super</tt>)
     * to add the "standard" headers.
     *
     * @see #writeRequestHeaders
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} the headers will eventually be written to
     */
    protected void addRequestHeaders(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addRequestHeaders(HttpState, HttpConnection)");

        addUserAgentRequestHeader(state,conn);
        addHostRequestHeader(state,conn);
        addCookieRequestHeader(state,conn);
        addAuthorizationRequestHeader(state,conn);
        addProxyAuthorizationRequestHeader(state, conn);
        addContentLengthRequestHeader(state,conn);
    }

    /**
     * Adds a default <tt>User-Agent</tt> request header,
     * as long as no <tt>User-Agent</tt> request header
     * already exists.
     */
    protected void addUserAgentRequestHeader(HttpState state, 
    HttpConnection conn) throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addUserAgentRequestHeaders(HttpState, HttpConnection)");

        if (!requestHeaders.containsKey("user-agent")) {
            setRequestHeader(HttpMethodBase.USER_AGENT);
        }
    }

    /**
     * Adds a <tt>Host</tt> request header,
     * as long as no <tt>Host</tt> request header
     * already exists.
     */
    protected void addHostRequestHeader(HttpState state, HttpConnection conn) 
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addUserAgentRequestHeaders(HttpState, HttpConnection)");
        // Per 19.6.1.1 of RFC 2616, it is legal for HTTP/1.0 based 
        // applications to send the Host request-header.
        // TODO: Add the ability to disable the sending of this header for HTTP/1.0 requests.

        String host = conn.getHost();
        int port = conn.getPort();

        if (requestHeaders.containsKey("host")){
            log.debug("Request to add Host header ignored: header already added");
            return;
        }
        
        if (isIpAddress(host)) {
            log.debug("Request to add Host header ignored: host is an ipaddress");
            return;
        }

        log.debug("Adding Host request header");
        //appends the port only if not using the default port for the protocol
        if(conn.isSecure()) {
            setRequestHeader("Host", (port==443) ? host : host+':'+port);
        } else {
            setRequestHeader("Host", (port==80) ? host : host+':'+port);
        }    
    }       

    /**
     * Adds a <tt>Cookie</tt> request containing the matching {@link Cookie}s.
     */
    protected void addCookieRequestHeader(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addCookieRequestHeaders(HttpState, HttpConnection)");

        Header cookieHeader = Cookie.createCookieHeader(conn.getHost(), 
            conn.getPort(), getPath(), conn.isSecure(), new Date(), 
            state.getCookies());
        if (null != cookieHeader) {
            setRequestHeader(cookieHeader);
        }
    }

    /**
     * Adds an <tt>Authorization</tt> request if needed,
     * as long as no <tt>Authorization</tt> request header
     * already exists.
     */
    protected void addAuthorizationRequestHeader(HttpState state, 
    HttpConnection conn) throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addAuthorizationRequestHeader(HttpState, HttpConnection)");

        // add authorization header, if needed
        if (!requestHeaders.containsKey(Authenticator.WWW_AUTH_RESP.toLowerCase())) {
            Header wwwAuthenticateHeader = (Header)(responseHeaders.get(Authenticator.WWW_AUTH.toLowerCase()));
            if (null != wwwAuthenticateHeader) {
                try {
                    Authenticator.authenticate(this,state);
                } catch(HttpException e) {
                    // ignored
                }
            }
        }
    }

    /**
     * Adds a <tt>Proxy-Authorization</tt> request if needed,
     * as long as no <tt>Proxy-Authorization</tt> request header
     * already exists.
     */
    protected void addProxyAuthorizationRequestHeader(HttpState state, 
    HttpConnection conn) throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addProxyAuthorizationRequestHeader(HttpState, HttpConnection)");

        // add proxy authorization header, if needed
        if (!requestHeaders.containsKey(Authenticator.PROXY_AUTH_RESP.toLowerCase())) {
            Header wwwAuthenticateHeader = (Header)(responseHeaders.get(Authenticator.PROXY_AUTH.toLowerCase()));
            if (null != wwwAuthenticateHeader) {
                try {
                    Authenticator.authenticateProxy(this,state);
                } catch(HttpException e) {
                    // ignored
                }
            }
        }
    }

    /**
     * Adds a <tt>Content-Length</tt> or
     * <tt>Transer-Encoding: Chunked</tt> request header,
     * as long as no <tt>Content-Length</tt> request header
     * already exists.
     */
    protected void addContentLengthRequestHeader(HttpState state, 
    HttpConnection conn) throws IOException, HttpException {
        log.trace("enter HttpMethodBase.addProxyAuthorizationRequestHeader(HttpState, HttpConnection)");

        // add content length or chunking
        int len = getRequestContentLength();
        if (!requestHeaders.containsKey("content-length")) {
            if (0 < len) {
                setRequestHeader("Content-Length",String.valueOf(len));
            } else if (http11 && (len < 0)) {
                setRequestHeader("Transfer-Encoding","chunked");
            }
        }
    }

    /**
     * Return the length (in bytes) of
     * my request body, suitable for use in
     * a <tt>Content-Length</tt> header.
     * <p>
     * Return <tt>-1</tt> when the content-length
     * is unknown.
     * <p>
     * This implementation returns <tt>0</tt>,
     * indicating that the request has no
     * body.
     * @return <tt>0</tt>, indicating that the request has no body.
     */
    protected int getRequestContentLength() {
        return 0;
    }

    /**
     * Write the request body to the given {@link HttpConnection}
     * <p>
     * If an expectation is required, this method should
     * ensure that it has been sent by checking the
     * {@link #getStatusCode status code}.
     * <p>
     * This method should return <tt>true</tt>
     * if the request body was actually sent (or is empty),
     * or <tt>false</tt> if it could not be sent for
     * some reason (for example, expectation required but
     * not present).
     * <p>
     * This implementation writes nothing and returns <tt>true</tt>.
     * @return <tt>true</tt>
     */
    protected boolean writeRequestBody(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        return true;
    }

    /**
     * Reads the response from the given {@link HttpConnection}.
     * <p>
     * The response is written according to the following logic:
     * <ol>
     * <li>
     *   {@link #readStatusLine readStatusLine(HttpState,HttpConnection)}
     *   is invoked to read the request line.
     * </li>
     * <li>
     *   {@link #processStatusLine processStatusLine(HttpState,HttpConnection)}
     *   is invoked, allowing the method to respond to the status line if desired.
     * </li>
     * <li>
     *   {@link #readResponseHeaders readResponseHeaders(HttpState,HttpConnection}
     *   is invoked to read the associated headers.
     * </li>
     * <li>
     *   {@link #processResponseHeaders processResponseHeaders(HttpState,HttpConnection}
     *   is invoked, allowing the method to respond to the headers if desired.
     * </li>
     * <li>
     *   {@link #readResponseBody readResponseBody(HttpState,HttpConnection)}
     *   is invoked to read the associated body (if any).
     * </li>
     * <li>
     *   {@link #processResponseBody processResponseBody(HttpState,HttpConnection}
     *   is invoked, allowing the method to respond to the body if desired.
     * </li>
     * </ol>
     * Subclasses may want to override one or more of the above methods to
     * to customize the processing. (Or they may choose to override this method
     * if dramatically different processing is required.)
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void readResponse(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.readResponse(HttpState, HttpConnection)");
        readStatusLine(state,conn);
        processStatusLine(state,conn);
        readResponseHeaders(state,conn);
        processResponseHeaders(state,conn);
        readResponseBody(state,conn);
        processResponseBody(state,conn);
    }

    /**
     * Read the status line from the given {@link HttpConnection},
     * setting my {@link #getStatusCode status code} and
     * {@link #getStatusText status text}.
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #readResponse
     * @see #processStatusLine
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void readStatusLine(HttpState state, HttpConnection conn) 
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.readStatusLine(HttpState, HttpConnection)");

        statusCode = -1;
        statusText = null;

        String statusLine = conn.readLine();

        while(statusLine != null && !statusLine.startsWith("HTTP/")) {
            statusLine = conn.readLine();
        }
        if (statusLine == null) {
            // A null statusLine means the connection was lost before we got a response.  Try again.
            throw new HttpRecoverableException("Error in parsing the status line from the response: unable to find line starting with \"HTTP/\"");
        }

        if ((!statusLine.startsWith("HTTP/1.1") &&
            !statusLine.startsWith("HTTP/1.0"))) {
            throw new HttpException("Unrecognized server protocol :" + statusLine);
        }

        http11 = statusLine.startsWith("HTTP/1.1");

        int at = statusLine.indexOf(" ");
        if (at < 0) {
            throw new HttpException("Unable to parse the status line: " + statusLine);
        }

        int to = statusLine.indexOf(" ", at + 1);
        if (to < 0) {
            to = statusLine.length();
        }

        try {
            statusCode = Integer.parseInt(statusLine.substring(at + 1, to));
        } catch (NumberFormatException e) {
            throw new HttpException("Unable to parse status code from status line: " + statusLine);
        }

        try {
            if (to < statusLine.length()) {
                statusText = statusLine.substring(to + 1);
            }
        } catch (StringIndexOutOfBoundsException e) {
            throw new HttpException("Status text not specified: " + statusLine);
        }
    }

    /**
     * When this method is invoked, the {@link #getStatusCode status code}
     * and {@link #getStatusText status text} values will have been set (in other
     * words, {@link #readStatusLine readStatusLine(HttpState,HttpConnection} will
     * have been invoked).
     * <p>
     * Subclasses may want to override this method to respond to these value.
     * This implementation does nothing.
     *
     * @see #readResponse
     * @see #readStatusLine
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void processStatusLine(HttpState state, HttpConnection conn) {
    }

    /**
     * Read response headers from the given {@link HttpConnection},
     * populating the response headers map.
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #readResponse
     * @see #processResponseHeaders
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void readResponseHeaders(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        // "It must be possible to combine the multiple header fields into
        // one "field-name: field-value" pair, without changing the
        // semantics of the message, by appending each subsequent field-value
        // to the first, each separated by a comma."
        //   - HTTP/1.0 (4.3)

        log.trace("enter HttpMethodBase.readResponseHeaders(HttpState,HttpConnection)");

        responseHeaders.clear();

        String name = null;
        String value = null;
        for(;;) {
            String line = conn.readLine();
            if ((line == null) || (line.length() < 1)) {
                break;
            }

            // Parse the header name and value
            // Check for folded headers first
            // Detect LWS-char see HTTP/1.0 or HTTP/1.1 Section 2.2
            // discussion on folded headers

             boolean isFolded = false;
             if ( line.charAt(0) == ' ' || line.charAt(0) == '\t' )
             {
                 // we have continuation folded header
                 // so append value
                 isFolded = true;
                 value = line.substring(1).trim();
             }
             else
             {
                 // Otherwise we should have normal HTTP header line
            // Parse the header name and value
            int colon = line.indexOf(":");
            if (colon < 0) {
                throw new HttpException("Unable to parse header: " + line);
            }
                name = line.substring(0, colon).trim();
                value = line.substring(colon + 1).trim();
            }
            String match = name.toLowerCase();
            Header header = (Header)(responseHeaders.get(match));
            if (null == header) {
                header = new Header(name, value);
            } else {
                String oldvalue =  header.getValue();
                if (null != oldvalue) {
                    if ( isFolded ) {
                        // LWS becomes space plus extended value
                        header = new Header(name,oldvalue + " " + value);
                    }
                    else {
                        // Append additional header value
                    header = new Header(name,oldvalue + ", " + value);
                    }
                } else {
                    header = new Header(name,value);
                }
            }
            responseHeaders.put(match, header);
        }
    }

    /**
     * When this method is invoked, the response headers
     * map will have been populated with the response headers
     * (in other words,
     * {@link #readResponseHeaders readResponseHeaders(HttpState,HttpConnection)}
     * will have been invoked).
     * <p>
     * This implementation will handle the <tt>Set-Cookie</tt>
     * and <tt>Set-Cookie2</tt> headers, if any, adding the
     * relevant cookies to the given {@link HttpState}.
     * <p>
     * Subclasses may want to override this method to
     * specially process additional headers, and/or
     * invoke this method (via <tt>super</tt>) to process
     * the <tt>Set-Cookie</tt> and <tt>Set-Cookie2</tt> headers.
     *
     * @see #readResponse
     * @see #readResponseHeaders
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void processResponseHeaders(HttpState state, HttpConnection conn) 
    {
        log.trace("enter HttpMethodBase.processResponseHeaders(HttpState, HttpConnection)");
        // add cookies, if any
        // should we set cookies?
        Header setCookieHeader = getResponseHeader("set-cookie2");
        if (null == setCookieHeader) { //ignore old-style if new is supported
            setCookieHeader = getResponseHeader("set-cookie");
        }

        if (setCookieHeader != null) {
            try {
                Cookie[] cookies = Cookie.parse(conn.getHost(), conn.getPort(), getPath(), conn.isSecure(), setCookieHeader);
                state.addCookies(cookies);
            } catch (Exception e) {
                // FIXME: Shouldn't be catching exception!
                log.error("Exception processing response headers", e);
            }
        }
    }


    /**
     * Read the response body from the given {@link HttpConnection}.
     * <p>
     * The current implementation simply consumes the expected
     * response body (according to the values of the
     * <tt>Content-Length</tt> and <tt>Transfer-Encoding</tt>
     * headers, if any).
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #readResponse
     * @see #processResponseBody
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void readResponseBody(HttpState state, HttpConnection conn)
    throws IOException, HttpException {
        log.trace("enter HttpMethodBase.readResponseBody(HttpState, HttpConnection)");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        readResponseBody(state, conn, out);

        out.close();
        responseBody = out.toByteArray();
    }

    /**
     * Read the response body from the given {@link HttpConnection}.
     * <p>
     * The current implementation simply consumes the expected
     * response body (according to the values of the
     * <tt>Content-Length</tt> and <tt>Transfer-Encoding</tt>
     * headers, if any).
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #readResponse
     * @see #processResponseBody
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     * @param out OutputStream to write the response body to
     */
    protected void readResponseBody(HttpState state, HttpConnection conn, 
    OutputStream out) throws IOException {
        log.trace("enter HttpMethodBase.readResponseBody(HttpState, HttpConnection)");

        responseBody = null;
        int expectedLength = 0;
        int foundLength = 0;
        {
            Header lengthHeader = getResponseHeader("Content-Length");
            Header transferEncodingHeader = getResponseHeader("Transfer-Encoding");
            if (null != lengthHeader) {
                try {
                    expectedLength = Integer.parseInt(lengthHeader.getValue());
                } catch(NumberFormatException e) {
                    // ignored
                }
            } else if (null != transferEncodingHeader) {
                if ("chunked".equalsIgnoreCase(transferEncodingHeader.getValue())) {
                    expectedLength = -1;
                }
            } else if(canResponseHaveBody(statusCode) && !getName().equals(ConnectMethod.NAME)){
                /*
                 * According to the specification, a response with neither Content-Length
                 * nor Transfer-Encoding indicates that the response has no body.  In
                 * the real world, this usually means that the server just didn't know
                 * the content-length when it sent the response.  FIXME:  Should we do
                 * this only in non-strict mode?
                 * If we do this we will hang forever waiting for a body!
                 */
                expectedLength = -1;
            }
        }
        InputStream is = conn.getResponseInputStream(this);
        byte[] buffer = new byte[4096];
        int nb = 0;
        while(expectedLength == -1 || foundLength < expectedLength) {
            nb = is.read(buffer);
            if (nb == -1) {
                break;
            }
            if (out == null) {
                throw new IOException("Unable to buffer data");
            }
            if (wireLog.isDebugEnabled()) {
                wireLog.debug("<< \"" + new String(buffer, 0, nb) + "\"");
            }
            out.write(buffer, 0, nb);
            foundLength += nb;
            if (expectedLength > -1) {
                if (foundLength == expectedLength) {
                    break;
                } else if (foundLength > expectedLength) {
                    log.warn("HttpMethodBase.readResponseBody(): expected length (" + expectedLength + ") exceeded.  Found " + foundLength + " bytes.");
                    break;
                }
            }
        }
    }

    /**
     * When this method is invoked,
     * {@link #readResponseBody readResponseBody(HttpState,HttpConnection)}
     * will have been invoked.
     * <p>
     * This implementation does nothing.
     * <p>
     * Subclasses may want to override this method.
     *
     * @see #readResponse
     * @see #readResponseBody
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void processResponseBody(HttpState state, HttpConnection conn) {
    }

    /**
     * Recycle this method so that it can be used again.
     * All of my instances variables will be reset
     * once this method has been called.
     */
    public void recycle() {
        log.trace("enter HttpMethodBase.recycle()");

        path = null;
        followRedirects = false;
        queryString = null;
        requestHeaders.clear();
        responseHeaders.clear();
        statusCode = -1;
        statusText = null;
        used = false;
        http11 = true;
        bodySent = false;
        responseBody = null;
    }

    // ---------------------------------------------- Protected Utility Methods

    /**
     * Return <tt>true</tt> if I should use the HTTP/1.1 protocol.
     * @internal
     */
    public boolean isHttp11() {
        return http11;
    }

    /**
     * Set whether or not I should use the HTTP/1.1 protocol.
     * @internal
     */
    public void setHttp11(boolean http11) {
        this.http11 = http11;
    }

    /**
     * Throws an {@link IllegalStateException} if
     * used by not recycled.
     */
    protected void checkNotUsed() {
        if (used) {
            throw new IllegalStateException("Already used.");
        }
    }

    /**
     * Throws an {@link IllegalStateException} if
     * not used since last recycle.
     */
    protected void checkUsed() {
        if (!used) {
            throw new IllegalStateException("Not Used.");
        }
    }

    // ------------------------------------------------- Static Utility Methods

    /**
     * Generate an HTTP/S request line according to
     * the specified attributes.
     */
    protected static String generateRequestLine(HttpConnection connection,
    String name, String reqPath, String qString, String protocol) {
        log.trace("enter HttpMethodBase.generateRequestLine(HttpConnection, String, String, String, String)");

        StringBuffer buf = new StringBuffer();
        buf.append(null == reqPath ? "/" : URIUtil.encode(reqPath,URIUtil.pathSafe()));
        if (null != qString) {
            if (qString.indexOf("?") < 0) {
                buf.append("?");
            }
            buf.append(qString);
        }

        if (!connection.isProxied() || connection.isTransparent()) {
            return (name + " " + buf.toString() + " " + protocol + "\r\n");
        } else {
            if (connection.isSecure()) {
                return (name +
                       " https://" +
                       connection.getHost() +
                       ((443 == connection.getPort() || -1 == connection.getPort()) ? "" : (":" + connection.getPort()) ) +
                       buf.toString() +
                       " " +
                       protocol +
                       "\r\n");
            } else {
                return (name +
                       " http://" +
                       connection.getHost() +
                       ((80 == connection.getPort() || -1 == connection.getPort()) ? "" : (":" + connection.getPort()) ) +
                       buf.toString() +
                       " " +
                       protocol +
                       "\r\n");
            }
        }
    }

    /**
     * Per RFC 2616 section 4.3, some response can never contain
     * a message body.
     *
     * @param status - the HTTP status code
     * @return true if the message may contain a body, false if it can not contain a message body
     */
    private static boolean canResponseHaveBody(int status) {
        log.trace("enter HttpMethodBase.canResponseHaveBody(int)");

        boolean result = true;

        if((status >= 100 && status <= 199) ||    // 1XX
           status == 204 ||                       // NO CONTENT
           status == 304){                        // NOT MODIFIED
            result = false;
        }

        return result;
    }

    /**
     * Determines if the provided value is a valid IPv4
     * internet address.  
     * @param value - value to check
     * @return boolean - true if value is valid, otherwise false
     *       
     */
    private static boolean isIpAddress(String value) {
        log.trace("enter HttpMethodBase.isIpAddress(String)");

        value = value.trim();

        // prevent input values of 127.0.0.1. or .127.0.0.1, etc.
        if (value.startsWith(".") || value.endsWith(".")) {
            return false;
        }

        StringTokenizer tokenizer = new StringTokenizer(value, ".");
        if (tokenizer.countTokens() == 4) {
            while (tokenizer.hasMoreTokens()) {
                try {
                    int i = Integer.parseInt(tokenizer.nextToken());
                    if (i < 0 || i > 255) {
                        // parsed section of address is not in the proper range
                        return false;
                    }
                } catch (NumberFormatException nfe) {
                    return false;
                }
            }
        } else {
            // wrong number of tokens
            return false;
        }
        return true;
    }

    // ----------------------------------------------------- Instance Variables
    /** My request path. */
    private String path = null;
    /** Whether or not I should automatically follow redirects. */
    private boolean followRedirects = false;
    /** My query string, if any. */
    private String queryString = null;
    /** My request headers, if any. */
    private HashMap requestHeaders = new HashMap();
    /** My response headers, if any. */
    private HashMap responseHeaders = new HashMap();
    /** My response status code, if any. */
    private int statusCode = -1;
    /** My response status text, if any. */
    private String statusText = null;
    /** Whether or not I have been executed. */
    private boolean used = false;
    /** Whether or not I should use the HTTP/1.1 protocol. */
    private boolean http11 = true;
    /** Whether or not the request body has been sent. */
    private boolean bodySent = false;
    /** The response body, assuming it has not be intercepted by a sub-class. */
    private byte[] responseBody = null;
    /** The maximum number of attempts to attempt recovery from an HttpRecoverableException. */
    private int maxRetries = 3;
    /** True if we're in strict mode. */
    private boolean strictMode = true;
    /** number of times a request has attempted recoverable execution */
    private int retryCount;
    // -------------------------------------------------------------- Constants

    /** Log object for this class. */
    private static final Log log = LogFactory.getLog(HttpMethod.class);

    /** Log for any wire messages. */
    private static final Log wireLog = LogFactory.getLog("httpclient.wire");

    /** <tt>User-Agent: Jakarta HTTP Client/1.0</tt> header. */
    protected static final Header USER_AGENT;

    static {
        String agent = System.getProperties().getProperty(
                "httpclient.useragent", "Jakarta HTTP Client/2.0M1");
        USER_AGENT = new Header("User-Agent", agent);
    }

}

