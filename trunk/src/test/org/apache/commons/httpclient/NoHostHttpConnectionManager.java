/*
 * Created on Jul 21, 2003
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package org.apache.commons.httpclient;

import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.httpclient.params.HttpConnectionManagerParams;

/**
 */
public class NoHostHttpConnectionManager implements HttpConnectionManager {

    private HttpConnection connection;
    
    private boolean connectionReleased = false;
    
    private HttpConnectionManagerParams params = new HttpConnectionManagerParams(); 

    public NoHostHttpConnectionManager() { 
        setConnection(new SimpleHttpConnection());
    }

    /**
     * @return
     */
    public boolean isConnectionReleased() {
        return connectionReleased;
    }
    
    /**
     * @param connection
     */
    public void setConnection(HttpConnection connection) {
        this.connection = connection;
        connection.setHttpConnectionManager(this);
        connection.getParams().setDefaults(this.params);
    }

    public HttpConnection getConnection(HostConfiguration hostConfiguration) {
        
        // make sure the host and proxy are correct for this connection
        // close it and set the values if they are not
        if (!hostConfiguration.hostEquals(connection)
            || !hostConfiguration.proxyEquals(connection)) {
                
            if (connection.isOpen()) {
                connection.close();
            }

            connection.setHost(hostConfiguration.getHost());
            connection.setVirtualHost(hostConfiguration.getVirtualHost());
            connection.setPort(hostConfiguration.getPort());
            connection.setProtocol(hostConfiguration.getProtocol());
            connection.setLocalAddress(hostConfiguration.getLocalAddress());

            connection.setProxyHost(hostConfiguration.getProxyHost());
            connection.setProxyPort(hostConfiguration.getProxyPort());
        } else {
            finishLastResponse(connection);
        }
        
        connectionReleased = false;
        return connection;
    }

    /**
     * @deprecated
     */
    public HttpConnection getConnection(HostConfiguration hostConfiguration, long timeout)
        throws HttpException {
        return getConnection(hostConfiguration);
    }

    public HttpConnection getConnectionWithTimeout(
        HostConfiguration hostConfiguration,
        long timeout)
        throws ConnectTimeoutException {
        return getConnection(hostConfiguration);
    }

    public void releaseConnection(HttpConnection conn) {
        if (conn != connection) {
            throw new IllegalStateException("Unexpected close on a different connection.");
        }
        
        connectionReleased = true;
        finishLastResponse(connection);
    }

    /**
     * Since the same connection is about to be reused, make sure the
     * previous request was completely processed, and if not
     * consume it now.
     * @param conn The connection
     */
    static void finishLastResponse(HttpConnection conn) {
        InputStream lastResponse = conn.getLastResponseInputStream();
        if (lastResponse != null) {
            conn.setLastResponseInputStream(null);
            try {
                lastResponse.close();
            } catch (IOException ioe) {
                //FIXME: badness - close to force reconnect.
                conn.close();
            }
        }
    }

    public HttpConnectionManagerParams getParams() {
        return this.params;
    }

    public void setParams(final HttpConnectionManagerParams params) {
        if (params == null) {
            throw new IllegalArgumentException("Parameters may not be null");
        }
        this.params = params;
    }

}
