/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/server/SimpleHttpServerConnection.java,v 1.11 2004/10/06 03:39:59 mbecke Exp $
 * $Revision: 1.11 $
 * $Date: 2004/10/06 03:39:59 $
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.Socket;

import org.apache.commons.httpclient.ContentLengthInputStream;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HeaderGroup;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpParser;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.SimpleChunkedInputStream;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A connection to the SimpleHttpServer.
 * 
 * @author Christian Kohlschuetter
 */
public class SimpleHttpServerConnection implements Runnable {

    private static final Log LOG = LogFactory.getLog(SimpleHttpServerConnection.class);
    private static final String HTTP_ELEMENT_CHARSET = "US-ASCII";
    public static final String DEFAULT_CONTENT_CHARSET = "ISO-8859-1";

    private SimpleHttpServer server;
    private Socket socket;
    private InputStream in;
    private OutputStream out;

    private int requestNo = 0;

    private boolean keepAlive = false;

    public SimpleHttpServerConnection(SimpleHttpServer server, Socket socket) throws IOException {
        this.server = server;
        this.socket = socket;
        this.socket.setSoTimeout(2000);
        this.in = socket.getInputStream();
        this.out = socket.getOutputStream();
    }

    public synchronized void destroy() {
        try {
            if (socket != null) {
                in.close();
                out.close();
                socket.close();
                socket = null;
            }
        } catch (IOException e) {
            // fail("Unexpected exception: " + e);
        }
        server.removeConnection(this);
    }

    public void run() {
        requestNo = 0;
        try {
            do {
                keepAlive = false;

                ++this.requestNo;
                readRequest();
            } while (keepAlive);
        } catch (IOException e) {
            LOG.error("I/O error: " + e.getMessage());
        } finally {
            destroy();
        }
    }

    /**
     * Requests to close connection after processing this request.
     */
    public void connectionClose() {
        keepAlive = false;
    }

    /**
     * Requests to keep the connection alive after processing this request
     * (must be re-issued for every request if permanent keep-alive is
     * desired).
     *  
     */
    public void connectionKeepAlive() {
        keepAlive = true;
    }

    /**
     * Returns the ResponseWriter used to write the output to the socket.
     * 
     * @return This connection's ResponseWriter
     */
    public ResponseWriter getWriter() {
        try {
            return new ResponseWriter(out);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e.toString());
        }
    }

    /**
     * Returns the number of requests processed (including the current one) for
     * this connection.
     * 
     * @return
     */
    public int getRequestNumber() {
        return requestNo;
    }

    private void readRequest() throws IOException {
        String line;
        do {
            line = HttpParser.readLine(in, HTTP_ELEMENT_CHARSET);
        } while (line != null && line.length() == 0);

        if (line == null) {
            connectionClose();
            return;
        }

        SimpleRequest request = null;
        try {
            RequestLine statusLine = RequestLine.parseLine(line);
            Header[] headers = HttpParser.parseHeaders(in, HTTP_ELEMENT_CHARSET);
            request = new SimpleRequest(statusLine, headers, getBody(statusLine, headers, in));
        } catch (HttpException e) {
            connectionClose();
            SimpleResponse response = ErrorResponse.getInstance().
                getResponse(HttpStatus.SC_BAD_REQUEST);
            server.writeResponse(this, response);
            return;
        } catch (IOException e) {
            connectionClose();
            LOG.error("I/O error processing request", e);
            return;
        }
        server.processRequest(this, request);
        out.flush();
    }
    
    /**
     * Reads the request body into a byte[].
     * @param statusLine The request status line.
     * @param headers The request headers.
     * @param is The request input stream.
     * @return The content as an arra of bytes.
     * @throws IOException
     */
    private byte[] getBody(RequestLine statusLine, Header[] headers, InputStream is) throws IOException {

        // only PUT and POST have content
        if (
            !statusLine.getMethod().equalsIgnoreCase("POST")
            && !statusLine.getMethod().equalsIgnoreCase("PUT")
            ) {
            return new byte[0];
        }
        
        HeaderGroup headerGroup = new HeaderGroup();
        headerGroup.setHeaders(headers);
        Header contentLength = headerGroup.getFirstHeader("Content-Length");
        InputStream contentStream = is;
        int length = -1;
        if (contentLength != null) {
            length = Integer.parseInt(contentLength.getValue().trim());
            contentStream = new ContentLengthInputStream(is, (long) length);
        } else {
            Header transferEncoding = headerGroup.getFirstHeader("Transfer-Encoding");
            if (transferEncoding != null && transferEncoding.getValue().indexOf("chunked") != -1) {
                contentStream = new SimpleChunkedInputStream(is, DEFAULT_CONTENT_CHARSET);
            }
        }
        
        byte[] buff = new byte[4096];
        int bytesRead = 0;
        ByteArrayOutputStream os = new ByteArrayOutputStream(Math.max(length, 4096));
        while ((bytesRead = contentStream.read(buff)) != -1) {
            os.write(buff, 0, bytesRead);
        }
        
        return os.toByteArray();
    }

    public InputStream getInputStream() {
        return in;
    }

    public OutputStream getOutputStream() {
        return out;
    }

    public boolean isKeepAlive() {
        return this.keepAlive;
    }

}
    