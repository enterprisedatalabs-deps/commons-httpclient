/*
 * Created on Jul 21, 2003
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package org.apache.commons.httpclient;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author mbecke
 *
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
public class NoHostHttpConnectionManager implements HttpConnectionManager {

    private HttpConnection connection;

    public NoHostHttpConnectionManager() { 
        this.connection = new SimpleHttpConnection();
    }

    /**
     * @param connection
     */
    public void setConnection(HttpConnection connection) {
        this.connection = connection;
    }

    public HttpConnection getConnection(HostConfiguration hostConfiguration) {
        return connection;
    }

    public HttpConnection getConnection(HostConfiguration hostConfiguration, long timeout)
        throws HttpException {
        return connection;
    }

    public HttpConnection getConnectionWithTimeout(
        HostConfiguration hostConfiguration,
        long timeout)
        throws ConnectTimeoutException {
        return connection;
    }

    public void releaseConnection(HttpConnection conn) {
        if (conn != connection) {
            throw new IllegalStateException("Unexpected close on a different connection.");
        }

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


}
