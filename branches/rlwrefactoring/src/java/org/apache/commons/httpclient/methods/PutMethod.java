/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/PutMethod.java,v 1.3.2.6 2001/08/14 23:06:17 rwaldhoff Exp $
 * $Revision: 1.3.2.6 $
 * $Date: 2001/08/14 23:06:17 $
 *
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 *
 */

package org.apache.commons.httpclient.methods;

import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.net.URL;
import java.net.URLConnection;
import org.apache.commons.httpclient.HttpConnection;
import org.apache.commons.httpclient.RequestOutputStream;
import org.apache.commons.httpclient.State;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpMethodBase;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpStatus;


/**
 * PUT Method.
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 */
public class PutMethod
    extends HttpMethodBase {


    // ----------------------------------------------------------- Constructors


    /**
     * No-arg constructor.
     */
    public PutMethod() {
    }


    /**
     * Path-setting constructor.
     * @param path the path to request
     */
    public PutMethod(String path) {
        super(path);
    }


    // ------------------------------------------------------- Instance Methods


    /**
     * Send byte buffer.
     */
    private byte[] data = null;


    /**
     * Send file contents.
     */
    private File file = null;


    /**
     * Set content from URL.
     */
    private URL url = null;


    // --------------------------------------------------------- Public Methods

    /**
     * Return <tt>"PUT"</tt>.
     * @return <tt>"PUT"</tt>
     */
    public String getName() {
        return "PUT";
    }

    /**
     * Send the contents of a file.
     * @deprecated use {@link #setData} instead
     */
    public void sendData(File file) throws IOException {
        setData(file);
    }

    /**
     * Send the contents of a file.
     */
    public void setData(File file) throws IOException {
        checkNotUsed();
        this.file = file;
    }

    /**
     * Send the contents of the resource at the specified URL.
     * @deprecated use {@link #setData} instead
     */
    public void sendData(URL url) throws IOException {
        sendData(url);
    }

    /**
     * Send the contents of the resource at the specified URL.
     */
    public void setData(URL url) throws IOException {
        checkNotUsed();
        this.url = url;
    }


    /**
     * Send the contents of a byte array.
     * @deprecated use {@link #setData} instead
     */
    public void sendData(byte[] data) {
        setData(data);
    }

    /**
     * Send the contents of a byte array.
     */
    public void setData(byte[] data) {
        checkNotUsed();
        this.data = data;
    }

    /**
     * Send the contents of a string.
     * @deprecated use {@link #setData} instead
     */
    public void sendData(String data) {
        setData(data);
    }

    /**
     * Send the contents of a string.
     */
    public void setData(String data) {
        checkNotUsed();
        sendData(data.getBytes());
    }

    /**
     * Send the contents of an input stream. The contents will be buffered into
     * memory. To upload large entities, it is recommended to first buffer the
     * data into a temporary file, and then send that file.
     * @deprecated use {@link #setData} instead
     */
    public void sendData(InputStream is) throws IOException {
        setData(is);
    }

    /**
     * Send the contents of an input stream. The contents will be buffered into
     * memory. To upload large entities, it is recommended to first buffer the
     * data into a temporary file, and then send that file.
     */
    public void setData(InputStream is) throws IOException {
        checkNotUsed();
        byte[] buffer = new byte[4096];
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        int nb = 0;
        while (true) {
            nb = is.read(buffer);
            if (nb == -1) {
                break;
            }
            os.write(buffer, 0, nb);
        }
        data = os.toByteArray();
    }


    // ------------------------------------------------- HttpMethodBase Methods

    /**
     * Override the method of {@link HttpMethodBase}
     * to set the <tt>Expect</tt> header if it has
     * not already been set, in addition to the "standard"
     * set of headers.
     */
    protected void generateRequestHeaders(State state, HttpConnection conn) throws IOException, HttpException {
        super.generateRequestHeaders(state,conn);
        // Send expectation header
        if(http11 && !requestHeaders.containsKey("expect")) {
            setRequestHeader("Expect","100-continue");
        }
    }

    /**
     * Override the method of {@link HttpMethodBase}
     * to not send any data until
     * the <tt>100 Continue</tt> status has not be
     * read.
     */
    protected boolean writeRequestBody(State state, HttpConnection conn) throws IOException, HttpException {
        if(requestHeaders.containsKey("expect") && statusCode != HttpStatus.SC_CONTINUE) {
            return false;
        }
        RequestOutputStream out = conn.getRequestOutputStream();
        if((http11) && (getRequestHeader("Content-Length") == null)) {
            out.setUseChunking(true);
        }

        InputStream inputStream = null;
        if (file != null) {
            inputStream = new FileInputStream(file);
        } else if (url != null) {
            inputStream = url.openConnection().getInputStream();
        } else if(data != null){
            inputStream = new ByteArrayInputStream(data);
        } else {
            return true;
        }

        byte[] buffer = new byte[4096];
        int nb = 0;
        while (true) {
            nb = inputStream.read(buffer);
            if (nb == -1) {
                break;
            }
            out.write(buffer, 0, nb);
        }
        inputStream.close();
        out.close();
        return true;
    }

    /**
     * Override the method of {@link HttpMethodBase}
     * to return the appropriate content length.
     */
    protected int getRequestContentLength() {
        if(null != data) {
            return data.length;
        } else if(null != file) {
            return (int)(file.length());
        } else if(url != null) {
            return -1;
        } else {
            return 0;
        }
    }

    public byte[] getResponseBody() {
        return responseBody;
    }

    public String getResponseBodyAsString() {
        return null == responseBody ? null : new String(responseBody);
    }

    public void recycle() {
        super.recycle();
        data = null;
        url = null;
        file = null;
    }
}
