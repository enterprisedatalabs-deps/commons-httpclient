/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/server/HttpServiceHandler.java,v 1.1 2004/10/31 21:57:15 olegk Exp $
 * $Revision: 1.1 $
 * $Date: 2004/10/31 21:57:15 $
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

import java.io.IOException;

/**
 * This request handler provides service interface similar to that of Servlet API.
 * 
 * @author Oleg Kalnichevski
 */
public class HttpServiceHandler implements HttpRequestHandler {

    private HttpService service = null;
    
    public HttpServiceHandler(final HttpService service) {
        super();
        if (service == null) {
            throw new IllegalArgumentException("Service may not be null");
        }
        this.service = service;
    }
    
    public boolean processRequest(
        final SimpleHttpServerConnection conn,
        final SimpleRequest request) throws IOException {
        if (conn == null) {
            throw new IllegalArgumentException("Connection may not be null");
        }
        if (request == null) {
            throw new IllegalArgumentException("Request may not be null");
        }
        boolean complete = false;
        SimpleResponse response = new SimpleResponse();
        this.service.process(request, response);
        conn.writeResponse(response);
        return true;
    }
    
}
