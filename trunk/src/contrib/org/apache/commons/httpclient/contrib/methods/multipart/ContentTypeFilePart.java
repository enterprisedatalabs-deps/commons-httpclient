/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/contrib/org/apache/commons/httpclient/contrib/methods/multipart/ContentTypeFilePart.java,v 1.1 2003/06/26 10:27:56 adrian Exp $
 * $Revision: 1.1 $
 * $Date: 2003/06/26 10:27:56 $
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

package org.apache.commons.httpclient.contrib.methods.multipart;

import java.io.File;
import java.io.FileNotFoundException;

import org.apache.commons.httpclient.methods.multipart.FilePart;
import org.apache.commons.httpclient.methods.multipart.PartSource;

/** A simple extension to {@link FilePart} that automatically determines the content type
 * of the file.
 * 
 * @author <a href="mailto:adrian@intencha.com">Adrian Sutton</a>
 * @version $Revision $
 * 
 * DISCLAIMER: HttpClient developers DO NOT actively support this component.
 * The component is provided as a reference material, which may be inappropriate
 * to be used without additional customization.
 */
public class ContentTypeFilePart extends FilePart {

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param partSource the source for this part
     * @param charset the charset encoding for this part.
     */
    public ContentTypeFilePart(String name, PartSource partSource, String charset) {
        super(name, partSource, ContentType.get(partSource.getFileName()), charset);
    }

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param partSource the source for this part
     */
    public ContentTypeFilePart(String name, PartSource partSource) {
        this(name, partSource, null);
    }

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param file the file to post
     * @throws FileNotFoundException if the file does not exist
     */
    public ContentTypeFilePart(String name, File file) throws FileNotFoundException {
        this(name, file, null);
    }

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param file the file to post
     * @param charset the charset encoding for the file
     * @throws FileNotFoundException
     */
    public ContentTypeFilePart(String name, File file, String charset)
        throws FileNotFoundException {
        super(name, file, ContentType.get(file), charset);
    }

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param fileName the file name
     * @param file the file to post
     * @throws FileNotFoundException if the file does not exist
     */
    public ContentTypeFilePart(String name, String fileName, File file)
        throws FileNotFoundException {
        super(name, fileName, file, ContentType.get(fileName), null);
    }

    /**
     * ContentTypeFilePart constructor.
     * 
     * @param name the name of the part
     * @param fileName the file name
     * @param file the file to post
     * @param charset the charset encoding for the file
     * @throws FileNotFoundException if the file does not exist
     */
    public ContentTypeFilePart(String name, String fileName, File file,
        String charset) throws FileNotFoundException {
        super(name, fileName, file, ContentType.get(file), charset);
    }
}
