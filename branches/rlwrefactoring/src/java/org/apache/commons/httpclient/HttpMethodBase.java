/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethodBase.java,v 1.10.2.15 2001/08/14 23:06:17 rwaldhoff Exp $
 * $Revision: 1.10.2.15 $
 * $Date: 2001/08/14 23:06:17 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.net.URLEncoder;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.net.URL;
import java.net.MalformedURLException;

import org.apache.commons.httpclient.log.*;

/**
 * An abstract base implementation of {@link HttpMethod}.
 * <p>
 * At minimum, subclasses will need to override
 * <ul><dl>
 *  <dt>{@link #getName}</dt>
 *  <dd>to return the approriate name for this method</dd>
 * </dl></ul>
 * When a method's request may contain a body,
 * subclasses will typically want to override:
 * <ul><dl>
 *  <dt>{@link #getRequestContentLength}</dt>
 *  <dd>to indicate the length (in bytes) of that body</dd>
 *  <dt>{@link #writeRequestBody}</dt>
 *  <dd>to write the body</dd>
 * </dl></ul>
 * When a method's response may contain a body,
 * subclasses may want to override:
 * <ul><dl>
 *  <dt>{@link #readResponseBody}</dt>
 *  <dd>to do something useful with the returned data</dd>
 * </dl></ul>
 * When a method requires additional request headers,
 * subclasses will typically want to override:
 * <ul><dl>
 *  <dt>{@link #generateRequestHeaders}</dt>
 *  <dd>to write those headers</dd>
 * </dl></ul>
 * When a method expects specific response headers,
 * subclasses may want to override:
 * <ul><dl>
 *  <dt>{@link #processResponseHeaders}</dt>
 *  <dd>to handle those headers</dd>
 * </dl></ul>
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rodney Waldhoff
 * @version $Id: HttpMethodBase.java,v 1.10.2.15 2001/08/14 23:06:17 rwaldhoff Exp $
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
     * Set debug level.
     * @see org.apache.commons.httpclient.log
     */
    public void setDebug(int debug) {
        log.setLevel(debug);
    }

    /**
     * Get debug level.
     * @see org.apache.commons.httpclient.log
     */
    public int getDebug() {
        return log.getLevel();
    }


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
     * @return the path to request
     */
    public String getPath() {
        return this.path;
    }

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * @param headerName the header's name
     * @param headerValue the header's value
     */
    public void setRequestHeader(String headerName, String headerValue) {
        Header header = new Header(headerName, headerValue);
        requestHeaders.put(headerName.toLowerCase(),header);
    }

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * @param header the header
     */
    public void setRequestHeader(Header header) {
        requestHeaders.put(header.getName().toLowerCase(),header);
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
     * @return the header
     */
    public void removeRequestHeader(String headerName) {
        requestHeaders.remove(headerName.toLowerCase());
    }

    /**
     * Whether or not I should automatically follow
     * HTTP redirects (status code 302, etc.)
     */
    public boolean followRedirects() {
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
     * Set the specified request (for GET requests, query string)
     * parameter, overwriting any previous value associated with the
     * given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void setParameter(String parameterName, String parameterValue) {
        parameters.put(parameterName,parameterValue);
    }

    /**
     * Set the specified request (for GET requests, query string)
     * parameter, NOT overwriting any previous value associated
     * with the given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void addParameter(String parameterName, String parameterValue) {
        Object old = parameters.put(parameterName,parameterValue);
        if(null != old) {
            List v = null;
            if(old instanceof String) {
                v = new ArrayList();
                v.add(old);
            } else if(old instanceof List) {
                v = (List)old;
            } else {
                throw new ClassCastException("Didn't expect to find " +
                                             old.getClass().getName() +
                                             " as parameter value for \"" +
                                             parameterName + "\"");
            }
            v.add(parameterValue);
            parameters.put(parameterName,v);
        }
    }

    /**
     * Remove all request parameters associated with
     * the given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     */
    public void removeParameter(String paramName) {
        parameters.remove(paramName);
    }

    /**
     * Remove a single instance of the specified name-value pair
     * from my request parameters
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void removeParameter(String paramName, String paramValue) {
        Object old = parameters.get(paramName);
        if(null != old) {
            if(paramValue.equals(old)) {
                parameters.remove(paramName);
            } else if(old instanceof List) {
                List list = (List)old;
                if(list.remove(paramValue)) {
                    if(list.isEmpty()) {
                        parameters.remove(paramName);
                    } else if(list.size() == 1) {
                        parameters.put(paramName,list.get(0));
                    } else {
                        parameters.put(paramValue,list);
                    }
                }
            }
        }
    }

    /**
     * Set my query string.
     */
    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    /**
     * Get my query string.
     */
    public String getQueryString() {
        return queryString;
    }

    /**
     * Return an iterator over my headers.
     */
    public Iterator getRequestHeaders() {
        return requestHeaders.values().iterator();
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
     * Return the status text (or "reason phrase") associated with the latest response.
     */
    public String getStatusText() {
        return statusText;
    }

    /**
     * Return an interator over my response headers.
     */
    public Iterator getResponseHeaders() {
        return responseHeaders.entrySet().iterator();
    }

    /**
     * Return the specified response headers.
     */
    public Header getResponseHeader(String headerName) {
        return (Header)(responseHeaders.get(headerName.toLowerCase()));
    }

    /**
     * Return <tt>true</tt> if I have been {@link #execute executed}
     * but not recycled.
     */
    public boolean hasBeenUsed() {
       return used;
    }


    // --------------------------------------------------------- Action Methods


    /**
     * Execute this method.
     *
     * @param state state information to associate with this request
     * @param connection the {@link HttpConnection} to write to/read from
     * @param baseHeaders an intitial set of headers to use
     *
     * @throws IOException if an IO error occurs
     * @throws HttpException
     *
     * @return the integer status code if one was obtained, or <tt>-1</tt>
     */
    public int execute(State state, HttpConnection connection, Collection baseHeaders) throws HttpException, IOException {
        log.debug("HttpMethodBase.execute(State,HttpConnection,HashMap)");

        if(hasBeenUsed()) {
            throw new HttpException("Already used, but not recycled.");
        }
        // add baseHeaders, in case they're needed to make me valid
        if(null != baseHeaders) {
            addRequestHeaders(baseHeaders);
        }

        if(!validate()) {
            throw new HttpException("Not valid");
        }

        Set visited = new HashSet();
        Set realms = new HashSet();

        for(;;) {
            // for now, just track path and qstring
            visited.add(getPath() + (null == getQueryString() ? "" : getQueryString()));

            log.debug("HttpMethodBase.execute(): looping.");

            if(!connection.isOpen()) {
                log.debug("HttpMethodBase.execute(): opening connection.");
                connection.open();
            }

            writeRequest(state,connection);
            used = true;

            // need to close output?, but when?

            readResponse(state,connection);

            if(!http11) {
                log.debug("HttpMethodBase.execute(): closing connection since we're using HTTP/1.0");
                connection.close();
            } else {
                Header connectionHeader = getResponseHeader("connection");
                if(null != connectionHeader && "close".equalsIgnoreCase(connectionHeader.getValue())) {
                    log.debug("HttpMethodBase.execute(): closing connection since \"Connection: close\" header found.");
                    connection.close();
                }
            }

            if(HttpStatus.SC_CONTINUE == statusCode) {
                if(!bodySent) {
                    bodySent = writeRequestBody(state,connection);
                    readResponse(state,connection);
                } else {
                    log.warn("HttpMethodBase.execute(): received 100 response, but I've already sent the response.");
                    break;
                }
            }

            if(HttpStatus.SC_UNAUTHORIZED == statusCode) {
                Header wwwauth = getResponseHeader("WWW-Authenticate");
                if(null != wwwauth) {
                    String foo = getPath() + ":" + wwwauth.getValue();
                    if(realms.contains(foo)) {
                        if(log.isInfoEnabled()) {
                            log.info("Already tried to authenticate to \"" + wwwauth.getValue() + "\" but still receiving " + HttpStatus.SC_UNAUTHORIZED + ".");
                            break;
                        }
                    } else {
                        realms.add(foo);
                    }

                    if(null == Authenticator.challengeResponse(wwwauth.getValue(),state)) {
                        // won't be able to authenticate to this challenge
                        // without additional information
                        if(log.isDebugEnabled()) {
                            log.debug("HttpMethodBase.execute(): Server demands authentication credentials, but none are available, so aborting.");
                        }
                        return HttpStatus.SC_UNAUTHORIZED;
                    } else {
                        if(log.isDebugEnabled()) {
                            log.debug("HttpMethodBase.execute(): Server demands authentication credentials, will try again.");
                        }
                        // let's try it again, using the credentials
                        continue;
                    }
                }
            } else if(HttpStatus.SC_MOVED_TEMPORARILY == statusCode ||
               HttpStatus.SC_MOVED_PERMANENTLY == statusCode ||
               HttpStatus.SC_TEMPORARY_REDIRECT == statusCode) {
                if(followRedirects()) {
                    // Retrieve the location header
                    // NOTE : Redirects across servers are not
                    // supported yet (and perhaps will never be for
                    // security reasons)

                    //
                    // currently this doesn't support:
                    //  * redirects to a new host or port
                    //  * redirects from http to https or vice versa
                    //    unless the host and port stay the same, which
                    //    is unlikely
                    //
                    // I don't think it's too much of a security risk
                    // to allow cross server redirects.
                    // We may want to disable cross-domain redirects
                    // but I think it's pretty common to bounce
                    // a client from server to server
                    // e.g, from "http://mydomain.com/" to
                    // "http://www.mydomain.com/",
                    // or from "http://www.mydomain.com/"
                    // to "https://secure.mydomain.com/"
                    //

                    // XXX FIX ME XXX
                    // Should handle query-string changes as well!

                    Header location = getResponseHeader("location");
                    if(location != null) {
                        URL url = null;
                        try {
                            url = new URL(location.getValue());
                        } catch(MalformedURLException e) {
                            log.error("Exception while parsing location header \"" + location + "\"",e);
                            throw new HttpException(e.toString());
                        }
                        if("http".equalsIgnoreCase(url.getProtocol())) {
                            if(connection.isSecure()) {
                                log.warn("Server is attempting to redirect an HTTPS request to an HTTP one.");
                                throw new HttpException("Server is attempting to redirect an HTTPS request to an HTTP one.");
                            }
                        } else if("https".equalsIgnoreCase(url.getProtocol())) {
                            if(!connection.isSecure()) {
                                log.warn("Server is attempting to convert an HTTP request to an HTTP one, which is currently not supported. Returning " + statusCode + ".");
                                break;
                            }
                        }
                        if(!connection.getHost().equalsIgnoreCase(url.getHost())) {
                            log.warn("Server is attempting to redirect a different host, which is currently not supported. Returning " + statusCode + ".");
                            break;
                        }
                        if(url.getPort() == -1) {
                            if(connection.isSecure()) {
                                if(connection.getPort() != 443) {
                                    log.warn("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                                    break;
                                }
                            } else {
                                if(connection.getPort() != 80) {
                                    log.warn("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                                    break;
                                }
                            }
                        } else if(connection.getPort() != url.getPort()) {
                            log.warn("Server is attempting to redirect a different port, which is currently not supported. Returning " + statusCode + ".");
                            break;
                        }
                        String absolutePath = url.getPath();
                        if(null == absolutePath) {
                            absolutePath = "/";
                        }
                        String qs = url.getQuery();

                        // if we haven't already, let's try it again with the new path
                        if(visited.contains(absolutePath + (null == qs ? "" : qs))) {
                            throw new HttpException("Redirect going into a loop, visited \"" + absolutePath + "\" already.");
                        } else {
                            if(log.isDebugEnabled()) {
                                log.debug("Changing path from \"" + getPath() + "\" to \"" + absolutePath + "\" in response to " + statusCode + " response.");
                                log.debug("Changing query string from \"" + getQueryString() + "\" to \"" + qs + "\" in response to " + statusCode + " response.");
                            }
                            setPath(absolutePath);
                            setQueryString(qs);
                            continue;
                        }
                    } else {
                        // got a redirect response, but no location header
                        if(log.isInfoEnabled()) {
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
     * Writes my request to the given {@link HttpConnection}.
     * <p>
     * The request is written according to the following logic:
     * <ol>
     * <li>{@link #writeRequestLine} is invoked to write the request line.</li>
     * <li>{@link #writeRequestHeaders} is invoked to write the associated headers.</li>
     * <li><tt>\r\n</tt> is sent to close the head part of the request.</li>
     * <li>{@link #writeRequestBody} is invoked to write the body part of the request.</li>
     * </ol>
     * Subclasses may want to override one or more of the above methods to
     * to customize the processing. (Or they may choose to override this method
     * if dramatically different processing is required.)
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to write the request to
     */
    protected void writeRequest(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequest(State,HttpConnection)");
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
    protected void writeRequestLine(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequestLine(State,HttpConnection)");
        String requestLine = HttpMethodBase.generateRequestLine(conn, getName(),getPath(),queryString,parameters,(http11 ? "HTTP/1.1" : "HTTP/1.0"));
        conn.print(requestLine);
    }

    /**
     * Writes the request headers to the given {@link HttpConnection}.
     * <p>
     * This implementation invokes {@link #generateRequestHeaders},
     * and then writes each header to the request stream.
     * <p>
     * Subclasses may want to override this method to
     * to customize the processing.
     *
     * @see #generateRequestHeaders
     * @see #getRequestHeaders
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to write to
     */
    protected void writeRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequestHeaders(State,HttpConnection)");
        generateRequestHeaders(state,conn);
        Iterator it = getRequestHeaders();
        while(it.hasNext()) {
            conn.print(((Header)it.next()).toExternalForm());
        }
    }

    /**
     * Populates the {@link #requestHeaders} map to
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
    protected void generateRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {

        // add default user agent
        if (!requestHeaders.containsKey("user-agent")) {
            setRequestHeader(HttpClient.USER_AGENT);
        }

        // add host (should do this conditionally?, i.e., don't send to http/1.0?)
        if (!requestHeaders.containsKey("host")) {
            setRequestHeader("Host",conn.getHost());
        }

        // add cookies
        if (!requestHeaders.containsKey("cookie")) {
            Vector cookies = state.getCookies();
            if (cookies != null && cookies.size() > 0) {
                setRequestHeader(Cookie.createCookieHeader(conn.getHost(), getPath(), cookies));
            }
        }

        // add content length or chunking
        int len = getRequestContentLength();
        if(!requestHeaders.containsKey("content-length")) {
            if(-1 < len) {
                setRequestHeader("Content-Length",String.valueOf(len));
            } else if(http11 && len < 0) {
                // XXX should this be an "add" rather than a "set"?
                setRequestHeader("Transfer-Encoding","chunked");
            }
        }

        // add authorization header, if needed
        if(!requestHeaders.containsKey("authorization")) {
            Header wwwAuthenticateHeader = (Header)(responseHeaders.get("www-authenticate"));
            if(null != wwwAuthenticateHeader) {
                String challengeResponse = Authenticator.challengeResponse(wwwAuthenticateHeader.getValue(),state);
                if (challengeResponse != null) {
                    setRequestHeader("Authorization",challengeResponse);
                }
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
    protected boolean writeRequestBody(State state, HttpConnection conn) throws IOException, HttpException {
        return true;
    }

    /**
     * Reads the response from the given {@link HttpConnection}.
     * <p>
     * The response is written according to the following logic:
     * <ol>
     * <li>{@link #readStatusLine} is invoked to read the request line.</li>
     * <li>
     *   {@link #processStatusLine} is invoked, allowing the method
     *   to respond to the status line if desired.
     * </li>
     * <li>{@link #readResponseHeaders} is invoked to read the associated headers.</li>
     * <li>
     *   {@link #processStatusLine} is invoked, allowing the method
     *   to respond to the headers if desired.
     * </li>
     * <li>
     *   {@link #readResponseBody} is invoked to read the associated body (if any).
     * </li>
     * <li>
     *   {@link #processResponseBody} is invoked, allowing the method
     *   to respond to the body if desired.
     * </li>
     * </ol>
     * Subclasses may want to override one or more of the above methods to
     * to customize the processing. (Or they may choose to override this method
     * if dramatically different processing is required.)
     *
     * @param state the client state
     * @param conn the {@link HttpConnection} to read the response from
     */
    protected void readResponse(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readResponse(State,HttpConnection)");
        readStatusLine(state,conn);
        processStatusLine(state,conn);
        readResponseHeaders(state,conn);
        processResponseHeaders(state,conn);
        readResponseBody(state,conn);
        processResponseBody(state,conn);
    }

    /**
     * Read the status line from the given {@link HttpConnection},
     * setting {@link #statusCode} and {@link #statusText}.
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
    protected void readStatusLine(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readStatusLine(State,HttpConnection)");
        statusCode = -1;
        statusText = null;

        String statusLine = conn.readLine();

        while(statusLine != null && !statusLine.startsWith("HTTP/")) {
            statusLine = conn.readLine();
        }
        if(statusLine == null) {
            throw new HttpException("Error in parsing the status line from the response: null");
        }

        if((!statusLine.startsWith("HTTP/1.1") &&
            !statusLine.startsWith("HTTP/1.0"))) {
            throw new HttpException("Unrecognized server protocol :" + statusLine);
        }

        http11 = statusLine.startsWith("HTTP/1.1");

        int at = statusLine.indexOf(" ");
        if(at < 0) {
            throw new HttpException("Unable to parse the status line: " + statusLine);
        }

        int to = statusLine.indexOf(" ", at + 1);
        if(to < 0) {
            to = statusLine.length();
        }

        try {
            statusCode = Integer.parseInt(statusLine.substring(at + 1, to));
        } catch (NumberFormatException e) {
            throw new HttpException("Unable to parse status code from status line: " + statusLine);
        }

        try {
            if(to < statusLine.length()) {
                statusText = statusLine.substring(to + 1);
            }
        } catch (StringIndexOutOfBoundsException e) {
            throw new HttpException("Status text not specified: " + statusLine);
        }
    }

    /**
     * When this method is invoked, the {@link #statusCode}
     * and {@link #statusText} values will have been set (in other
     * words, {@link #readStatusLine} will have been invoked).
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
    protected void processStatusLine(State state, HttpConnection conn) {
    }

    /**
     * Read response headers from the given {@link HttpConnection},
     * populating the {@link #responseHeaders} map.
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
    protected void readResponseHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readResponseHeaders(State,HttpConnection)");
        responseHeaders.clear();

        for(;;) {
            String line = conn.readLine();
            if((line == null) || (line.length() < 1)) {
                break;
            }

            // Parse the header name and value
            int colon = line.indexOf(":");
            if (colon < 0) {
                throw new HttpException("Unable to parse header: " + line);
            }
            String name = line.substring(0, colon).trim();
            String match = name.toLowerCase();
            String value = line.substring(colon + 1).trim();
            Header header = new Header(name, value);
            responseHeaders.put(match, header);
        }
    }

    /**
     * When this method is invoked, the {@link #responseHeaders}
     * map will have been populated with the response headers
     * (in other words, {@link #readResponseHeaders} will have
     * been invoked).
     * <p>
     * This implementation will handle the <tt>Set-Cookie</tt>
     * and <tt>Set-Cookie2</tt> headers, if any, adding the
     * relevant cookies to the given {@link State}.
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
    protected void processResponseHeaders(State state, HttpConnection conn) {
        // add cookies, if any
        // should we set cookies?
        Header setCookieHeader = getResponseHeader("set-cookie2");
        if(null == setCookieHeader) { //ignore old-style if new is supported
            setCookieHeader = getResponseHeader("set-cookie");
        }

        if(setCookieHeader != null) {
            try {
                Cookie[] cookies = Cookie.parse(conn.getHost(), setCookieHeader);
                state.addCookies(cookies);
            } catch (Exception e) {
                log.error("processResponseHeaders(State,HttpConnection)",e);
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
    protected void readResponseBody(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readResponseBody(State,HttpConnection)");
        responseBody = null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int expectedLength = 0;
        int foundLength = 0;
        {
            Header lengthHeader = getResponseHeader("Content-Length");
            Header transferEncodingHeader = getResponseHeader("Transfer-Encoding");
            if(null != lengthHeader) {
                try {
                    expectedLength = Integer.parseInt(lengthHeader.getValue());
                } catch(NumberFormatException e) {
                    // ignored
                }
            } else if(null != transferEncodingHeader) {
                if("chunked".equalsIgnoreCase(transferEncodingHeader.getValue())) {
                    expectedLength = -1;
                }
            }
        }
        InputStream is = conn.getResponseInputStream(this);
        byte[] buffer = new byte[4096];
        int nb = 0;
        while(expectedLength == -1 || foundLength < expectedLength) {
            nb = is.read(buffer);
            if(nb == -1) {
                break;
            }
            if(out == null) {
                throw new IOException("Unable to buffer data");
            }
            if(wireLog.isInfoEnabled()) {
                wireLog.info("<< \"" + new String(buffer,0,nb) + "\"");
            }
            out.write(buffer, 0, nb);
            foundLength += nb;
            if(expectedLength > -1) {
                if(foundLength == expectedLength) {
                    break;
                } else if(foundLength > expectedLength) {
                    log.warn("HttpMethodBase.readResponseBody(): expected length (" + expectedLength + ") exceeded.  Found " + foundLength + " bytes.");
                    break;
                }
            }
        }
        out.close();
        responseBody = out.toByteArray();
    }

    /**
     * When this method is invoked, {@link #readResponseBody} will
     * have been invoked.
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
    protected void processResponseBody(State state, HttpConnection conn) {
    }

    /**
     * Recycle this method so that it can be used again.
     * All of my instances variables will be reset
     * once this method has been called.
     */
    public void recycle() {
        path = null;
        followRedirects = false;
        parameters.clear();
        queryString = null;
        requestHeaders.clear();
        responseHeaders.clear();
        statusCode = -1;
        statusText = "Not executed";
        used = false;
        http11 = true;
        bodySent = false;
        responseBody = null;
    }

    // ---------------------------------------------- Protected Utility Methods

    /**
     * Throws an {@link IllegalStateException} if
     * {@link #used}.
     */
    protected void checkNotUsed() {
        if(used) {
            throw new IllegalStateException("Already used.");
        }
    }

    /**
     * Throws an {@link IllegalStateException} if
     * not {@link #used}.
     */
    protected void checkUsed() {
        if(!used) {
            throw new IllegalStateException("Not Used.");
        }
    }

    /**
     * Add the specified {@link Collection} of
     * {@link Header}s to my set of request headers.
     */
    protected void addRequestHeaders(Collection headers) {
        Iterator iter = headers.iterator();
        while(iter.hasNext()) {
            setRequestHeader((Header)(iter.next()));
        }
    }


    // ------------------------------------------------- Static Utility Methods

    /**
     * Generate an HTTP/S request line according to
     * the specified attributes.
     */
    protected static String generateRequestLine(HttpConnection connection, String name, String path, String queryString, HashMap queryParams, String protocol) {
        boolean addedQmark = false;
        StringBuffer buf = new StringBuffer();
        buf.append(path);
        if(null != queryString) {
            if(queryString.indexOf("?") < 0) {
                buf.append("?");
            }
            buf.append(queryString);
            addedQmark = true;
        }

        if(null != queryParams) {
            Iterator it = queryParams.keySet().iterator();
            while(it.hasNext()) {
                if(!addedQmark) {
                    buf.append("?");
                    addedQmark = true;
                } else {
                    buf.append("&");
                }
                Object pname = it.next();
                Object pvalue = queryParams.get(pname);
                if(pvalue instanceof List) {
                    Iterator it2 = ((List)(pvalue)).iterator();
                    while(it2.hasNext()) {
                        buf.append(URLEncoder.encode(String.valueOf(pname)));
                        Object value2 = it2.next();
                        if(null != value2) {
                            buf.append("=");
                            buf.append(URLEncoder.encode(String.valueOf(value2)));
                        }
                        if(it2.hasNext()) {
                            buf.append("&");
                        }
                    }
                } else {
                    buf.append(URLEncoder.encode(String.valueOf(pname)));
                    if(null != pvalue) {
                        buf.append("=");
                        buf.append(URLEncoder.encode(String.valueOf(pvalue)));
                    }
                }
            }
        }
        if(!connection.isProxied()) {
            return (name + " " + buf.toString() + " " + protocol + "\r\n");
        } else {
            if(connection.isSecure()) {
                return (name + " https://" + connection.getHost() + ":" + connection.getPort() + buf.toString() + " " + protocol + "\r\n");
            } else {
                return (name + " http://" + connection.getHost() + ":" + connection.getPort() + buf.toString() + " " + protocol + "\r\n");
            }
        }
    }

    // ----------------------------------------------------- Instance Variables

    protected String path = null;
    protected boolean followRedirects = false;
    protected HashMap parameters = new HashMap();
    protected String queryString = null;
    protected HashMap requestHeaders = new HashMap();
    protected HashMap responseHeaders = new HashMap();
    protected int statusCode = -1;
    protected String statusText = null;
    protected boolean used = false;
    protected boolean http11 = true;
    protected boolean bodySent = false;
    protected byte[] responseBody = null;

}

