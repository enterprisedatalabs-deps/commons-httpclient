/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/server/ProxyRequestHandler.java,v 1.8 2004/11/07 19:57:08 olegk Exp $
 * $Revision: 1.8 $
 * $Date: 2004/11/07 19:57:08 $
 *
 * ====================================================================
 *
 *  Copyright 1999-2004 The Apache Software Foundation
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 * ====================================================================
 *
 * This software consists of voluntary contributions made by many
 * individuals on behalf of the Apache Software Foundation.  For more
 * information on the Apache Software Foundation, please see
 * <http://www.apache.org/>.
 *
 */

package org.apache.commons.httpclient.server;

import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.HttpVersion;
import org.apache.commons.httpclient.StatusLine;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.methods.HeadMethod;
import org.apache.commons.httpclient.methods.InputStreamRequestEntity;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.PutMethod;
import org.apache.commons.httpclient.methods.RequestEntity;

/**
 * This request handler can handle GET, POST, PUT, and HEAD requests. It does
 * nothing for all other request
 * @author Ortwin Glueck
 */
public class ProxyRequestHandler implements HttpRequestHandler {

    private HttpClient client = null;

    public ProxyRequestHandler() {
        super();
        this.client = new HttpClient();
    }
    
	/**
	 * @see org.apache.commons.httpclient.server.HttpRequestHandler#processRequest(org.apache.commons.httpclient.server.SimpleHttpServerConnection)
	 */
	public boolean processRequest(
        final SimpleHttpServerConnection conn,
        final SimpleRequest request) throws IOException
    {
		RequestLine line = request.getRequestLine();
        URI url = new URI(request.getRequestLine().getUri(), false);
		String methodName = line.getMethod();
        HttpMethod method = null;
        if ("GET".equalsIgnoreCase(methodName)) {
            method = new GetMethod(url.getEscapedURI());
        } else if ("POST".equalsIgnoreCase(methodName)) {
            method = new PostMethod(url.getEscapedURI());
        } else if ("PUT".equalsIgnoreCase(methodName)) {
            method = new PutMethod(url.getEscapedURI());
        } else if ("HEAD".equalsIgnoreCase(methodName)) {
            method = new HeadMethod(url.getEscapedURI());
        } else {
            return false;
        }        
        httpProxy(conn, request, method);
        return true;
	}

	/**
	 * @param conn
	 */
	private void httpProxy(
        final SimpleHttpServerConnection conn,
        final SimpleRequest request,
        final HttpMethod method) throws IOException
    {
        method.setFollowRedirects(false);
		Header[] headers = request.getHeaders();
		for (int i = 0; i < headers.length; i++) {
			method.addRequestHeader(headers[i]);
		}
		if (method instanceof EntityEnclosingMethod) {
			EntityEnclosingMethod emethod = (EntityEnclosingMethod) method;
			emethod.setRequestEntity(new ByteArrayRequestEntity(request.getBody()));
		}
        try {
            client.executeMethod(method);
            
            StatusLine statusline = method.getStatusLine(); 
            SimpleResponse response = new SimpleResponse();
            response.setStatusLine(
                    HttpVersion.parse(statusline.getHttpVersion()),
                    statusline.getStatusCode(),
                    statusline.getReasonPhrase());
            response.setHeaders(method.getResponseHeaders());
            
            long len = InputStreamRequestEntity.CONTENT_LENGTH_AUTO;
            Header header = response.getFirstHeader("Transfer-Encoding");
            if (header != null) {
                len = -1; // Use chunked encoding
            } else {
                header = response.getFirstHeader("Content-Length");
                try {
                    len = Long.parseLong(header.getValue());
                } catch (NumberFormatException e) {
                }
            }
            String contentype = null;
            header = method.getResponseHeader("Content-Type");
            if (header != null) {
                contentype = header.getValue();
            }
            
            InputStream instream = method.getResponseBodyAsStream();
            if (instream != null) {
                RequestEntity content = new InputStreamRequestEntity(
                        instream, len, contentype);
                response.setBodyEntity(content);
            }
            
            Header connheader = new Header("Proxy-Connection", "close"); 
            response.setHeader(connheader);
            conn.connectionKeepAlive(false);
            
            conn.writeResponse(response);
            
        } finally {
            method.releaseConnection();
        }
	}

}