package org.apache.commons.httpclient;

import junit.framework.TestCase;

/**
 */
public abstract class TestNoHostBase extends TestCase {

    protected SimpleHttpConnection conn;
    
    protected HttpClient client;
    
    protected NoHostHttpConnectionManager connectionManager;

    /**
     * 
     */
    public TestNoHostBase() {
        super();
    }

    /**
     * @param arg0
     */
    public TestNoHostBase(String arg0) {
        super(arg0);
    }

    public void setUp() throws Exception{
        conn = new SimpleHttpConnection();
        connectionManager = new NoHostHttpConnectionManager();
        connectionManager.setConnection(conn);
        client = new HttpClient(connectionManager);
        client.getHostConfiguration().setHost("localhost", 80, "http");
    }

}
