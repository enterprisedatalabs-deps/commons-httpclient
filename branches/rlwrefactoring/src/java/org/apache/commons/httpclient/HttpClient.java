/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpClient.java,v 1.31.2.2 2001/08/10 22:27:12 rwaldhoff Exp $
 * $Revision: 1.31.2.2 $
 * $Date: 2001/08/10 22:27:12 $
 *
 * ====================================================================
 *
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import java.io.IOException;
import java.util.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.net.Socket;
import java.net.URL;
import org.apache.commons.httpclient.log.*;

/**
 * HTTP client main class.
 * <p>
 * HTTPS URLs are now supported.  To use HTTPS, you'll
 * need an implementation of the
 * <a href="http://java.sun.com/products/jsse/">Java Secure Sockets Extension</a>
 * installed and configured.  Make sure that you've enabled
 * the appropriate provider with your JRE (e.g., set
 * <br>
 * <tt>security.provider.<i>&lt;n&gt;</i>=com.sun.net.ssl.internal.ssl.Provider</tt>
 * <br>
 * in your JRE's <tt>java.security</tt> file) and with the
 * VM that is running the HttpClient (e.g., set the
 * system property <tt>java.protocol.handler.pkgs</tt>
 * to include your provider, such as
 * <tt>com.sun.net.ssl.internal.www.protocol</tt>
 * for the reference implementation of JSSE).
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 * @author Rodney Waldhoff
 */
public class HttpClient {


    // -------------------------------------------------------------- Constants

    static private final Log log = LogSource.getInstance("org.apache.commons.httpclient.HttpClient");
    static private final Log wireLog = LogSource.getInstance("httpclient.wire");

    /**
     * HTTP Date format pattern (RFC 2068, 822, 1123).
     */
    public static final String DATE_FORMAT = "EEE, d MMM yyyy kk:mm:ss z";


    /**
     * User Agent.
     */
    public static final Header USER_AGENT =
        new Header("User-Agent", "Jakarta HTTP Client/1.0");


    /**
     * Date formatter.
     */
    protected static final DateFormat formatter =
        new SimpleDateFormat(DATE_FORMAT);


    // ----------------------------------------------------------- Constructors


    /**
     * Preferred constructor for HttpClient.  Call
     * {@link #startSession(URL)} or
     * {@link #startSession(String, int)} to begin a
     * session.
     *
     * <b>Note:</b> The HttpClient constructors used to
     * implicitly start a session.  That behavior has been
     * removed.
     */
    public HttpClient() {
        //startSession();
    }


    /**
     *
     * <b>Note:</b> The HttpClient constructors used to
     * implicitly start a session.  That behavior has been
     * removed.
     * @param user
     * @param password
     * @deprecated Use a startSession method that takes credentials
     *             instead
     */
    public HttpClient(String user, String password) {
        if(null == state) {
            state = new State();
        }
        state.setDefaultCredentials(new Credentials(user, password));
    }


    /**
     * <b>Note:</b> The HttpClient constructor used to
     * implicitly start a session.  That behavior has been
     * removed.
     *
     * @param url
     * @deprecated This constructor was considered misleading in
     *             conjunction with the {@link #startSession()}
     */
    public HttpClient(URL url) {
        //startSession(url);
    }


    /**
     *
     * @param url
     * @param user
     * @param password
     * @deprecated This constructor was considered misleading in
     *             conjunction with the {@link #startSession()}
     */
    public HttpClient(URL url, String user, String password) {
        this(url);
        if(null == state) {
            state = new State();
        }
        state.setDefaultCredentials(new Credentials(user, password));
    }




    // ----------------------------------------------------- Instance Variables


    protected HttpConnection connection = null;

    /**
     * Session state.
     */
    protected State state;


    /**
     * Credentials to use.
     */
    protected Credentials credentials;


    /**
     * HTTP/1.1 flag.
     */
    protected boolean http11 = false;

    /**
     * Stream interceptors.
     */
    protected StreamInterceptor streamInterceptor = null;


    /**
     * Connection interceptors.
     */
    protected ConnectionInterceptor connectionInterceptor = null;


    /**
     * Debug level.
     * @deprecated See {@link org.apache.commons.httpclient.log}
     */
    protected int debug = 0;


    // ------------------------------------------------------------- Properties


    /**
     * Set the socket to use.
     * @deprecated Anybody need this?
     */
    public void setSocket(Socket socket) {
        //this.socket = socket;
        throw new UnsupportedOperationException("Is this ever used?");
    }


    /**
     * Set the credentials to use.
     * @deprecated
     */
    public void setCredentials(Credentials credentials) {
        if(null == state) {
            state = new State();
        }
        state.setDefaultCredentials(credentials);
    }

    public void setCredentials(String realm, Credentials credentials) {
        if(null == state) {
            state = new State();
        }
        state.setCredentials(realm,credentials);
    }

    /**
     * Get the credentials used.
     * @deprecated
     */
    public Credentials getCredentials() {
        if(null == state) {
            return null;
        } else {
            return state.getDefaultCredentials();
        }
    }

    public Credentials getCredentials(String realm) {
        if(null == state) {
            return null;
        } else {
            return state.getCredentials(realm);
        }
    }

    /**
     * Set debug level.
     * @deprecated See {@link org.apache.commons.httpclient.log}
     */
    public void setDebug(int debug) {
        this.debug = debug;
    }


    /**
     * Get debug level.
     * @deprecated See {@link org.apache.commons.httpclient.log}
     */
    public int getDebug() {
        return debug;
    }

    /**
     * Get the state for lock information.
     */
    public State getState() {
        return state;
    }

    /**
     * Set the client state.
     */
    public void setState(State state) {
        this.state = state;
    }

    /**
     * Get the username.
     * @deprecated
     */
    public String getUserName() {
        if(null == state) {
            return null;
        } else {
            Credentials creds = state.getDefaultCredentials();
            return null == creds ? null : creds.getUserName();
        }
    }

    public String getUserName(String realm) {
        if(null == state) {
            return null;
        } else {
            Credentials creds = state.getCredentials(realm);
            return null == creds ? null : creds.getUserName();
        }
    }

    /**
     * Get the password.
     * @deprecated
     */
    public String getPassword() {
        if(null == state) {
            return null;
        } else {
            Credentials creds = state.getDefaultCredentials();
            return null == creds ? null : creds.getPassword();
        }
    }

    public String getPassword(String realm) {
        if(null == state) {
            return null;
        } else {
            Credentials creds = state.getCredentials(realm);
            return null == creds ? null : creds.getPassword();
        }
    }

    /**
     * Set stream interceptor.
     */
    public void setStreamInterceptor
        (StreamInterceptor streamInterceptor) {
        this.streamInterceptor = streamInterceptor;
    }


    /**
     * Get stream interceptor.
     */
    StreamInterceptor getStreamInterceptor() {
        return streamInterceptor;
    }


    /**
     * Set connection interceptor.
     */
    public void setConnectionInterceptor
        (ConnectionInterceptor connectionInterceptor) {
        this.connectionInterceptor = connectionInterceptor;
    }


    /**
     * Get connection interceptor.
     */
    ConnectionInterceptor getConnectionInterceptor() {
        return connectionInterceptor;
    }


    // --------------------------------------------------------- Public Methods

    /**
     * Start a session.
     *
     * @deprecated This method opens a connection to
     *             localhost:80.  It will be removed in a future release
     *             to make usage more clear.
     */
    public void startSession() {
        if(null == state) {
            state = new State();
        }
        if (null == connection) {
            connection = new HttpConnection("localhost",80,false);
        }
    }


    /**
     * Start a session.
     */
    public void startSession(String host, int port) {
        startSession(host,port,false);
    }


    /**
     * Start a session.
     */
    public void startSession(String host, int port, boolean https) {
        log.debug("HttpClient.startSession(String,int,boolean): Host:" +
                  host + " Port:" + port + " HTTPS:" + https);
        if(null == state) {
            state = new State();
        }
        if (null == connection) {
            connection = new HttpConnection(host,port,https);
        }
    }


    /**
     * Start a session.
     */
    public void startSession(String host, int port, Credentials creds) {
        startSession(host,port,creds,false);
    }


    /**
     * Start a session.
     */
    public void startSession(String host, int port, Credentials creds,
                             boolean https) {
        log.debug("HttpClient.startSession(String,int,Credentials,boolean): Host:" +
                  host + " Port:" + port + " Credentials:" + creds +
                  " HTTPS:" + https);
        setCredentials(creds);
        if(null == state) {
            state = new State();
        }
        if (null == connection) {
            connection = new HttpConnection(host,port,https);
        }
    }


    /**
     * Start a session.  When starting a session, only the
     * protocol, hostname and port are considered.  The path must still
     * be set when constructing an HttpMethod (GetMethod,
     * PutMethod, etc.)
     *
     * @param url    URL object containing the target hostname and port
     */
    public void startSession(URL url) {
      if("https".equalsIgnoreCase(url.getProtocol())) {
        startSession(url.getHost(), url.getPort() == -1 ? 443
                     : url.getPort(),true);
      } else if("http".equalsIgnoreCase(url.getProtocol())) {
        startSession(url.getHost(), url.getPort() == -1 ? 80
                     : url.getPort(),false);
      } else {
          throw new IllegalArgumentException("Protocol " + url.getProtocol()
                                             + " not supported in URL " + url);
      }
    }


    /**
     * Start a session.  When starting a session, only the
     * hostname and port are considered.  The path must still
     * be set when constructing an HttpMethod (GetMethod,
     * PutMethod, etc.)
     *
     * @param url    URL object containing the target hostname and port
     */
    public void startSession(URL url, Credentials creds) {
      setCredentials(creds);
      startSession(url);
    }


    /**
     * Start a session with a proxy server.
     */
    public void startSession(String host, int port,
                             String proxyhost, int proxyport) {
        if(null == state) {
            state = new State();
        }
        if (null == connection) {
            connection = new HttpConnection(proxyhost,proxyport,host,port,false);
        }
    }

    public synchronized void executeMethod(HttpMethod method) throws IOException, HttpException  {
        if(!connection.isOpen()) {
            connection.open();
        }
        method.execute(state,connection,null);
        connection.close();
    }

    /**
     * End a session.
     */
    public void endSession()
        throws IOException {
        log.debug("HttpClient.endSession()");
        connection.close();
        state = null;
        connection = null;

    }
}
