/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/server/SimpleHttpServerConnection.java,v 1.17 2004/11/07 12:31:42 olegk Exp $
 * $Revision: 1.17 $
 * $Date: 2004/11/07 12:31:42 $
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.Socket;
import java.util.Iterator;

import org.apache.commons.httpclient.ChunkedInputStream;
import org.apache.commons.httpclient.ChunkedOutputStream;
import org.apache.commons.httpclient.ContentLengthInputStream;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HeaderGroup;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpParser;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A connection to the SimpleHttpServer.
 * 
 * @author Christian Kohlschuetter
 * @author Oleg Kalnichevski
 */
public class SimpleHttpServerConnection implements Runnable {

    private static final Log LOG = LogFactory.getLog(SimpleHttpServerConnection.class);
    
    private static final String HTTP_ELEMENT_CHARSET = "US-ASCII";
    public static final String DEFAULT_CONTENT_CHARSET = "ISO-8859-1";

    private String name = null;
    private Socket socket = null;
    private SimpleConnPool connpool = null;    
    private InputStream in = null;
    private OutputStream out = null;
    private boolean keepAlive = false;
    private SimpleRequest request = null;
    private HttpRequestHandler handler = null;
    transient boolean destroyed; 

    public SimpleHttpServerConnection(
            final String name,
            final Socket socket,
            final SimpleConnPool connpool,
            final HttpRequestHandler handler) 
    throws IOException {
        super();
        if (socket == null) {
            throw new IllegalArgumentException("Socket may not be null");
        }
        if (connpool == null) {
            throw new IllegalArgumentException("Connection pool not be null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("Request handler may not be null");
        }
        this.name = name;
        this.socket = socket;
        this.socket.setSoTimeout(500);
        this.in = socket.getInputStream();
        this.out = socket.getOutputStream();
        this.connpool = connpool;
        this.handler = handler;
        this.destroyed = false; 
    }

    public synchronized void destroy() {
        if (this.destroyed) {
            return;
        }
        this.destroyed = true; 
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
    }

    public void run() {
        try {
            do {
                this.keepAlive = false;
                readRequest();
                if (this.request != null) {
                    this.handler.processRequest(this, this.request);
                    this.out.flush();
                }
            } while (this.keepAlive);
        } catch (IOException e) {
            if (!this.destroyed && LOG.isWarnEnabled()) {
                LOG.warn("[" + this.name + "] I/O error: " + e.getMessage());
            }
        } finally {
            destroy();
            this.connpool.removeConnection(this);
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

    public boolean isKeepAlive() {
        return this.keepAlive;
    }

    /**
     * Returns the ResponseWriter used to write the output to the socket.
     * 
     * @return This connection's ResponseWriter
     */
    public ResponseWriter getWriter() throws UnsupportedEncodingException {
        return new ResponseWriter(out);
    }

    private void readRequest() throws IOException {
        try {
            String line = null;
            do {
                line = HttpParser.readLine(in, HTTP_ELEMENT_CHARSET);
            } while (line != null && line.length() == 0);

            if (line == null) {
                connectionClose();
                return;
            }
            RequestLine statusLine = RequestLine.parseLine(line);
            Header[] headers = HttpParser.parseHeaders(in, HTTP_ELEMENT_CHARSET);
            this.request = new SimpleRequest(statusLine, headers, getBody(statusLine, headers, in));
        } catch (HttpException e) {
            connectionClose();
            SimpleResponse response = ErrorResponse.getInstance().
                getResponse(HttpStatus.SC_BAD_REQUEST);
            writeResponse(response);
            return;
        } catch (InterruptedIOException e) {
            connectionClose();
            LOG.debug("Connection timed out", e);
            return;
        } catch (IOException e) {
            connectionClose();
            if (!this.destroyed) {
                LOG.error("I/O error processing request", e);
            }
            return;
        }
    }

    public void writeResponse(final SimpleResponse response) throws IOException {
        if (response == null) {
            return;
        }
        ResponseWriter writer = new ResponseWriter(this.out, "US-ASCII");
        writer.println(response.getStatusLine());
        Iterator item = response.getHeaderIterator();
        while (item.hasNext()) {
            Header header = (Header) item.next();
            writer.print(header.toExternalForm());
        }
        writer.println();
        writer.flush();
        
        OutputStream outsream = this.out;
        RequestEntity entity = response.getEntity(); 
        if (entity != null) {

            Header transferenc = response.getFirstHeader("Transfer-Encoding");
            if (transferenc != null) {
                if (transferenc.getValue().indexOf("chunked") != -1) {
                    outsream = new ChunkedOutputStream(outsream);
                }
            }
                        
            entity.writeRequest(outsream); 
            if (outsream instanceof ChunkedOutputStream) {
                ((ChunkedOutputStream)outsream).finish();
            }
        }
        outsream.flush();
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
                contentStream = new ChunkedInputStream(is);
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

}
    