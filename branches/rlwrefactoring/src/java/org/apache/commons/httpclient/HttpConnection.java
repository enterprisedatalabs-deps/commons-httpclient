/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpConnection.java,v 1.1.2.9 2001/08/27 19:26:38 rwaldhoff Exp $
 * $Revision: 1.1.2.9 $
 * $Date: 2001/08/27 19:26:38 $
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

/**
 * An abstraction of an HTTP {@link InputStream} and {@link OutputStream}
 * pair, together with the relevant attributes.
 *
 * @author Rod Waldhoff
 * @version $Revision: 1.1.2.9 $
 */
public interface HttpConnection {

    // ------------------------------------------ Attribute Setters and Getters

    /**
     * Return my host.
     * @return my host.
     */
    public String getHost();

    /**
     * Set my host.
     * @param host the host I should connect to
     * @throws IllegalStateException if I am already connected
     */
    public void setHost(String host) throws IllegalStateException;

    /**
     * Return my port.
     * @return my port.
     */
    public int getPort();

    /**
     * Set my port.
     * @param port the port I should connect to
     * @throws IllegalStateException if I am already connected
     */
    public void setPort(int port) throws IllegalStateException;

    /**
     * Return my proxy host.
     * @return my proxy host.
     */
    public String getProxyHost();

    /**
     * Set the host I should proxy through.
     * @param host the host I should proxy through.
     * @throws IllegalStateException if I am already connected
     */
    public void setProxyHost(String host) throws IllegalStateException;

    /**
     * Return my proxy port.
     * @return my proxy port.
     */
    public int getProxyPort();

    /**
     * Set the port I should proxy through.
     * @param port the host I should proxy through.
     * @throws IllegalStateException if I am already connected
     */
    public void setProxyPort(int port) throws IllegalStateException;

    /**
     * Return <tt>true</tt> if I will (or I am) connected over a
     * secure (HTTPS/SSL) protocol.
     * @return <tt>true</tt> if I will (or I am) connected over a
     *         secure (HTTPS/SSL) protocol.
     */
    public boolean isSecure();

    /**
     * Set whether or not I should connect over HTTPS (SSL).
     * @param secure whether or not I should connect over HTTPS (SSL).
     * @throws IllegalStateException if I am already connected
     */
    public void setSecure(boolean secure) throws IllegalStateException;

    /**
     * Return <tt>true</tt> if I am connected,
     * <tt>false</tt> otherwise.
     * @return <tt>true</tt> if I am connected
     */
    public boolean isOpen();

    /**
     * Return <tt>true</tt> if I am (or I will be)
     * connected via a proxy, <tt>false</tt> otherwise.
     * @return <tt>true</tt> if I am (or I will be)
     *         connected via a proxy, <tt>false</tt> otherwise.
     */
    public boolean isProxied();

    // --------------------------------------------------- Other Public Methods

    /**
     * Open this connection to the current host and port
     * (via a proxy if so configured).
     * @throws IOException if an I/O problem occurs
     */
    public void open() throws IOException;

    /**
     * Return a {@link RequestOutputStream}
     * suitable for writing bytes to my
     * {@link OutputStream}.
     *
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public OutputStream getRequestOutputStream() throws IOException, IllegalStateException;

    /**
     * Return a {@link RequestOutputStream}
     * suitable for writing (possibly chunked) bytes to my
     * {@link OutputStream}.
     *
     * @param useChunking when <tt>true</tt> the chunked transfer-encoding will be used
     *
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public OutputStream getRequestOutputStream(boolean useChunking) throws IOException, IllegalStateException;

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
     * @throws IOException if an I/O problem occurs
     */
    public InputStream getResponseInputStream(HttpMethod method) throws IOException, IllegalStateException;


    /**
     * Write the specified bytes to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void write(byte[] data) throws IOException, IllegalStateException;

    /**
     * Write the specified bytes, followed by
     * <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void writeLine(byte[] data) throws IOException, IllegalStateException;;

    /**
     * Write <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void writeLine() throws IOException, IllegalStateException;

    /**
     * Write the specified String (as bytes) to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void print(String data) throws IOException, IllegalStateException;;

    /**
     * Write the specified String (as bytes), followed by
     * <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void printLine(String data) throws IOException, IllegalStateException;

    /**
     * Write <tt>"\r\n".getBytes()</tt> to my output stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public void printLine() throws IOException, IllegalStateException;

    /**
     * Read up to <tt>"\r\n"</tt> from my (unchunked) input stream.
     * @throws IllegalStateException if I am not connected
     * @throws IOException if an I/O problem occurs
     */
    public String readLine() throws IOException, IllegalStateException;

    /**
     * Shutdown my {@link Socket}'s output, via
     * {@link Socket#shutdownOutput}.
     * @throws IOException if an I/O problem occurs
     */
    public void shutdownOutput() throws IOException;

    /**
     * Close my socket and streams.
     * @throws IOException if an I/O problem occurs
     */
    public void close() throws IOException;
}
