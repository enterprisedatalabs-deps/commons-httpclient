/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethodBase.java,v 1.10.2.5 2001/08/13 17:38:56 rwaldhoff Exp $
 * $Revision: 1.10.2.5 $
 * $Date: 2001/08/13 17:38:56 $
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
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.httpclient.log.*;

/**
 * An abstract base implementation of {@link HttpMethod}.
 * <p>
 * Subclasses will typcially want to override:
 * <dl>
 *  <dt>{@link #getName}</dt>
 *  <dd>to return the approriate name for this method</dd>
 *  <dt>{@link #getRequestContentLength}</dt>
 *  <dd>when the request has a body</dd>
 *  <dt>...</dt>
 * </dl>
 */
public abstract class HttpMethodBase implements HttpMethod {
    protected String path = null;
    protected boolean followRedirects = false;
    protected HashMap parameters = new HashMap();
    protected String queryString = null;
    protected HashMap requestHeaders = new HashMap();
    protected HashMap responseHeaders = new HashMap();
    protected int statusCode = -1;
    protected String statusText = "Not executed";
    protected boolean used = false;
    protected boolean http11 = true;
    protected boolean bodySent = false;

    public HttpMethodBase() {
    }

    public HttpMethodBase(String path) {
        setPath(path);
    }

    public abstract String getName();

    protected int getRequestContentLength() {
        return 0;
    }

    protected boolean needExpectation() {
        return false;
    }

    protected void writeRequestBody(State state, HttpConnection conn) throws IOException, HttpException {
        bodySent = true;
        return;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPath() {
        return this.path;
    }

    public void setRequestHeader(String headerName, String headerValue) {
        Header header = new Header(headerName, headerValue);
        requestHeaders.put(headerName.toLowerCase(),header);
    }

    public void setRequestHeader(Header header) {
        requestHeaders.put(header.getName().toLowerCase(),header);
    }

    public Header getRequestHeader(String headerName) {
        return (Header)(requestHeaders.get(headerName.toLowerCase()));
    }

    public void removeRequestHeader(String headerName) {
        requestHeaders.remove(headerName.toLowerCase());
    }

    public boolean followRedirects() {
        return this.followRedirects;
    }

    public void setFollowRedirects(boolean followRedirects) {
        this.followRedirects = followRedirects;
    }

    public void setParameter(String parameterName, String parameterValue) {
        parameters.put(parameterName,parameterValue);
    }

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

    public void removeParameter(String paramName) {
        parameters.remove(paramName);
    }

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

    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    public Iterator getRequestHeaders() {
        return requestHeaders.entrySet().iterator();
    }

    public boolean validate() {
        return true;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusText() {
        return statusText;
    }

    public Iterator getResponseHeaders() {
        return responseHeaders.entrySet().iterator();
    }

    public Header getResponseHeader(String headerName) {
        return (Header)(responseHeaders.get(headerName.toLowerCase()));
    }

    public boolean hasBeenUsed() {
       return used;
    }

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
        http11 = false;
        bodySent = false;
    }

    /**
     * @param state state information to associate with this request
     * @param request the stream to write the request to
     * @param response the stream to read the response from
     * @param baseHeaders an intitial set of headers to use
     */
    public int execute(State state, HttpConnection connection, HashMap baseHeaders) throws HttpException, IOException {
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

        int repeated = 0;
        while(repeated++ < 5) {
            // for now, just track path
            visited.add(getPath());

            log.debug("HttpMethodBase.execute(): looping " + repeated);
            if(!connection.isOpen()) {
                log.debug("HttpMethodBase.execute(): opening connection.");
                connection.open();
            }
            writeRequest(state,connection);
            used = true;

            // need to close output?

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

            if(statusCode < HttpStatus.SC_OK) {
                if(HttpStatus.SC_CONTINUE == statusCode) {
                    if(!bodySent) {
                        writeRequestBody(state,connection);
                    } else {
                        // error? 100 response, but I've already written the body
                        return statusCode;
                    }
                }
                // parse the second response
                readResponse(state,connection);
            }

            if(statusCode == HttpStatus.SC_OK) {
                return statusCode;
            }

            if(HttpStatus.SC_UNAUTHORIZED == statusCode) {
                Header wwwauth = getResponseHeader("WWW-Authenticate");
                if(null != wwwauth) {
                    String foo = getPath() + ":" + wwwauth.getValue();
                    if(realms.contains(foo)) {
                        if(log.isInfoEnabled()) {
                            log.info("Already tried to authenticate to \"" + wwwauth.getValue() + "\" but still receiving " + HttpStatus.SC_UNAUTHORIZED + ".");
                            return HttpStatus.SC_UNAUTHORIZED;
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

                    // XXX Should handle query-string changes as well!

                    Header location = getResponseHeader("location");
                    if(location != null) {
                        String absolutePath = location.getValue();
                        if(absolutePath.startsWith("http://")) {
                            if(connection.isSecure()) {
                                throw new HttpException("Server is attempting to redirect an HTTPS request to an HTTP one.");
                            }
                            absolutePath = absolutePath.substring(7);
                        } else if(absolutePath.startsWith("https://")) {
                            absolutePath = absolutePath.substring(8);
                        }
                        // skip over hostname/port
                        // (should actually confirm host/port are the same if that's the intention)
                        int slash = absolutePath.indexOf('/');
                        if (slash != -1) {
                            absolutePath = absolutePath.substring(slash);
                        }
                        if (absolutePath.equals("")) {
                            absolutePath = "/";
                        }
                        if(log.isDebugEnabled()) {
                            log.debug("Changing path from \"" + getPath() + "\" to \"" + absolutePath + "\" in response to " + statusCode + " response.");
                        }
                        // if we haven't already, let's try it again with the new path
                        if(visited.contains(absolutePath)) {
                            throw new HttpException("Redirect going into a loop, visited \"" + absolutePath + "\" already.");
                        } else {
                            setPath(absolutePath);
                            continue;
                        }
                    } else {
                        // got a redirect response, but no location header
                        if(log.isInfoEnabled()) {
                            log.info("HttpMethodBase.execute(): Received " + statusCode + " response, but no \"Location\" header. Returning " + statusCode + ".");
                        }
                        return statusCode;
                    }
                } else {
                    // got a redirect response,
                    // but followRedirects is false
                    return statusCode;
                }
            } else {
                return statusCode;
            }
        }

        return statusCode;
    }

    protected void writeRequest(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequest(State,HttpConnection)");
        writeRequestLine(state,conn);
        writeRequestHeaders(state,conn);
        conn.writeLine(); // close head
        if(!needExpectation()) {
            writeRequestBody(state,conn);
        }
    }

    protected void readResponse(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readResponse(State,HttpConnection)");
        readStatusLine(state,conn);
        processStatusLine(state,conn);
        readResponseHeaders(state,conn);
        processResponseHeaders(state,conn);
        readResponseBody(state,conn);
        processResponseBody(state,conn);
    }

    protected void processStatusLine(State state, HttpConnection conn) {
    }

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

    protected void processResponseBody(State state, HttpConnection conn) {
    }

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

    protected void readResponseBody(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.readResponseBody(State,HttpConnection)");

        OutputStream out = new ByteArrayOutputStream();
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
            if (nb == -1)
                break;
            if (out == null)
                throw new IOException("Unable to buffer data");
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
        //is.close();
    }

    protected void addRequestHeaders(HashMap headers) {
        Iterator iter = headers.keySet().iterator();
        while(iter.hasNext()) {
            Object name = iter.next();
            Object value = headers.get(name);
            Header h = null;
            if(value instanceof Header) {
                h = (Header)value;
            } else {
                h = new Header(String.valueOf(name),String.valueOf(value));
            }
            setRequestHeader(h);
        }
    }

    // override me if you'd like
    protected void writeRequestLine(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequestLine(State,HttpConnection)");
        String requestLine = HttpMethodBase.generateRequestLine(conn, getName(),getPath(),queryString,parameters,(http11 ? "HTTP/1.1" : "HTTP/1.0"));
        conn.print(requestLine);
    }

    // a util method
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

    // override me if you'd like
    protected void writeRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("HttpMethodBase.writeRequestHeaders(State,HttpConnection)");
        generateRequestHeaders(state,conn);
        Iterator it = requestHeaders.keySet().iterator();
        while(it.hasNext()) {
            Header header = (Header)(requestHeaders.get(it.next()));
            conn.print(header.toString());
        }
    }

    // use me if you'd like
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

        // Send expectation header
        if(!requestHeaders.containsKey("expect")) {
            if(needExpectation()) {
                setRequestHeader("Expect","100-continue");
            }
        }
    }

    protected void checkNotUsed() {
        if(used) {
            throw new IllegalStateException("Already used.");
        }
    }

    protected void checkUsed() {
        if(!used) {
            throw new IllegalStateException("Not Used.");
        }
    }

}
