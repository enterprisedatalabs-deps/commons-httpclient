/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/PostMethod.java,v 1.3.2.4 2001/08/13 22:37:12 rwaldhoff Exp $
 * $Revision: 1.3.2.4 $
 * $Date: 2001/08/13 22:37:12 $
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
     * Method constructor.
     */
    public PostMethod() {
        super();
    }


    /**
     * Method constructor.
     */
    public PostMethod(String path) {
        super(path);
    }


    /**
     * Method constructor.
     */
    public PostMethod(String path, String tempDir) {
        super(path, tempDir);
    }




    /**
     * Method constructor.
     */
    public PostMethod(String path, boolean useDisk, String tempDir) {
        super(path, useDisk, tempDir);
    }


    /**
     * Method constructor.
     */
    public PostMethod(String path, boolean useDisk, String tempDir,
                      String tempFile) {
        super(path, useDisk, tempDir, tempFile);
    }

    // ----------------------------------------------------- HttpMethod Methods

    public String getName() {
        return "POST";
    }


    public void recycle() {
        super.recycle();
        requestBody = null;
    }

    public void setParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.setParameter(parameterName,parameterValue);
    }

    public void addParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.addParameter(parameterName,parameterValue);
    }

    public void removeParameter(String paramName) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.removeParameter(paramName);
    }

    public void removeParameter(String paramName, String paramValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        super.removeParameter(paramName,paramValue);
    }

    protected void writeRequestLine(State state, HttpConnection conn) throws IOException, HttpException {
        // don't send parameters on query string
        log.debug("PostMethod.writeRequestLine(State,HttpConnection)");
        String requestLine = HttpMethodBase.generateRequestLine(conn, getName(),getPath(),queryString,null,(http11 ? "HTTP/1.1" : "HTTP/1.0"));
        conn.print(requestLine);
    }

    protected void generateRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        super.generateRequestHeaders(state,conn);
        if(!parameters.isEmpty()) {
            setRequestHeader("Content-Type","application/x-www-form-urlencoded");
        }
    }

    protected boolean writeRequestBody(State state, HttpConnection conn) throws IOException, HttpException {
        log.debug("PostMethod.writeRequestBody(State,HttpConnection)");
        if(null == requestBody) {
            requestBody = generateRequestBody(parameters);
        }
        conn.print(requestBody);
        return true;
    }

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

    /**
     * from RFC1945:<BR>
     *   A valid Content-Length is required on all HTTP/1.0 POST requests. An
     *   HTTP/1.0 server should respond with a 400 (bad request) message if it
     *   cannot determine the length of the request message's content.
     *
     * @return true
     */
    public boolean needContentLength() {
      return true;
    }

    protected String requestBody = null;
}
