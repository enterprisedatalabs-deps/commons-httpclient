/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethod.java,v 1.5.2.5 2001/08/14 20:22:52 rwaldhoff Exp $
 * $Revision: 1.5.2.5 $
 * $Date: 2001/08/14 20:22:52 $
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
import java.util.Collection;

import org.apache.commons.httpclient.log.*;

/**
 * A request to be applied to an {@link HttpConnection},
 * and a container for the associate response.
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rod Waldhoff
 */
public interface HttpMethod {

    // -------------------------------------------------------------- Constants

    /** <tt>HTTP/1.1</tt> */
    public static final String PROTOCOL = "HTTP/1.1";

    /** <tt>org.apache.commons.httpclient.HttpMethod</tt> log. */
    public static final Log log = LogSource.getInstance("org.apache.commons.httpclient.HttpMethod");

    /** <tt>httpclient.wire</tt> log. */
    public static final Log wireLog = LogSource.getInstance("httpclient.wire");

    // ------------------------------------------- Property Setters and Getters

    /**
     * Obtain the name of this method, suitable for use in the "request line",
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
     * Get the path part of my request.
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
     * Set whether or not I should automatically follow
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
     * Get my query string.
     */
    public String getQueryString();

    /**
     * Return an iterator over my headers.
     */
    public Iterator getRequestHeaders();

    // ---------------------------------------------------------------- Queries

    /**
     * Confirm that I am ready to execute.
     */
    public boolean validate();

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
     * Return <tt>true</tt> if I have been {@link #execute executed}
     * but not recycled.
     */
    public boolean hasBeenUsed();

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
    public int execute(State state, HttpConnection connection, Collection baseHeaders) throws HttpException, IOException;

    /**
     * Recycle this method so that it can be used again.
     * All of my instances variables will be reset
     * once this method has been called.
     */
    public void recycle();
}
