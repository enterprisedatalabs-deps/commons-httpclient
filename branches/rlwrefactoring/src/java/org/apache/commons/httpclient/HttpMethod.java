/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethod.java,v 1.5.2.2 2001/08/13 15:54:31 rwaldhoff Exp $
 * $Revision: 1.5.2.2 $
 * $Date: 2001/08/13 15:54:31 $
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
import java.io.IOException;
import java.util.Iterator;
import java.util.HashMap;

import org.apache.commons.httpclient.log.*;

/**
 * A request to be applied to an {@link HttpConnection},
 * and a container for the associate response.
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rod Waldhoff
 */
public interface HttpMethod {

    public static final String PROTOCOL = "HTTP/1.1";
    public static final Log log = LogSource.getInstance("org.apache.commons.httpclient.HttpMethod");
    public static final Log wireLog = LogSource.getInstance("httpclient.wire");

    /**
     * Obtain name of this method, suitable for use in the "request line",
     * for example <tt>GET</tt> or <tt>POST</tt>.
     * @return the name of this method
     */
    public String getName();

    /**
     * Set the path part of my request.
     * @param path the path to request
     */
    public void setPath(String path);

    /**
     * Get the path part my request.
     * @return the path to request
     */
    public String getPath();

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * @param headerName the header's name
     * @param headerValue the header's value
     */
    public void setRequestHeader(String headerName, String headerValue);

    /**
     * Set the specified request header, overwriting any
     * previous value.
     * @param header the header
     */
    public void setRequestHeader(Header header);

    /**
     * Get the request header associated with the given name.
     * Note that header-name matching is case insensitive.
     * @param headerName the header name
     * @return the header
     */
    public Header getRequestHeader(String headerName);

    /**
     * Remove the request header associated with the given name.
     * Note that header-name matching is case insensitive.
     * @param headerName the header name
     * @return the header
     */
    public void removeRequestHeader(String headerName);

    /**
     * Whether or not I should automatically follow
     * HTTP redirects (status code 302, etc.)
     */
    public boolean followRedirects();

    /**
     * Set whether or not this method should automatically follow
     * HTTP redirects (status code 302, etc.)
     */
    public void setFollowRedirects(boolean followRedirects);

    /**
     * Set the specified request (query string) parameter,
     * overwriting any previous value associated with the
     * given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void setParameter(String parameterName, String parameterValue);

    /**
     * Set the specified request (query string) parameter,
     * NOT overwriting any previous value associated with
     * the given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void addParameter(String parameterName, String parameterValue);

    /**
     * Remove all request parameters associated with
     * the given <i>parameterName</i>.
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     */
    public void removeParameter(String parameterName);

    /**
     * Remove a single instance of the specified name-value pair
     * from my request parameters
     *
     * @param parameterName the name of the parameter, which MUST NOT
     *                      be <tt>null</tt>
     * @param parameterValue the name of the parameter, which MAY
     *                       be <tt>null</tt>
     */
    public void removeParameter(String parameterName, String parameterValue);

    /**
     * Set my query string.
     */
    public void setQueryString(String queryString);

    /**
     * Return an iterator over my headers.
     */
    public Iterator getRequestHeaders();

    /**
     * Confirm that I am ready to execute.
     */
    public boolean validate();

    /**
     * Execute this method.
     * @param state state information to associate with this request
     * @param request the stream to write the request to
     * @param response the stream to read the response from
     * @param baseHeaders an intitial set of headers to use
     */
    public int execute(State state, HttpConnection connection, HashMap baseHeaders) throws HttpException, IOException;

    /**
     * Return the status code associated with the latest response.
     */
    public int getStatusCode();

    /**
     * Return the status text (or "reason phrase") associated with the latest response.
     */
    public String getStatusText();

    /**
     * Return an interator over my response headers.
     */
    public Iterator getResponseHeaders();

    /**
     * Return the specified response headers.
     */
    public Header getResponseHeader(String headerName);

    /**
     * Return <tt>true</tt> if I have been used but not
     * recycled.
     */
    public boolean hasBeenUsed();

    /**
     * Recycle this method so that it can be used again.
     * This method clears my path and query string.
     */
    public void recycle();
}
