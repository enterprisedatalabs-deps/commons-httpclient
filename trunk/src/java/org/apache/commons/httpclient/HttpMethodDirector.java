/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/HttpMethodDirector.java,v 1.10 2003/11/19 21:11:16 olegk Exp $
 * $Revision: 1.10 $
 * $Date: 2003/11/19 21:11:16 $
 *
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 1999-2003 The Apache Software Foundation.  All rights
 * reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in
 *    the documentation and/or other materials provided with the
 *    distribution.
 *
 * 3. The end-user documentation included with the redistribution, if
 *    any, must include the following acknowlegement:
 *       "This product includes software developed by the
 *        Apache Software Foundation (http://www.apache.org/)."
 *    Alternately, this acknowlegement may appear in the software itself,
 *    if and wherever such third-party acknowlegements normally appear.
 *
 * 4. The names "The Jakarta Project", "Commons", and "Apache Software
 *    Foundation" must not be used to endorse or promote products derived
 *    from this software without prior written permission. For written
 *    permission, please contact apache@apache.org.
 *
 * 5. Products derived from this software may not be called "Apache"
 *    nor may "Apache" appear in their names without prior written
 *    permission of the Apache Group.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED
 * WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 * OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED.  IN NO EVENT SHALL THE APACHE SOFTWARE FOUNDATION OR
 * ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF
 * USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT
 * OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 * ====================================================================
 *
 * This software consists of voluntary contributions made by many
 * individuals on behalf of the Apache Software Foundation.  For more
 * information on the Apache Software Foundation, please see
 * <http://www.apache.org/>.
 *
 * [Additional notices, if required by prior licensing conditions]
 *
 */

package org.apache.commons.httpclient;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.httpclient.auth.AuthScheme;
import org.apache.commons.httpclient.auth.AuthenticationException;
import org.apache.commons.httpclient.auth.CredentialsNotAvailableException;
import org.apache.commons.httpclient.auth.HttpAuthenticator;
import org.apache.commons.httpclient.auth.MalformedChallengeException;
import org.apache.commons.httpclient.params.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Handles the process of executing a method including authentication, redirection and retries.
 */
class HttpMethodDirector {

    /** Maximum number of redirects and authentications that will be followed */
    private static final int MAX_FORWARDS = 100;

    private static final Log LOG = LogFactory.getLog(HttpMethodDirector.class);

    private ConnectMethod connectMethod;
    
    private HttpState state;
	
    private HostConfiguration hostConfiguration;
    
    private HttpConnectionManager connectionManager;
    
    private HttpClientParams params;
    
    private HttpConnection conn;
    
    /** A flag to indicate if the connection should be released after the method is executed. */
    private boolean releaseConnection = false;

    /** Realms that we tried to authenticate to */
    private Set realms = null;

    /** Proxy Realms that we tried to authenticate to */
    private Set proxyRealms = null;

    /** Actual authentication realm */
    private String realm = null;

    /** Actual proxy authentication realm */
    private String proxyRealm = null;
    
    public HttpMethodDirector(
        final HttpConnectionManager connectionManager,
        final HostConfiguration hostConfiguration,
        final HttpClientParams params,
        final HttpState state
    ) {
        super();
        this.connectionManager = connectionManager;
        this.hostConfiguration = hostConfiguration;
        this.params = params;
        this.state = state;
    }
    
	
    /**
     * Executes the method associated with this method director.
     * 
     * @throws IOException
     * @throws HttpException
     */
    public void executeMethod(final HttpMethod method) throws IOException, HttpException {
        
        if (method == null)
        {
            throw new IllegalArgumentException("Method may not be null");
        }
        method.getParams().setDefaults(this.params);
        try {
            int forwardCount = 0; //protect from an infinite loop

            while (forwardCount++ < MAX_FORWARDS) {
                // on every retry, reset this state information.
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Execute loop try " + forwardCount);
                }

                // make sure the connection we have is appropriate
                if (this.conn != null && !hostConfiguration.hostEquals(this.conn)) {
                    this.conn.setLocked(false);
                    this.conn.releaseConnection();
                    this.conn = null;
                }
        
                // get a connection, if we need one
                if (this.conn == null) {
                    this.conn = connectionManager.getConnectionWithTimeout(
                        hostConfiguration,
                        this.params.getConnectionManagerTimeout() 
                    );
                    this.conn.setLocked(true);

                    realms = new HashSet();
                    proxyRealms = new HashSet();
            
                    addPreemtiveAuthenticationHeaders(method);
                }
                executeWithRetry(method);
                if (this.connectMethod != null) {
                    //CONNECT method failed. Bow out.
                    fakeResponse(method);
                    break;
                } else if (isRedirectNeeded(method)) {
                    //if the redirect is unsuccessful, return the statusCode
                    //otherwise, drop through the switch and try again.
                    if (!processRedirectResponse(method)) {
                        break;
                    }
                } else if (isAuthenticationNeeded(method)) {
                    //if the authentication is unsuccessful, return the statusCode
                    //otherwise, drop through the switch and try again.
                    if (!processAuthenticationResponse(method)) {
                        break;
                    }
                } else {
                    // nope, no retry needed, exit loop.
                    break;
                }

                // retry - close previous stream.  Caution - this causes
                // responseBodyConsumed to be called, which may also close the
                // connection.
                if (method.getResponseBodyAsStream() != null) {
                    method.getResponseBodyAsStream().close();
                }

            } //end of retry loop

            if (forwardCount >= MAX_FORWARDS) {
                LOG.error("Narrowly avoided an infinite loop in execute");
                throw new ProtocolException("Maximum redirects ("
                    + MAX_FORWARDS + ") exceeded");
            }

        } finally {
            if (this.conn != null) {
                this.conn.setLocked(false);
            }
            // If the response has been fully processed, return the connection
            // to the pool.  Use this flag, rather than other tests (like
            // responseStream == null), as subclasses, might reset the stream,
            // for example, reading the entire response into a file and then
            // setting the file as the stream.
            if (
                (releaseConnection || method.getResponseBodyAsStream() == null) 
                && this.conn != null
            ) {
                this.conn.releaseConnection();
            }
        }

    }
    
    private void applyDefaultCredentials(final HttpMethod method) {
        try {
            if (HttpAuthenticator.authenticateDefault(method, this.conn, state)) {
                LOG.debug("Default basic credentials applied");
            }
        } catch (AuthenticationException e) {
            // Log error and move on
            LOG.error(e.getMessage(), e);
        }
    }

    private void applyDefaultProxyCredentials(final HttpMethod method) {
        try {
            if (HttpAuthenticator.authenticateProxyDefault(method, this.conn, state)) {
                LOG.debug("Default basic proxy credentials applied");
            }
        } catch (AuthenticationException e) {
            // Log error and move on
            LOG.error(e.getMessage(), e);
        }
    }
    
    /**
     * Adds authentication headers if <code>authenticationPreemtive</code> has been set.
     * 
     * @see HttpClientParams#isAuthenticationPreemptive()
     */
    private void addPreemtiveAuthenticationHeaders(final HttpMethod method) {

        //pre-emptively add the authorization header, if required.
        if (this.params.isAuthenticationPreemptive()) {

            LOG.debug("Preemptively sending default basic credentials");
            applyDefaultCredentials(method);
            if (this.conn.isProxied()) {
                applyDefaultProxyCredentials(method);
            }
        }
    }
    
    /**
     * Executes a method with the current hostConfiguration.
     *
     * @throws IOException if an I/O (transport) error occurs. Some transport exceptions 
     * can be recovered from.
     * @throws HttpException  if a protocol exception occurs. Usually protocol exceptions 
     * cannot be recovered from.
     */
    private void executeWithRetry(final HttpMethod method) 
        throws IOException, HttpException {
        
        /** How many times did this transparently handle a recoverable exception? */
        int recoverableExceptionCount = 0;
        int execCount = 0;
        // TODO: how do we get requestSent?
        boolean requestSent = false;
        
        // loop until the method is successfully processed, the retryHandler 
        // returns false or a non-recoverable exception is thrown
        while (true) {
            execCount++;
            requestSent = false;

            if (LOG.isTraceEnabled()) {
                LOG.trace("Attempt number " + execCount + " to process request");
            }
            if (!this.conn.isOpen()) {
                // this connection must be opened before it can be used
                // This has nothing to do with opening a secure tunnel
                try {
                    this.conn.open();
                    if (this.conn.isProxied() && this.conn.isSecure() 
                    && !(method instanceof ConnectMethod)) {
                        // we need to create a secure tunnel before we can execute the real method
                        if (!executeConnect()) {
                            // abort, the connect method failed
                            return;
                        }
                    }
                } catch (IOException e) {
                    releaseConnection = true;
                    throw e;
                } catch (RuntimeException e) {
                    releaseConnection = true;
                    throw e;
                }
            }
            try {
                method.execute(state, this.conn);
                break;
            } catch (HttpRecoverableException httpre) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Closing the connection.");
                }
                this.conn.close();
                LOG.info("Recoverable exception caught when processing request");
                // update the recoverable exception count.
                recoverableExceptionCount++;
                
                // test if this method should be retried                
                MethodRetryHandler handler = method.getMethodRetryHandler();
                if (handler == null) {
                    handler = new DefaultMethodRetryHandler();
                }
                if (!handler.retryMethod(
                        method, 
                        this.conn, 
                        httpre, 
                        execCount, 
                        requestSent)
                ) {
                    LOG.warn(
                        "Recoverable exception caught but MethodRetryHandler.retryMethod() "
                        + "returned false, rethrowing exception"
                    );
                    // this connection can no longer be used, it has been closed
                    releaseConnection = true;
                    throw httpre;
                }
            }
        }
        
    }
    
    /**
     * Executes a ConnectMethod to establish a tunneled connection.
     * 
     * @return <code>true</code> if the connect was successful
     * 
     * @throws IOException
     * @throws HttpException
     */
    private boolean executeConnect() 
        throws IOException, HttpException {

        this.connectMethod = new ConnectMethod();
        this.connectMethod.getParams().setDefaults(this.params);
        
        int code;
        if (this.params.isAuthenticationPreemptive()) {
            applyDefaultProxyCredentials(this.connectMethod);
        }
        for (;;) {
            executeWithRetry(this.connectMethod);
            code = this.connectMethod.getStatusCode();
            if (code == HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED) {
                if (!processAuthenticationResponse(this.connectMethod)) {
                    break;
                }
            } else {
                break;
            }
            if (this.connectMethod.getResponseBodyAsStream() != null) {
                this.connectMethod.getResponseBodyAsStream().close();
            }
        }
        if ((code >= 200) && (code < 300)) {
            this.conn.tunnelCreated();
            // Drop the connect method, as it is no longer needed
            this.connectMethod = null;
            return true;
        } else {
            return false;
        }
    }

    /**
     * Fake response
     * @param method
     * @return
     */
    
    private void fakeResponse(final HttpMethod method)
        throws IOException, HttpException {
        // What is to follow is an ugly hack.
        // I REALLY hate having to resort to such
        // an appalling trick
        // The only feasible solution is to split monolithic
        // HttpMethod into HttpRequest/HttpResponse pair.
        // That would allow to execute CONNECT method 
        // behind the scene and return CONNECT HttpResponse 
        // object in response to the original request that 
        // contains the correct status line, headers & 
        // response body.
        LOG.debug("CONNECT failed, fake the response for the original method");
        // Pass the status, headers and response stream to the wrapped
        // method.
        // To ensure that the connection is not released more than once
        // this method is still responsible for releasing the connection. 
        // This will happen when the response body is consumed, or when
        // the wrapped method closes the response connection in 
        // releaseConnection().
        if (method instanceof HttpMethodBase) {
            ((HttpMethodBase) method).fakeResponse(
                this.connectMethod.getStatusLine(),
                this.connectMethod.getResponseHeaderGroup(),
                this.connectMethod.getResponseBodyAsStream()
            );
            this.connectMethod = null;
        } else {
            releaseConnection = true;
            LOG.warn(
                "Unable to fake response on method as it is not derived from HttpMethodBase.");
        }
    }
    
	/**
	 * Process the redirect response.
     * 
	 * @return <code>true</code> if the redirect was successful
	 */
	private boolean processRedirectResponse(final HttpMethod method) {

		//get the location header to find out where to redirect to
		Header locationHeader = method.getResponseHeader("location");
		if (locationHeader == null) {
			// got a redirect response, but no location header
			LOG.error("Received redirect response " + method.getStatusCode()
					+ " but no location header");
			return false;
		}
		String location = locationHeader.getValue();
		if (LOG.isDebugEnabled()) {
			LOG.debug("Redirect requested to location '" + location
					+ "'");
		}

		//rfc2616 demands the location value be a complete URI
		//Location       = "Location" ":" absoluteURI
		URI redirectUri = null;
		URI currentUri = null;

		try {
			currentUri = new URI(
				this.conn.getProtocol().getScheme(),
				null,
                this.conn.getHost(), 
                this.conn.getPort(), 
				method.getPath()
			);
			redirectUri = new URI(location, true);
			if (redirectUri.isRelativeURI()) {
				if (this.params.isParameterTrue(HttpClientParams.REJECT_RELATIVE_REDIRECT)) {
					LOG.warn("Relative redirect location '" + location + "' not allowed");
					return false;
				} else { 
					//location is incomplete, use current values for defaults
					LOG.debug("Redirect URI is not absolute - parsing as relative");
					redirectUri = new URI(currentUri, redirectUri);
				}
			}
		} catch (URIException e) {
			LOG.warn("Redirected location '" + location + "' is malformed");
			return false;
		}

		//invalidate the list of authentication attempts
		this.realms.clear();
		//remove exisitng authentication headers
		method.removeRequestHeader(HttpAuthenticator.WWW_AUTH_RESP); 
		//update the current location with the redirect location.
		//avoiding use of URL.getPath() and URL.getQuery() to keep
		//jdk1.2 comliance.
		method.setPath(redirectUri.getEscapedPath());
		method.setQueryString(redirectUri.getEscapedQuery());
        hostConfiguration.setHost(redirectUri);

		if (LOG.isDebugEnabled()) {
			LOG.debug("Redirecting from '" + currentUri.getEscapedURI()
				+ "' to '" + redirectUri.getEscapedURI());
		}

		return true;
	}

	/**
	 * Processes a response that requires authentication
	 *
	 * @param state the current state
	 * @param conn The connection
	 *
	 * @return <tt>true</tt> if the authentication challenge can be responsed to,
     *   (that is, at least one of the requested authentication scheme is supported, 
     *   and matching credentials have been found), <tt>false</tt> otherwise.
	 */
	private boolean processAuthenticationResponse(final HttpMethod method) {
		LOG.trace("enter HttpMethodBase.processAuthenticationResponse("
			+ "HttpState, HttpConnection)");

        boolean authenticated = false;
		int statusCode = method.getStatusCode();
		// handle authentication required
		Header[] challenges = null;
		Set realmsUsed = null;
        String host = null;
		switch (statusCode) {
			case HttpStatus.SC_UNAUTHORIZED:
				challenges = method.getResponseHeaders(HttpAuthenticator.WWW_AUTH);
				realmsUsed = realms;
                host = this.conn.getVirtualHost();
                if (host == null) {
                    host = this.conn.getHost();
                }
				break;
			case HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED:
                challenges = method.getResponseHeaders(HttpAuthenticator.PROXY_AUTH);
				realmsUsed = proxyRealms;
                host = this.conn.getProxyHost();
				break;
		}
		// if there was a header requesting authentication
		if (challenges.length > 0) {
			AuthScheme authscheme = null;
			try {
				authscheme = HttpAuthenticator.selectAuthScheme(challenges);
			} catch (MalformedChallengeException e) {
				if (LOG.isErrorEnabled()) {
					LOG.error(e.getMessage(), e);
				}
				return false;
			} catch (UnsupportedOperationException e) {
				if (LOG.isErrorEnabled()) {
					LOG.error(e.getMessage(), e);
				}
				return false;
			}
        
            StringBuffer buffer = new StringBuffer();
            buffer.append(host);
            buffer.append('#');
            buffer.append(authscheme.getID());
            String realm = buffer.toString();

            if (realmsUsed.contains(realm)) {
                if (LOG.isInfoEnabled()) {
                    buffer = new StringBuffer();
                    buffer.append("Already tried to authenticate with '");
                    buffer.append(authscheme.getRealm());
                    buffer.append("' authentication realm at ");
                    buffer.append(host);
                    buffer.append(", but still receiving: ");
                    buffer.append(method.getStatusLine().toString());
                    LOG.info(buffer.toString());
                }
                return false;
            } else {
                realmsUsed.add(realm);
            }

            method.removeRequestHeader(HttpAuthenticator.WWW_AUTH_RESP);
            method.removeRequestHeader(HttpAuthenticator.PROXY_AUTH_RESP);
			try {
				//remove preemptive header and reauthenticate
				switch (statusCode) {
					case HttpStatus.SC_UNAUTHORIZED:
						authenticated = HttpAuthenticator.authenticate(
							authscheme, method, this.conn, this.state);
						this.realm = authscheme.getRealm();
						break;
					case HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED:
						authenticated = HttpAuthenticator.authenticateProxy(
							authscheme, method, this.conn, this.state);
						this.proxyRealm = authscheme.getRealm();
						break;
				}
            } catch (CredentialsNotAvailableException e) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn(e.getMessage());
                }
                return false; // finished request
			} catch (AuthenticationException e) {
                if (LOG.isErrorEnabled()) {
                    LOG.error(e.getMessage(), e);
                }
                return false; // finished request
			}
			if (!authenticated) {
				// won't be able to authenticate to this challenge
				// without additional information
				LOG.debug("HttpMethodBase.execute(): Server demands "
						  + "authentication credentials, but none are "
						  + "available, so aborting.");
			} else {
				LOG.debug("HttpMethodBase.execute(): Server demanded "
						  + "authentication credentials, will try again.");
				// let's try it again, using the credentials
			}
		}

		return authenticated;
	}

    /**
     * Tests if the {@link HttpMethod method} requires a redirect to another location.
     * 
     * @param method HTTP method
     * 
     * @return boolean <tt>true</tt> if a retry is needed, <tt>false</tt> otherwise.
     */
	private boolean isRedirectNeeded(final HttpMethod method) {
		switch (method.getStatusCode()) {
			case HttpStatus.SC_MOVED_TEMPORARILY:
			case HttpStatus.SC_MOVED_PERMANENTLY:
			case HttpStatus.SC_SEE_OTHER:
			case HttpStatus.SC_TEMPORARY_REDIRECT:
				LOG.debug("Redirect required");
                if (method.getFollowRedirects()) {
                    return true;
                } else {
                    LOG.info("Redirect requested but followRedirects is "
                            + "disabled");
                    return false;
                }
			default:
				return false;
		} //end of switch
	}

    /**
     * Tests if the {@link HttpMethod method} requires authentication.
     * 
     * @param method HTTP method
     * 
     * @return boolean <tt>true</tt> if a retry is needed, <tt>false</tt> otherwise.
     */
    private boolean isAuthenticationNeeded(final HttpMethod method) {
        switch (method.getStatusCode()) {
            case HttpStatus.SC_UNAUTHORIZED:
            case HttpStatus.SC_PROXY_AUTHENTICATION_REQUIRED:
                LOG.debug("Authorization required");
                if (method.getDoAuthentication()) { //process authentication response
                    return true;
                } else { //let the client handle the authenticaiton
                    LOG.info("Redirect requested but doAuthentication is "
                            + "disabled");
                    return false;
                }
            default:
                return false;
        } //end of switch
    }

    /**
     * @return
     */
    public HostConfiguration getHostConfiguration() {
        return hostConfiguration;
    }

    /**
     * @return
     */
    public HttpState getState() {
        return state;
    }

    /**
     * @return
     */
    public HttpConnectionManager getConnectionManager() {
        return connectionManager;
    }

    /**
     * @return
     */
    public HttpParams getParams() {
        return this.params;
    }

}
