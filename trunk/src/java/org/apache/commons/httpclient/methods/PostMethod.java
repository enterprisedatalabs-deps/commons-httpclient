/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/PostMethod.java,v 1.11 2002/07/10 11:33:29 dion Exp $
 * $Revision: 1.11 $
 * $Date: 2002/07/10 11:33:29 $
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

import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.HttpConnection;
import org.apache.commons.httpclient.HttpMethodBase;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.URIUtil;
import org.apache.commons.httpclient.NameValuePair;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.log.Log;
import org.apache.commons.httpclient.log.LogSource;

import java.util.Vector;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/**
 * POST Method.
 * This class encapsulates the HTTP POST specification.  According to
 * <a href="http://www.ietf.org/rfc/rfc2616.txt">RFC2616</a>:
 * <blockquote>The POST method is used to request that the origin server accept the
 * entity enclosed in the request as a new subordinate of the resource
 * identified by the Request-URI in the Request-Line. POST is designed
 * to allow a uniform method to cover the following functions:
 * <ul><li>Annotation of existing resources;
 *     <li>Posting a message to a bulletin board, newsgroup, mailing list,
 *         or similar group of articles;
 *     <li>Providing a block of data, such as the result of submitting a
 *         form, to a data-handling process;
 *     <li>Extending a database through an append operation.
 * </ul>
 * </blockquote>
 *
 * @author <a href="mailto:jsdever@sympatico.ca">Jeffrey Dever</a>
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
     * Path and temp directory constructor.
     * @param path the path to request
     * @param tempDir directory to store temp files in
     */
    public PostMethod(String path, String tempDir) {
        super(path, tempDir);
    }

    /**
     * Path, temp directory and temp file constructor.
     * @param path the path to request
     * @param tempDir directory to store temp files in
     * @param tempFile file to store temporary data in
     */
    public PostMethod(String path, String tempDir, String tempFile) {
        super(path, tempDir, tempFile);
    }


    // ----------------------------------------------------- Instance Methods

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
     * Set the value of parameter with parameterName to parameterValue.
     * Does not preserve the initial insertion order.
     *
     * @throws IllegalStateException if my request body has already been generated.
     * @deprecated use #removeParameter followed by #setParameter
     */
    public void setParameter(String parameterName, String parameterValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        removeParameter(parameterName, parameterValue);
        addParameter(parameterName, parameterValue);
    }

    /**
     * Add a new parameter to be used in the POST request body.
     *
     * @param paramName The parameter name to add.
     * @param paramValue The parameter value to add.
     * @throws IllegalStateException if my request body has already been generated.
     * @throws IllegalArgumentException if either argument is null
     */
    public void addParameter(String paramName, String paramValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        if (paramName == null || paramValue == null){
            throw new IllegalArgumentException("Arguments to addParameter(String, String) cannot be null");
        }else{
            parameters.add(new NameValuePair(paramName, paramValue));
        }
    }


    /**
     * Add a new parameter to be used in the POST request body.
     *
     * @param parameter The parameter to add.
     * @throws IllegalStateException if my request body has already been generated.
     * @throws IllegalArgumentException if the argument is null or contains null values
     * @see #addParameter(String,String)
     * @since 2.0
     */
    public void addParameter(NameValuePair param) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        if(null == param){
            throw new IllegalArgumentException("Argument to addParameter(NameValuePair) cannot be null");
        }else{
            addParameter(param.getName(), param.getValue());
        }
    }

    /**
     * Add an Array of parameters to be used in the POST request body.
     * Logs a warning if the parameters argument is null.
     *
     * @param parameter The array of parameters to add.
     * @throws IllegalStateException if my request body has already been generated.
     * @see #addParameter(org.apache.commons.httpclient.NameValuePair)
     * @since 2.0
     */
    public void addParameters(NameValuePair[] parameters) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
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
     * If there exists more than one parameter with the name paramName,
     * then only the first one is returned.
     * 
     * @return If a parameter exists with the name argument, the coresponding
     * NameValuePair is returned.  Otherwise null.
     * @since 2.0
     */
    public NameValuePair getParameter(String paramName){
        if (paramName == null){
            return null;
        }
        Iterator iter = parameters.iterator();
        while(iter.hasNext()){
            NameValuePair parameter = (NameValuePair)iter.next();
            if (paramName.equals(parameter.getName())){
                return parameter;
            }
        }
        return null;
    }

    /**
     * Gets the parameters currently added to the PostMethod.
     * If there are no parameters, a valid array is returned with
     * zero elements.
     * The returned array object contains an array of pointers to 
     * the internal data members.
     * TODO: is it ok to return internal data?
     * 
     * @return An array of the current parameters
     * @see #getParameter(java.lang.String);
     * @since 2.0
     */
    public NameValuePair[] getParameters(){
        int numPairs = parameters.size();
        Object[] objectArr= parameters.toArray();
        NameValuePair[] nvPairArr = new NameValuePair[numPairs];
        for(int i=0; i<numPairs; i++){
            nvPairArr[i] = (NameValuePair)objectArr[i];
        }
        return nvPairArr;
    }

    /**
     * Removes all parameters with the given paramName.
     * If there is more than one parameter with the given paramName, all
     * of them are removed.  If there is just one, it is removed.  If there
     * are none, then the request is ignored.
     * 
     * @param paramName The parameter name to remove.
     * @return true if at least one parameter was removed
     * @throws IllegalStateException if my request body has already been generated.
     */
    public boolean removeParameter(String paramName) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        if (paramName == null){
            throw new IllegalArgumentException("Argument passed to removeParameter(String) cannot be null");
        }
        boolean removed = true;
        Iterator iter = parameters.iterator();
        while(iter.hasNext()){
            NameValuePair pair = (NameValuePair)iter.next();
            if (paramName.equals(pair.getName())){
                iter.remove();
                removed = true;
            }
        }
        return removed;
    }

    /**
     * Removes all parameter with the given paramName and paramValue.
     * If there is more than one parameter with the given paramName, only
     * one is removed.  If there are none, then the request is ignored.
     *
     * @param paramName The parameter name to remove.
     * @param paramValue The parameter value to remove.
     * @return true if a parameter was removed.
     * @throws IllegalStateException if my request body has already been generated.
     */
    public boolean removeParameter(String paramName, String paramValue) {
        if(null != requestBody) {
            throw new IllegalStateException("Request body already generated.");
        }
        if (paramName == null || paramValue == null){
            throw new IllegalArgumentException("Argument passed to removeParameter(String,String) cannot be null");
        }
        Iterator iter = parameters.iterator();
        while(iter.hasNext()){
            NameValuePair pair = (NameValuePair)iter.next();
            if (paramName.equals(pair.getName()) && paramValue.equals(pair.getValue())){
                iter.remove();
                return true;
            }
        }
        return false;
    }

    /** 
     * Sets the request body to be the specified string.
     * 
     * <p>Once this method has been invoked,  the request parameters 
     * cannot be altered until I am {@link #recycle recycled}.
     * 
     * @throws IllegalStateException if request params have been added
     */
    public void setRequestBody(String body) {
        if(!parameters.isEmpty()) {
            throw new IllegalStateException("Request parameters have already been added.");
        }
        requestBody = body;
    }

    /**
     * Gets the requestBody as it would be if it was executed.
     *
     * @return The request body if it has been set.  The generated 
     * request body from the paramters if they exist.  Null otherwise.
     * @since 2.0
     */
    public String getRequestBody() {
        if(requestBody != null){
            return requestBody;
        }else if (!parameters.isEmpty()){
            return generateRequestBody(parameters);
        }else{
            return null;
        }
    }


    /**
     * Override method of {@link HttpMethodBase} to also add <tt>Content-Type</tt> header
     * when appropriate.
     */
    protected void addRequestHeaders(HttpState state, HttpConnection conn) throws IOException, HttpException {
        super.addRequestHeaders(state,conn);
        if(!parameters.isEmpty()) { //there are some parameters, so set the contentType header
            setRequestHeader(CONTENT_TYPE);
        }
    }

    /**
     * Override method of {@link HttpMethodBase}
     * to write request parameters as the request body.
     * 
     * <p>Once this method has been invoked,  the request parameters 
     * cannot be altered until I am {@link #recycle recycled}.
     *
     * @return always returns true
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
     @return number of bytes in the request body
     */
    protected int getRequestContentLength() {
        if(null == requestBody) {
            requestBody = generateRequestBody(parameters);
        }
        return requestBody.getBytes().length;
    }


    // -------------------------------------------------------------- Class Methods

    /** 
     * Encode the list of parameters into a urlencoded string.
     *
     * TODO: consider moving this out into URIUtil.
     * @return urlencoded string
     */
    static String generateRequestBody(List params) {
        Iterator it = params.iterator();
        StringBuffer sb = new StringBuffer();
        while(it.hasNext()) {
            NameValuePair parameter = (NameValuePair)it.next();
            //TODO: make sure these encodings conform to the RFC
            sb.append(URIUtil.encode(parameter.getName(), URIUtil.queryStringValueSafe(), false));
            sb.append("=");
            sb.append(URIUtil.encode(parameter.getValue(), URIUtil.queryStringValueSafe(), true));
            if (it.hasNext()){ 
                sb.append("&");
            }
        }
        return sb.toString();
    }


    // -------------------------------------------------------------- Instance Variables 

    private String requestBody = null;
    private Vector parameters = new Vector();


    // -------------------------------------------------------------- Constants

    /** <tt>org.apache.commons.httpclient.methods.PostMethod</tt> log. */
    private static final Log log = LogSource.getInstance("org.apache.commons.httpclient.methods.PostMethod");

    /** The Content-Type header for www-form-urlcoded. */
    static final Header CONTENT_TYPE = new Header ("Content-Type","application/x-www-form-urlencoded");
}
