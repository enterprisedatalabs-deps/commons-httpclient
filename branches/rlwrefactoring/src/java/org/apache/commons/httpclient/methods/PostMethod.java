/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/PostMethod.java,v 1.3.2.5 2001/08/13 23:35:29 rwaldhoff Exp $
 * $Revision: 1.3.2.5 $
 * $Date: 2001/08/13 23:35:29 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient.methods;

import java.io.*;
import java.util.*;
import java.net.URLEncoder;
import org.apache.commons.httpclient.State;
import org.apache.commons.httpclient.HttpConnection;
import org.apache.commons.httpclient.HttpMethodBase;
import org.apache.commons.httpclient.HttpException;
import java.util.Iterator;
import java.util.HashMap;
import java.util.List;

/**
 * POST Method.
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author <a href="mailto:dsale@us.britannica.com">Doug Sale</a>
 */
public class PostMethod extends GetMethod {


    // ----------------------------------------------------------- Constructors

    /**
     * No-arg constructor.
     */
    public PostMethod() {
        super();
    }

    /**
     * Path-setting constructor.
     * @param path the path to request
     */
    public PostMethod(String path) {
        super(path);
    }

    /**
     * Constructor.
     * @param path the path to request
     * @param tempDir directory to store temp files in
     */
    public PostMethod(String path, String tempDir) {
        super(path, tempDir);
    }

    /**
     * Constructor.
     * @param path the path to request
     * @param useDisk whether or not to buffer temporary data to disk
     * @param tempDir directory to store temp files in
     */
    public PostMethod(String path, boolean useDisk, String tempDir) {
        super(path, useDisk, tempDir);
    }


    /**
     * Constructor.
     * @param path the path to request
     * @param useDisk whether or not to buffer temporary data to disk
     * @param tempDir directory to store temp files in
     * @param tempFile file to store temporary data in
     */
    public PostMethod(String path, boolean useDisk, String tempDir,
                      String tempFile) {
        super(path, useDisk, tempDir, tempFile);
    }

    // ----------------------------------------------------- HttpMethod Methods

    /**
     * Returns <tt>"POST"</tt>.
     * @return <tt>"POST"</tt>
     */
    public String getName() {
        return "POST";
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to clear my request body.
     */
    public void recycle() {
        super.recycle();
        requestBody = null;
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been generated.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void setParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.setParameter(parameterName,parameterValue);
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been generated.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void addParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.addParameter(parameterName,parameterValue);
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been generated.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void removeParameter(String paramName) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.removeParameter(paramName);
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been generated.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void removeParameter(String paramName, String paramValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.removeParameter(paramName,paramValue);
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to not send request parameters
     * as part of the query string.
     */
    protected void writeRequestLine(State state, HttpConnection conn) throws IOException, HttpException {
        // don't send parameters on query string
        log.debug("PostMethod.writeRequestLine(State,HttpConnection)");
        String requestLine = HttpMethodBase.generateRequestLine(conn, getName(),getPath(),queryString,null,(http11 ? "HTTP/1.1" : "HTTP/1.0"));
        conn.print(requestLine);
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to also add <tt>Content-Type</tt> header
     * when appropriate.
     */
    protected void generateRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        super.generateRequestHeaders(state,conn);
        if(!parameters.isEmpty()) {
            setRequestHeader("Content-Type","application/x-www-form-urlencoded");
        }
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to write request parameters as the
     * request body.
     */
    protected boolean writeRequestBody(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("PostMethod.writeRequestBody(State,HttpConnection)");
        if(null == requestBody) {
            requestBody = generateRequestBody(parameters);
        }
        conn.print(requestBody);
        return true;
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to return the length of the request body.
     *
     * Once this method has been invoked,
     * the request parameters cannot be altered
     * until I am {@link #recycle recycled}.
     */
    protected int getRequestContentLength() {
        if(null == requestBody) {
            requestBody = generateRequestBody(parameters);
        }
        return requestBody.getBytes().length;
    }

    protected String generateRequestBody(HashMap params) {
        if (!params.isEmpty()) {
            StringBuffer sb = new StringBuffer();
            Iterator it = parameters.keySet().iterator();
            while(it.hasNext()) {
                String name = (String)(it.next());
                Object value = parameters.get(name);
                if(value instanceof List) {
                    List list = (List)value;
                    Iterator valit = list.iterator();
                    while(valit.hasNext()) {
                        if(sb.length() > 0) { sb.append("&"); }
                        sb.append(URLEncoder.encode(name));
                        Object val2 = valit.next();
                        if(null != val2) {
                            sb.append("=");
                            sb.append(URLEncoder.encode(String.valueOf(val2)));
                        }
                    }
                } else {
                    if(sb.length() > 0) { sb.append("&"); }
                    sb.append(URLEncoder.encode(name));
                    if(null != value) {
                        sb.append("=");
                        sb.append(URLEncoder.encode(String.valueOf(value)));
                    }
                }
            }
            return sb.toString();
        } else {
            return "";
        }
    }

    protected String requestBody = null;
}
