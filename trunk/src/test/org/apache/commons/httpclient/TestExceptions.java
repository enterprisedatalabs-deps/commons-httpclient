/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/test/org/apache/commons/httpclient/TestExceptions.java,v 1.2 2003/08/05 19:29:30 olegk Exp $
 * $Revision: 1.2 $
 * $Date: 2003/08/05 19:29:30 $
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
 */
package org.apache.commons.httpclient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * 
 * @author <a href="mailto:laura@lwerner.org">Laura Werner</a>
 */
public class TestExceptions extends TestCase
{

    // ------------------------------------------------------------ Constructor
    public TestExceptions(String testName) {
        super(testName);
    }

    // ------------------------------------------------------------------- Main
    public static void main(String args[]) {
        String[] testCaseName = { TestChallengeParser.class.getName() };
        junit.textui.TestRunner.main(testCaseName);
    }

    // ------------------------------------------------------- TestCase Methods

    public static Test suite() {
        return new TestSuite(TestChallengeParser.class);
    }

    /** Make sure that you can retrieve the "cause" from an HttpException */
    public void testGetCause() {
        
        Exception aCause = new IOException("the cause");
        
        try {
            throw new HttpException("http exception", aCause);
        }
        catch (HttpException e) {
            assertEquals("Retrieve cause from caught exception", e.getCause(), aCause);
        }
    }
    
    /** Make sure HttpConnection prints its stack trace to a PrintWriter properly */
    public void testStackTraceWriter() {
        
        Exception aCause = new IOException("initial exception");
        try {
            throw new HttpException("http exception", aCause);
        }
        catch (HttpException e) {
            // Get the stack trace printed into a string
            StringWriter stringWriter = new StringWriter();
            PrintWriter  writer = new PrintWriter(stringWriter);
            e.printStackTrace(writer);
            writer.flush();
            String stackTrace = stringWriter.toString();
            
            // Do some validation on what got printed
            validateStackTrace(e, stackTrace);
        }
    }
    
    /** Make sure HttpConnection prints its stack trace to a PrintStream properly */
    public void testStackTraceStream() {
        
        Exception aCause = new IOException("initial exception");
        try {
            throw new HttpException("http exception", aCause);
        }
        catch (HttpException e) {
            // Get the stack trace printed into a string
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
            PrintStream  stream = new PrintStream(byteStream);
            e.printStackTrace(stream);
            stream.flush();
            String stackTrace = byteStream.toString();  // Assume default charset
            
            // Do some validation on what got printed
            validateStackTrace(e, stackTrace);
        }
    }
    
    /**
     * Make sure an HttpException stack trace has the right info in it.
     * This doesn't bother parsing the whole thing, just does some sanity checks.
     */
    private void validateStackTrace(HttpException exception, String stackTrace) {
        assertTrue("Starts with exception string", stackTrace.startsWith(exception.toString()));
        
        Throwable cause = exception.getCause();
        if (cause != null) {
            assertTrue("Contains 'cause'", stackTrace.toLowerCase().indexOf("cause") != -1);
            assertTrue("Contains cause.toString()", stackTrace.indexOf(cause.toString()) != -1);
        }
    }
}
