/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/methods/InputStreamRequestEntity.java,v 1.1 2004/04/28 02:23:17 mbecke Exp $
 * $Revision: 1.1 $
 * $Date: 2004/04/28 02:23:17 $
 *
 * ====================================================================
 *
 *  Copyright 2004 The Apache Software Foundation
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
 * [Additional notices, if required by prior licensing conditions]
 *
 */
package org.apache.commons.httpclient.methods;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A RequestEntity that contains an InputStream.
 */
public class InputStreamRequestEntity implements RequestEntity {

    private static final Log LOG = LogFactory.getLog(InputStreamRequestEntity.class);
    
    private long contentLength = EntityEnclosingMethod.CONTENT_LENGTH_AUTO;
    
    private InputStream content = null;

    /** The buffered request body, if any. */
    private byte[] buffer = null;

    /**
     * Creates a new InputStreamRequestEntity with no content.
     */
    public InputStreamRequestEntity() {
    }

    /**
     * Buffers request body input stream.
     */
    private void bufferContent() {

        if (this.buffer != null) {
            // Already been buffered
            return;
        }
        if (this.content != null) {
            try {
                ByteArrayOutputStream tmp = new ByteArrayOutputStream();
                byte[] data = new byte[4096];
                int l = 0;
                while ((l = this.content.read(data)) >= 0) {
                    tmp.write(data, 0, l);
                }
                this.buffer = tmp.toByteArray();
                this.content = null;
                this.contentLength = buffer.length;
            } catch (IOException e) {
                LOG.error(e.getMessage(), e);
                this.buffer = null;
                this.content = null;
                this.contentLength = 0;
            }
        }
    }
    
    /**
     * Tests if this method is repeatable.  Only <code>true</code> if the content has been
     * buffered.
     * 
     * @see #getContentLength()
     * @see #setContentLength(long)
     */
    public boolean isRepeatable() {
        return content != null;
    }

    /* (non-Javadoc)
     * @see org.apache.commons.httpclient.RequestEntity#writeRequest(java.io.OutputStream)
     */
    public void writeRequest(OutputStream out) throws IOException {
        
        if (content != null) {
            byte[] tmp = new byte[4096];
            int total = 0;
            int i = 0;
            while ((i = content.read(tmp)) >= 0) {
                out.write(tmp, 0, i);
                total += i;
            }        
        } else if (buffer != null) {
            out.write(buffer);
        } else {
            throw new IllegalStateException("Content must be set before entity is written");
        }
    }

    /**
     * Gets the content length.  If the content length has not been set, the content will be
     * buffered to determine the actual content length.
     * 
     * @see #setContentLength(long)
     */
    public long getContentLength() {
        if (contentLength == EntityEnclosingMethod.CONTENT_LENGTH_AUTO && buffer == null) {
            bufferContent();
        }
        return contentLength;
    }

    /**
     * Sets the content length.
     * 
     * @param contentLength The content size in bytes or any of 
     * {@link EntityEnclosingMethod#CONTENT_LENGTH_AUTO CONTENT_LENGTH_AUTO},
     * {@link EntityEnclosingMethod#CONTENT_LENGTH_CHUNKED CONTENT_LENGTH_CHUNKED}. If the number 
     * of bytes or <code>CONTENT_LENGTH_CHUNKED</code> is specified the content will not be 
     * buffered when {@link #getContentLength()} is called.
     */
    public void setContentLength(long contentLength) {
        this.contentLength = contentLength;
    }

    /**
     * @return Returns the content.
     */
    public InputStream getContent() {
        return content;
    }

    /**
     * @param inputStream The content to set.
     */
    public void setContent(InputStream inputStream) {
        this.content = inputStream;
    }

}
