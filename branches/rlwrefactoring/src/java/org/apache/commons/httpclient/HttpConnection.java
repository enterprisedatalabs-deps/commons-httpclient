/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpConnection.java,v 1.1.2.3 2001/08/10 23:58:39 rwaldhoff Exp $
 * $Revision: 1.1.2.3 $
 * $Date: 2001/08/10 23:58:39 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import java.net.Socket;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import org.apache.commons.httpclient.log.*;
import java.lang.reflect.Method;
import java.util.Hashtable;


/**
 * @author Rod Waldhoff
 * @version $Id: HttpConnection.java,v 1.1.2.3 2001/08/10 23:58:39 rwaldhoff Exp $
 */
public class HttpConnection {

    // ----------------------------------------------------------- Constructors

    public HttpConnection(String host, int port) {
        this(null,-1,host,port,false);
    }

    public HttpConnection(String host, int port, boolean secure) {
        this(null,-1,host,port,secure);
    }

    public HttpConnection(String proxyHost, int proxyPort, String host, int port) {
        this(proxyHost,proxyPort,host,port,false);
    }

    public HttpConnection(String proxyHost, int proxyPort, String host, int port, boolean secure) {
        log.debug("HttpConnection <init>");
        _proxyHost = proxyHost;
        _proxyPort = proxyPort;
        _host = host;
        _port = port;
        _ssl = secure;
    }

    // ------------------------------------------ Attribute Setters and Getters

    public String getHost() {
        return _host;
    }

    public void setHost(String host) {
        assertNotOpen();
        _host = host;
    }

    public int getPort() {
        return _port;
    }

    public void setPort(int port) {
        assertNotOpen();
        _port = port;
    }

    public String getProxyHost() {
        return _proxyHost;
    }

    public void setProxyHost(String host) {
       assertNotOpen();
       _proxyHost = host;
    }

    public int getProxyPort() {
        return _proxyPort;
    }

    public void setProxyPort(int port) {
       assertNotOpen();
       _proxyPort = port;
    }

    public boolean isSecure() {
        return _ssl;
    }

    public void setSecure(boolean secure) {
        assertNotOpen();
        _ssl = secure;
    }

    public boolean isOpen() {
        return _open;
    }

    public ConnectionInterceptor getConnectionInterceptor() {
        return _connectionInterceptor;
    }

    public void setConnectionInterceptor(ConnectionInterceptor intercept) {
        _connectionInterceptor = intercept;
    }

    public StreamInterceptor getStreamInterceptor() {
        return _streamInterceptor;
    }

    public void setStreamInterceptor(StreamInterceptor intercept) {
        _streamInterceptor = intercept;
    }

    public boolean isProxied() {
        return (!(null == _proxyHost || 0 >= _proxyPort));
    }

    // --------------------------------------------------- Other Public Methods

    public void open() throws IOException {
        log.debug("HttpConnection.open()");
        assertNotOpen(); // ??? is this worth doing?
        try {
            if(null == _socket) {
                if(null == _proxyHost || 0 >= _proxyPort) {
                    if(_ssl) {
                        _socket = SSLSocketFactory.getDefault().createSocket(_host,_port);
                    } else {
                        _socket = new Socket(_host,_port);
                    }
                } else {
                    if(_ssl) {
                        _socket = SSLSocketFactory.getDefault().createSocket(_proxyHost,_proxyPort);
                    } else {
                        _socket = new Socket(_proxyHost,_proxyPort);
                    }
                }
            }
            _input = _socket.getInputStream();
            _output = _socket.getOutputStream();
            _open = true;
            if(null != _connectionInterceptor) {
                _connectionInterceptor.connect();
            }
        } catch (IOException e) {
            // Connection wasn't opened properly
            // so close everything out
            closeSocketAndStreams();
            if(null != _connectionInterceptor) {
                _connectionInterceptor.error(-1,e);
            }
            throw e;
        }
    }

    public RequestOutputStream getRequestOutputStream() {
        RequestOutputStream out = new RequestOutputStream(_output);
        out.setInterceptor(_streamInterceptor);
        return out;
    }

    public InputStream getResponseInputStream() {
        return _input;
    }

    public ResponseInputStream getResponseInputStream(HttpMethod method, Hashtable responseHeaders) {
        return new ResponseInputStream(_input,method,responseHeaders);
    }

    public void write(byte[] data) throws IOException {
        log.debug("HttpConnection.write(byte[])");
        assertOpen();
        if(wireLog.isInfoEnabled() && data.length > 0) {
            wireLog.info(">> \"" + new String(data) + "\"");
        }
        try {
            _output.write(data);
        } catch(IOException e) {
            if(log.isDebugEnabled()) {
                log.debug("HttpConnection: Exception while writing data",e);
            }
            throw e;
        }
        if(null != _streamInterceptor) {
            _streamInterceptor.bytesWrite(data,0,data.length);
        }
    }

    public void writeLine(byte[] data) throws IOException {
        log.debug("HttpConnection.writeLine(byte[])");
        assertOpen();
        if(wireLog.isInfoEnabled() && data.length > 0) {
            wireLog.info(">> \"" + new String(data) + "\"");
        }
        _output.write(data);
        if(null != _streamInterceptor) {
            _streamInterceptor.bytesWrite(data,0,data.length);
        }
        writeLine();
    }

    public void writeLine() throws IOException {
        log.debug("HttpConnection.writeLine()");
        wireLog.info(">> \\r\\n");
        _output.write(CRLF);
        if(null != _streamInterceptor) {
            _streamInterceptor.bytesWrite(CRLF,0,CRLF.length);
        }
    }

    public void print(String data) throws IOException {
        write(data.getBytes());
    }

    public void printLine(String data) throws IOException {
        writeLine(data.getBytes());
    }

    public void printLine() throws IOException {
        writeLine();
    }

    public String readLine() throws IOException {
        log.debug("HttpConnection.readLine()");
        assertOpen();
        StringBuffer buf = new StringBuffer();
        for(;;) {
            int ch = _input.read();
//            log.debug("HttpConnection.readLine() read " + ch);
            if(ch < 0) {
                if(buf.length() == 0) {
                    return null;
                } else {
                    break;
                }
            } else if (ch == '\r') {
//                log.debug("HttpConnection.readLine() found \\r, continuing");
                continue;
            } else if (ch == '\n') {
//                log.debug("HttpConnection.readLine() found \\n, breaking");
                break;
            }
            buf.append((char)ch);
        }
        if(null != _streamInterceptor) {
            byte[] readbytes = buf.toString().getBytes();
            _streamInterceptor.bytesRead(readbytes,0,readbytes.length);
        }
        if(wireLog.isInfoEnabled() && buf.length() > 0) {
            wireLog.info("<< \"" + buf.toString() + "\" [\\r\\n]");
        }
        return (buf.toString());
    }

    public void shutdownOutput() {
        log.debug("HttpConnection.shutdownOutput()");
        try {
            // Socket.shutdownOutput is a JDK 1.3
            // method. We'll use reflection in case
            // we're running in an older VM
            Class[] paramsClasses = new Class[0];
            Method shutdownOutput = _socket.getClass().getMethod
                ("shutdownOutput", paramsClasses);
            Object[] params = new Object[0];
            shutdownOutput.invoke(_socket, params);
        } catch (Exception e) {
            // Ignore, and hope everything goes right
        }
        // close output stream?
    }

    public void close() throws IOException {
        log.debug("HttpConnection.close()");
        closeSocketAndStreams();
        if(null != _connectionInterceptor) {
            _connectionInterceptor.disconnect();
        }
    }

    // ------------------------------------------------------ Protected Methods


    /**
     * Close everything out, but don't notify the
     * {@link ConnectionInterceptor} yet.
     */
    protected void closeSocketAndStreams() {
        log.debug("HttpConnection.closeSocketAndStreams()");
        try {
            _input.close();
        } catch(Exception e) {
            // ignored
        }
        _input = null;

        try {
            _output.close();
        } catch(Exception e) {
            // ignored
        }
        _output = null;

        try {
            _socket.close();
        } catch(Exception e) {
            // ignored
        }
        _socket = null;
        _open = false;
    }

    protected void assertNotOpen() throws IllegalStateException {
        if(_open) {
            throw new IllegalStateException("Connection is open");
        }
    }

    protected void assertOpen() throws IllegalStateException {
        if(!_open) {
            throw new IllegalStateException("Connection is not open");
        }
    }

    // ------------------------------------------------------------- Attributes

    static private final Log log = LogSource.getInstance("org.apache.commons.httpclient.HttpConnection");
    static private final Log wireLog = LogSource.getInstance("httpclient.wire");
    protected String _host = null;
    protected int _port = -1;
    protected String _proxyHost = null;
    protected int _proxyPort = -1;
    protected Socket _socket = null;
    protected InputStream _input = null;
    protected OutputStream _output = null;
    protected boolean _open = false;
    protected boolean _ssl = false;
    protected ConnectionInterceptor _connectionInterceptor = null;
    protected StreamInterceptor _streamInterceptor = null;
    protected static final byte[] CRLF = "\r\n".getBytes();

}
