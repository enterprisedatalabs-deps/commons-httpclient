/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/server/ProxyRequestHandler.java,v 1.6 2004/11/01 02:21:15 mbecke Exp $
 * $Revision: 1.6 $
 * $Date: 2004/11/01 02:21:15 $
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
 * [Additional notices, if required by prior licensing conditions]
 *
 */

package org.apache.commons.httpclient.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.httpclient.ChunkedOutputStream;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.methods.HeadMethod;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.PutMethod;

/**
 * This request handler can handle GET, POST, PUT, and HEAD requests. It does
 * nothing for all other request
 * @author Ortwin Glueck
 */
public class ProxyRequestHandler implements HttpRequestHandler {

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
        // TODO add support for Proxy-Connection headers
        
		HttpClient client = new HttpClient();
        method.setFollowRedirects(false);
		Header[] headers = request.getHeaders();
		for (int i=0; i<headers.length; i++) {
			method.addRequestHeader(headers[i]);
		}
		if (method instanceof EntityEnclosingMethod) {
			EntityEnclosingMethod emethod = (EntityEnclosingMethod) method;
			emethod.setRequestEntity(new ByteArrayRequestEntity(request.getBody()));
		}
		client.executeMethod(method);
		
		Header[] rheaders = method.getResponseHeaders();
		InputStream targetIn = method.getResponseBodyAsStream();
		ResponseWriter out = conn.getWriter();
		out.println(method.getStatusLine().toString());
		for (int i=0; i<rheaders.length; i++) {
			out.print(rheaders[i].toExternalForm());
		}
		if (rheaders.length > 0) out.println();
		out.flush();
		out = null;

        // handle content, if present
        if (targetIn != null) {
            // if the server used chunking, so will we
            Header teHeader = method.getResponseHeader("Transfer-Encoding");
            ChunkedOutputStream cos = null;
            OutputStream os = conn.getOutputStream();
            if (teHeader != null && teHeader.getValue().toLowerCase().indexOf("chunked") >= 0) {
                cos = new ChunkedOutputStream(os);
                os = cos;
            }
            byte[] buffer = new byte[4096];
            int length = 0;
            while ((length = targetIn.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            if (cos != null) {
                cos.finish();
                cos.flush();
            }
        }
	}

}