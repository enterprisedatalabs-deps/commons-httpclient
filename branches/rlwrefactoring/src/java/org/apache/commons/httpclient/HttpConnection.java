/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpConnection.java,v 1.1.2.6 2001/08/14 00:49:56 rwaldhoff Exp $
 * $Revision: 1.1.2.6 $
 * $Date: 2001/08/14 00:49:56 $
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
 * An abstraction of an HTTP {@link InputStream} and {@link OutputStream}
 * pair, together with the relevant attributes.
 *
 * @author Rod Waldhoff
 * @version $Id: HttpConnection.java,v 1.1.2.6 2001/08/14 00:49:56 rwaldhoff Exp $
 */
public class HttpConnection {

    // ----------------------------------------------------------- Constructors

    /**
     * Constructor.
     * @param host the host I should connect to
     * @param port the port I should connect to
     */
    public HttpConnection(String host, int port) {
        this(null,-1,host,port,false);
    }

    /**
     * Constructor.
     * @param host the host I should connect to
     * @param port the port I should connect to
     * @param secure when <tt>true</tt>, connect via HTTPS (SSL)
     */
    public HttpConnection(String host, int port, boolean secure) {
        this(null,-1,host,port,secure);
    }

    /**
     * Constructor.
     * @param proxyHost the host I should proxy via
     * @param proxyPort the port I should proxy via
     * @param host the host I should connect to
     * @param port the port I should connect to
     */
    public HttpConnection(String proxyHost, int proxyPort, String host, int port) {
        this(proxyHost,proxyPort,host,port,false);
    }

    /**
     * Fully-specified constructor.
     * @param proxyHost the host I should proxy via
     * @param proxyPort the port I should proxy via
     * @param host the host I should connect to
     * @param port the port I should connect to
     * @param secure when <tt>true</tt>, connect via HTTPS (SSL)
     */
    public HttpConnection(String proxyHost, int proxyPort, String host, int port, boolean secure) {
        log.debug("HttpConnection <init>");
        _proxyHost = proxyHost;
        _proxyPort = proxyPort;
        _host = host;
        _port = port;
        _ssl = secure;
    }

    // ------------------------------------------ Attribute Setters and Getters

    /**
     * Return my host.
     * @return my host.
     */
    public String getHost() {
        return _host;
    }

    /**
     * Set my host.
     * @param host the host I should connect to
     * @throws IllegalStateException if I am already connected
     */
    public void setHost(String host) {
        assertNotOpen();
        _host = host;
    }

    /**
     * Return my port.
     * @return my port.
     */
    public int getPort() {
        return _port;
    }

    /**
     * Set my port.
     * @param port the port I should connect to
     * @throws IllegalStateException if I am already connected
     */
    public void setPort(int port) {
        assertNotOpen();
        _port = port;
    }

    /**
     * Return my proxy host.
     * @return my proxy host.
     */
    public String getProxyHost() {
        return _proxyHost;
    }

    /**
     * Set the host I should proxy through.
     * @param host the host I should proxy through.
     * @throws IllegalStateException if I am already connected
     */
    public void setProxyHost(String host) {
       assertNotOpen();
       _proxyHost = host;
    }

    /**
     * Return my proxy port.
     * @return my proxy port.
     */
    public int getProxyPort() {
        return _proxyPort;
    }

    /**
     * Set the port I should proxy through.
     * @param port the host I should proxy through.
     * @throws IllegalStateException if I am already connected
     */
    public void setProxyPort(int port) {
       assertNotOpen();
       _proxyPort = port;
    }

    /**
     * Return <tt>true</tt> if I will (or I am) connected over a
     * secure (HTTPS/SSL) protocol.
     * @return <tt>true</tt> if I will (or I am) connected over a
     *         secure (HTTPS/SSL) protocol.
     */
    public boolean isSecure() {
        return _ssl;
    }

    /**
     * Set whether or not I should connect over HTTPS (SSL).
     * @param secure whether or not I should connect over HTTPS (SSL).
     * @throws IllegalStateException if I am already connected
     */
    public void setSecure(boolean secure) {
        assertNotOpen();
        _ssl = secure;
    }

    /**
     * Return <tt>true</tt> if I am connected,
     * <tt>false</tt> otherwise.
     * @return <tt>true</tt> if I am connected
     */
    public boolean isOpen() {
        return _open;
    }

    /**
     * Return my {@link ConnectionInterceptor}, or <tt>null</tt>.
     * @return my {@link ConnectionInterceptor}, or <tt>null</tt>.
     */
    public ConnectionInterceptor getConnectionInterceptor() {
        return _connectionInterceptor;
    }

    /**
     * Set my {@link ConnectionInterceptor}.
     * @param intercept the interceptor
     */
    public void setConnectionInterceptor(ConnectionInterceptor intercept) {
        _connectionInterceptor = intercept;
    }

    /**
     * Return my {@link StreamInterceptor}, or <tt>null</tt>.
     * @return my {@link StreamInterceptor}, or <tt>null</tt>.
     */
    public StreamInterceptor getStreamInterceptor() {
        return _streamInterceptor;
    }

    /**
     * Set my {@link StreamInterceptor}.
     * @param intercept the interceptor
     */
    public void setStreamInterceptor(StreamInterceptor intercept) {
        _streamInterceptor = intercept;
    }

    /**
     * Return <tt>true</tt> if I am (or I will be)
     * connected via a proxy, <tt>false</tt> otherwise.
     * @return <tt>true</tt> if I am (or I will be)
     *         connected via a proxy, <tt>false</tt> otherwise.
     */
    public boolean isProxied() {
        return (!(null == _proxyHost || 0 >= _proxyPort));
    }

    // --------------------------------------------------- Other Public Methods

    /**
     * Open this connection to the current host and port
     * (via a proxy if so configured).
     */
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

    /**
     * Return a {@link RequestOutputStream}
     * suitable for writing (possibly chunked)
     * bytes to my {@link OutputStream}.
     *
     * @throws IllegalStateException if I am not connected
     */
    public RequestOutputStream getRequestOutputStream() {
        assertOpen();
        RequestOutputStream out = new RequestOutputStream(_output);
        out.setInterceptor(_streamInterceptor);
        return out;
    }

    /**
     * Return a {@link ResponseInputStream}
     * suitable for reading (possibly chunked)
     * bytes from my {@link InputStream}.
     * <p>
     * If the given {@link HttpMethod} contains
     * a <tt>Transfer-Encoding: chunked</tt> header,
     * the returned stream will be configured
     * to read chunked bytes.
     *
     * @throws IllegalStateException if I am not connected
     */
    public ResponseInputStream getResponseInputStream(HttpMethod method) {
        assertOpen();
        return new ResponseInputStream(_input,method);
    }

    /**
     * Write the specified bytes to my output stream.
     * @throws IllegalStateException if I am not connected
     */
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


    /**
     * Write the specified bytes, followed by
     * <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     */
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

    /**
     * Write <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     */
    public void writeLine() throws IOException {
        log.debug("HttpConnection.writeLine()");
        wireLog.info(">> \\r\\n");
        _output.write(CRLF);
        if(null != _streamInterceptor) {
            _streamInterceptor.bytesWrite(CRLF,0,CRLF.length);
        }
    }

    /**
     * Write the specified String (as bytes) to my output stream.
     * @throws IllegalStateException if I am not connected
     */
    public void print(String data) throws IOException {
        write(data.getBytes());
    }

    /**
     * Write the specified String (as bytes), followed by
     * <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     */
    public void printLine(String data) throws IOException {
        writeLine(data.getBytes());
    }

    /**
     * Write <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     */
    public void printLine() throws IOException {
        writeLine();
    }

    /**
     * Read up to <tt>"\r\n"</tt> from my (unchunked) input stream.
     * @throws IllegalStateException if I am not connected
     */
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

    /**
     * Shutdown my {@link Socket}'s output, via
     * {@link Socket#shutdownOutput}.
     */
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

    /**
     * Close my socket and streams.
     */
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

    /**
     * Throw an {@link IllegalStateException} if I am connected.
     */
    protected void assertNotOpen() throws IllegalStateException {
        if(_open) {
            throw new IllegalStateException("Connection is open");
        }
    }

    /**
     * Throw an {@link IllegalStateException} if I am not connected.
     */
    protected void assertOpen() throws IllegalStateException {
        if(!_open) {
            throw new IllegalStateException("Connection is not open");
        }
    }

    // ------------------------------------------------------------- Attributes

    /** <tt>org.apache.commons.httpclient.HttpConnection</tt> log. */
    static private final Log log = LogSource.getInstance("org.apache.commons.httpclient.HttpConnection");
    /** <tt>httpclient.wire</tt> log. */
    static private final Log wireLog = LogSource.getInstance("httpclient.wire");
    /** My host. */
    protected String _host = null;
    /** My port. */
    protected int _port = -1;
    /** My proxy host. */
    protected String _proxyHost = null;
    /** My proxy port. */
    protected int _proxyPort = -1;
    /** My client Socket. */
    protected Socket _socket = null;
    /** My InputStream. */
    protected InputStream _input = null;
    /** My OutputStream. */
    protected OutputStream _output = null;
    /** Whether or not I am connected. */
    protected boolean _open = false;
    /** Whether or not I am/should connect via SSL. */
    protected boolean _ssl = false;
    /** My ConnectionInterceptor. */
    protected ConnectionInterceptor _connectionInterceptor = null;
    /** My StreamInterceptor. */
    protected StreamInterceptor _streamInterceptor = null;
    /** <tt>"\r\n"</tt>, as bytes. */
    protected static final byte[] CRLF = "\r\n".getBytes();

}
