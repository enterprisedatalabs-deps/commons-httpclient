/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/multipart/Part.java,v 1.7 2003/01/28 22:25:31 jsdever Exp $
 * $Revision: 1.7 $
 * $Date: 2003/01/28 22:25:31 $
 *
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 2002-2003 The Apache Software Foundation.  All rights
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

package org.apache.commons.httpclient.methods.multipart;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.commons.httpclient.HttpConstants;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Abstract class for one Part of a multipart post object.
 *
 * @author <a href="mailto:mattalbright@yahoo.com">Matthew Albright</a>
 * @author <a href="mailto:jsdever@apache.org">Jeff Dever</a>
 * @author <a href="mailto:adrian@ephox.com">Adrian Sutton</a>
 * @author <a href="mailto:mbowler@GargoyleSoftware.com">Mike Bowler</a>
 *
 * @since 2.0
 */
public abstract class Part {

    /** Log object for this class. */
    private static final Log LOG = LogFactory.getLog(Part.class);

    //TODO: Make this configurable
    
    /** The boundary */
    private static final String BOUNDARY = "----------------314159265358979323846";
    
    /** The boundary as a byte array */
    private static final byte[] BOUNDARY_BYTES = HttpConstants.getBytes(BOUNDARY);
    
    /** Carriage return/linefeed */
    private static final String CRLF = "\r\n";
    
    /** Carriage return/linefeed as a byte array */
    protected static final byte[] CRLF_BYTES = HttpConstants.getBytes(CRLF);
    
    /** Extra characters */
    private static final String EXTRA = "--";
    
    /** Extra characters as a byte array */
    private static final byte[] EXTRA_BYTES = HttpConstants.getBytes(EXTRA);
    
    /**
     * Return the boundary string.
     * @return the boundary string
     */
    public static String getBoundary() {
        return BOUNDARY;
    }
    
    /**
     * Write the last boundary to the specified output stream
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    public static void sendLastBoundary(OutputStream out)
    throws IOException {
        LOG.trace("enter sendLastBoundary(OutputStream out)");
        out.write(EXTRA_BYTES);
        out.write(BOUNDARY_BYTES);
        out.write(EXTRA_BYTES);
        out.write(CRLF_BYTES);
    }
    
    /**
     * Return the length of the last boundary string
     * 
     * @return int The length of the last boundary string
     * @throws IOException If an IO problem occurs
     */
    public static int lengthOfLastBoundary() throws IOException {
        LOG.trace("enter lengthOfLastBoundary()");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        sendLastBoundary(out);
        
        return out.size();
    }
    
    /**
     * Return the name of this part.
     * @return String The name.
     */
    public abstract String getName();
    
    /**
     * Write the start to the specified output stream
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    protected void sendStart(OutputStream out) throws IOException {
        LOG.trace("enter sendStart(OutputStream out)");
        out.write(EXTRA_BYTES);
        out.write(BOUNDARY_BYTES);
        out.write(CRLF_BYTES);
    }
    
    /**
     * Return the length of the starting data
     * @return int The length of the data
     * @throws IOException If an IO problem occurs
     */
    protected int lengthOfStart() throws IOException {
        LOG.trace("enter lengthOfStart()");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        sendStart(out);
        return out.size();
    }
    
    /**
     * Write the header to the specified output stream
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    protected void sendHeader(OutputStream out) throws IOException {
        LOG.trace("enter sendHeader(OutputStream out)");
        String contentDisposition = "Content-Disposition: form-data; name=\"" 
            + getName() + "\"";
    
        out.write(HttpConstants.getBytes(contentDisposition));
    }
    
    /**
     * Return the length of the header
     * 
     * @return long The length.
     * @throws IOException If an IO problem occurs
     */
    protected int lengthOfHeader() throws IOException {
        LOG.trace("enter lengthOfHeader()");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        sendHeader(out);
        return (out.size());
    }
    
    
    /**
     * Write the end of the header to the output stream
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    protected void sendEndOfHeader(OutputStream out) throws IOException {
        LOG.trace("enter sendEndOfHeader(OutputStream out)");
        out.write(CRLF_BYTES);
        out.write(CRLF_BYTES);
    }
    
    /**
     * Return the length of the end of header
     * 
     * @return long The length.
     * @throws IOException If an IO problem occurs
     */
    protected int lengthOfEndOfHeader() throws IOException {
        LOG.trace("enter lengthOfEndOfHeader()");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        sendEndOfHeader(out);
        return out.size();
    }
    
    
    /**
     * Write the data to the specified output stream
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    protected abstract void sendData(OutputStream out) throws IOException;
    
    /**
     * Return the length of the main content
     * 
     * @return long The length.
     * @throws IOException If an IO problem occurs
     */
    protected abstract long lengthOfData() throws IOException;
    
    /**
     * Write the end data to the output stream.
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    protected void sendEnd(OutputStream out) throws IOException {
        LOG.trace("enter sendEnd(OutputStream out)");
        out.write(CRLF_BYTES);
    }
    
    /**
     * Return the length of the end data
     * 
     * @return long The length.
     * @throws IOException If an IO problem occurs
     */
    protected int lengthOfEnd() throws IOException {
        LOG.trace("enter lengthOfEnd()");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        sendEnd(out);
        return out.size();
    }
    
    /* The following 2 methods don't need to be final, but they DO need
     * to be overridden as a pair, and the only way to make sure of that
     * is to make sure they AREN'T overridden. 
     */

    /**
     * Write all the data to the output stream.
     * @param out The output stream
     * @throws IOException If an IO problem occurs.
     */
    public final void send(OutputStream out) throws IOException {
        LOG.trace("enter send(OutputStream out)");
        sendStart(out);
        sendHeader(out);
        sendEndOfHeader(out);
        sendData(out);
        sendEnd(out);
    }
    
    /**
     * Return the full length of all the data.
     * 
     * @return long The length.
     * @throws IOException If an IO problem occurs
     */
    public final long length() throws IOException {
        LOG.trace("enter length()");
        return lengthOfStart()
               + lengthOfHeader()
               + lengthOfEndOfHeader()
               + lengthOfData()
               + lengthOfEnd();
    }

    /**
     * Return a string representation of this object.
     * @return A string representation of this object.
     * @see java.lang.Object#toString()
     */    
    public String toString() {
        return this.getName();
    }
}
