/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/PostMethod.java,v 1.10 2002/07/10 04:54:58 dion Exp $
 * $Revision: 1.10 $
 * $Date: 2002/07/10 04:54:58 $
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

package org.apache.commons.httpclient.methods;

import java.io.*;
import java.util.*;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.HttpConnection;
import org.apache.commons.httpclient.HttpMethodBase;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.URIUtil;
import org.apache.commons.httpclient.NameValuePair;
import java.util.Iterator;
import java.util.HashMap;
import java.util.List;
import org.apache.commons.httpclient.log.Log;
import org.apache.commons.httpclient.log.LogSource;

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
     * @param tempDir directory to store temp files in
     * @param tempFile file to store temporary data in
     */
    public PostMethod(String path, String tempDir, String tempFile) {
        super(path, tempDir, tempFile);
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
        parameters.clear();
    }

    /**
     * Overrides method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been
     * {@link #generateRequestBody generated}
     * or {@link #setRequestBody set}.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void setParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        parameters.put(parameterName,parameterValue);
    }

    /**
     * Add a new parameter to be used in the POST request body.
     *
     * @param parameterName The parameter name to add.
     * @param parameterValue The parameter value to add.
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void addParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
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
     * Add a new parameter to be used in the POST request body.
     * Logs a warning if the parameter argument is null.
     *
     * @param parameter The parameter to add.
     * @throws IllegalStateException if my request body has already been generated.
     * @see #addParameter(java.lang.String,java.lang.String)
     * @since 2.0
     */
    public void addParameter(NameValuePair parameter) {
        if(null == parameter){
            log.warn("Attempt to addParameter(null) ignored");
        }else{
            addParameter(parameter.getName(), parameter.getValue());
        }
    }

    /**
     * Add a list of parameters to be used in the POST request body.
     * Logs a warning if the parameters argument is null.
     *
     * @param parameter The array of parameters to add.
     * @throws IllegalStateException if my request body has already been generated.
     * @see #addParameter(org.apache.commons.httpclient.NameValuePair)
     * @since 2.0
     */
    public void addParameters(NameValuePair[] parameters) {
        if(null == parameters){
            log.warn("Attempt to addParameters(null) ignored");
        }else{
            for (int i=0; i<parameters.length; i++){
                addParameter(parameters[i]);
            }
        }
    }


    /**
     * Gets the parameter of the specified name.
     * The returned object is new and is <b>not</b> a refrence to any 
     * internal data members.
     * 
     * @return If a parameter exists with the name argument, the coresponding
     * NameValuePair is returned.  Otherwise null.
     * @since 2.0
     */
    public NameValuePair getParameter(String name){
        String value = null;
        try{
            value = (String)parameters.get(name);
        }catch (ClassCastException e){
            log.warn("Object of non-string type has been added as a parameter");
            value = null;
        }
        if (name == null || value == null){
            return null;
        }else{
            return new NameValuePair(name, value);
        }
    }

    /**
     * Gets the parameters currently added to the PostMethod.
     * The returned object is new and is <b>not</b> a refrence to any 
     * internal data members.
     * 
     * @return An array of the current parameters
     * @see #getParameter(java.lang.String);
     * @since 2.0
     */
    public NameValuePair[] getParameters(){
        Set keySet = parameters.keySet();
        Object[] keyArray = keySet.toArray();
        int numKeys = keyArray.length;
        NameValuePair[] nvPairs = new NameValuePair[numKeys];
        Object key;
        for (int i=0; i<numKeys; i++){
            nvPairs[i] = this.getParameter((String)keyArray[i]);
        }
        return nvPairs;
    }

    /**
     * Overrides method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been
     * {@link #generateRequestBody generated}
     * or {@link #setRequestBody set}.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void removeParameter(String paramName) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        parameters.remove(paramName);
    }

    /**
     * Overrides method of {@link HttpMethodBase}
     * to throw {@link IllegalStateException} if
     * my request body has already been
     * {@link #generateRequestBody generated}
     * or {@link #setRequestBody set}.
     *
     * @throws IllegalStateException if my request body has already been generated.
     */
    public void removeParameter(String paramName, String paramValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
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
     * @throws IllegalStateException if request params have been added
     */
    public void setRequestBody(String body) {
        if(!parameters.isEmpty()) {
            throw new IllegalStateException("Request parameters have already been added.");
        }
        requestBody = body;
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to also add <tt>Content-Type</tt> header
     * when appropriate.
     */
    protected void addRequestHeaders(HttpState state, HttpConnection conn) throws IOException, HttpException {
        super.addRequestHeaders(state,conn);
        if(!parameters.isEmpty()) {
            setRequestHeader("Content-Type","application/x-www-form-urlencoded");
        }
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to write request parameters as the
     * request body.
     */
    protected boolean writeRequestBody(HttpState state, HttpConnection conn) throws IOException, HttpException {
        log.debug("PostMethod.writeRequestBody(HttpState,HttpConnection)");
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

    protected String generateRequestBody(Map params) {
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
                        sb.append(URIUtil.encode(name,URIUtil.queryStringValueSafe(),true));
                        Object val2 = valit.next();
                        if(null != val2) {
                            sb.append("=");
                            sb.append(URIUtil.encode(String.valueOf(val2),URIUtil.queryStringValueSafe(),true));
                        }
                    }
                } else {
                    if(sb.length() > 0) { sb.append("&"); }
                    sb.append(URIUtil.encode(name,URIUtil.queryStringValueSafe()));
                    if(null != value) {
                        sb.append("=");
                        sb.append(URIUtil.encode(String.valueOf(value),URIUtil.queryStringValueSafe(),true));
                    }
                }
            }
            return sb.toString();
        } else {
            return "";
        }
    }

    private String requestBody = null;
    private HashMap parameters = new HashMap();

    // -------------------------------------------------------------- Constants

    /** <tt>org.apache.commons.httpclient.methods.PostMethod</tt> log. */
    private static final Log log = LogSource.getInstance("org.apache.commons.httpclient.methods.PostMethod");
}
