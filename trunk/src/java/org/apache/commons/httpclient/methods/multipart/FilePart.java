/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/multipart/FilePart.java,v 1.4 2002/11/05 17:50:22 jsdever Exp $
 * $Revision: 1.4 $
 * $Date: 2002/11/05 17:50:22 $
 * ====================================================================
 *
 * The Apache Software License, Version 1.1
 *
 * Copyright (c) 2002 The Apache Software Foundation.  All rights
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
 * 4. The names "The Jakarta Project", "HttpClient", and "Apache Software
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

import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.InvalidParameterException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


/**
 * This class implements a part of a Multipart post object that
 * consists of a file.  
 *
 * It makes every effort to not parse or store
 * any of the data in the file, in order to not munge a binary file,
 * and to not break if the file is huge.  Hence, use a simple byte
 * array, and just shove it down the OutputStream.
 *
 * @author <a href="mailto:mattalbright@yahoo.com">Matthew Albright</a>
 * @author <a href="mailto:jsdever@apache.org">Jeff Dever</a>
 * @author <a href="mailto:adrian@ephox.com">Adrian Sutton</a>
 * 
 * @since 2.0
 *
 */
public class FilePart extends Part {

    /** Log object for this class. */
    private static final Log log = LogFactory.getLog(FilePart.class);

    //TODO: make this configurable
    static int MAX_BUFF_SIZE = 1 * 1024 * 1024;  // 1 MiBs
    
    private File file;
    private InputStream fileStream;
    private String fileName;    
    private long fileLength;
    
    private String name;
    private int buff_size;

    private byte[] dataBuf = null;
    private boolean bufferData = true;
    private boolean markSupported = false;
        
    /**
     * Constructor.
     *
     * @param name
     * @param file the file to post
     *
     * @throws FileNotFoundException if the <i>file</i> is not is normal
     * file or if it is not readable.
     */
    public FilePart(String name, File file) 
    throws FileNotFoundException {
        
        // We create the input stream straight from the file later on.
        this( name, null, file.getName(), file.length() );

        if (! file.isFile()) {
            throw new FileNotFoundException("File is not a normal file.");
        }
    
        if (! file.canRead()) {
            throw new FileNotFoundException("File is not readable.");
        }

        this.file = file;
        this.bufferData = false;
            
    }
    
    /**
     * FilePart Constructor.  This constructor should generally be
     * avoided in favour of FilePart(String, java.io.File) as
     * using an InputStream requires data to be buffered in RAM in case
     * it needs to be resent.
     *
     * @param name the name for this part
     * @param fileInputStream an input stream for reading the file content
     * @param fileName the name of the file
     * @param fileLength the number of bytes contained in the file
     * @see #getBufferData()
     * @see #setBufferData(boolean)
     */
    public FilePart(
        String name, 
        InputStream fileInputStream, 
        String fileName, 
        long fileLength
    ) {

        if ( fileLength < 0 ) {
            throw new InvalidParameterException( "fileLength must be >= 0." );   
        }

        this.name = name;
        this.fileStream = fileInputStream;
        this.fileName = fileName;
        this.fileLength = fileLength;
        // We need to cast fileLength to an int to call mark(int) on the
        // input stream, so we must ensure that the file length will fit
        // into an int before trying to use mark and reset.
        if (fileInputStream != null) {
            this.markSupported = fileInputStream.markSupported() &&
                fileLength <= Integer.MAX_VALUE;
            this.bufferData = !markSupported;
        }
    }
        
    protected void sendHeader(OutputStream out) 
    throws IOException {
        log.trace("enter sendHeader(OutputStream out)");
        super.sendHeader(out);
        sendFilename(out);
        sendContentType(out);
    }
    
    protected void sendFilename(OutputStream out) 
    throws IOException {
        log.trace("enter sendFilename(OutputStream out)");
        String filename = "; filename=\"" + fileName + "\"";
        out.write(filename.getBytes());
    }

    
    protected void sendContentType(OutputStream out) 
    throws IOException {
        log.trace("enter sendContentType(OutputStream out)");
        out.write(CRLF_bytes);
        out.write("Content-Type: application/octet-stream".getBytes());
    }    

    public String getName() { 
        return name; 
    }
    
    protected void sendData(OutputStream out) 
    throws IOException {
        log.trace("enter sendData(OutputStream out)");
        
        byte[] buff;
        
        if ( lengthOfData() == 0 ) {
            
            // this file contains no data, so there is nothing to send.
            // we don't want to create a zero length buffer as this will
            // cause an infinite loop when reading.
            log.debug("No data to send.");
            return;
            
        } else if (lengthOfData() > MAX_BUFF_SIZE) {
            buff = new byte[MAX_BUFF_SIZE];
        } else {
            buff = new byte[(new Long(lengthOfData())).intValue()];
        }
        
        InputStream is = fileStream;
        if (markSupported) {
            fileStream.mark((int)fileLength);
        }
        if (file != null) {
            is = new FileInputStream(file);
            dataBuf = null;
        }
        if (dataBuf != null) {
            // Send the buffered data from a previous send.
            out.write(dataBuf, 0, dataBuf.length);
        } else {
            int len;
            ByteArrayOutputStream bufferStream = null;
            if (bufferData) {
                bufferStream = new ByteArrayOutputStream();
            }
            while ((len = is.read(buff)) != -1) {
                out.write(buff, 0, len);
                if (bufferData) {
                    bufferStream.write(buff, 0, len);
                }
            }
            if (bufferData) {
                dataBuf = bufferStream.toByteArray();
            }
            if (markSupported) {
                fileStream.reset();
            }
        }
        if (file != null) {
            is.close();
        }
    }
    
    protected long lengthOfData() 
    throws IOException {
        return fileLength;
    }    

    /** 
     * Sets whether or not to buffer the data from the input stream so
     * that it can be resent if nessecary during the connection.  Note
     * that this has no effect if this FilePart was constructed from a
     * File object as a new FileInputStream will always be opened for
     * each request.
     * 
     * @param bufferData true if the data should be buffered in memory.
     * @see #getBufferData()
     */
    public void setBufferData(boolean bufferData) {
        log.trace("enter setBufferData(boolean bufferData)");
        this.bufferData = bufferData;
    }

    /** 
     * Returns whether or not data from the input stream is buffered in
     * memory for this FilePart.
     * 
     * @return true if the data will be buffered in memory.
     * @see #setBufferData(boolean)
     */
    public boolean getBufferData() {
        return bufferData && file == null;
    }
}

