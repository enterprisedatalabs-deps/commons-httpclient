/*
 * $Header: /home/jerenkrantz/tmp/commons/commons-convert/cvs/home/cvs/jakarta-commons//httpclient/src/java/org/apache/commons/httpclient/Header.java,v 1.2.2.5 2001/08/23 21:24:04 rwaldhoff Exp $
 * $Revision: 1.2.2.5 $
 * $Date: 2001/08/23 21:24:04 $
 * ====================================================================
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

package org.apache.commons.httpclient;

import java.io.IOException;
import java.util.*;
import java.security.Principal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * An HTTP header.
 *
 * @author <a href="mailto:remm@apache.org">Remy Maucherat</a>
 */
public class Header extends NameValuePair {

    // ----------------------------------------------------------- Constructors

    /**
     * Default constructor.
     */
    public Header() {
        this(null,null);
    }

    /**
     * Constructor.
     * @param name the header name
     * @param name the header value
     */
    public Header(String name, String value) {
        super(name, value);
    }

    // --------------------------------------------------------- Public Methods

    /**
     * Get a {@link String} representation of me, suitable
     * for use in an HTTP head.
     */
    public String toExternalForm() {
        return ((null == name ? "" : name) +
                ": " +
                (null == value ? "" : value) +
                "\r\n");
    }

    /**
     * Returns a {@link String} representation of me.
     * @see #toExternalForm
     */
    public String toString() {
        return toExternalForm();
    }

    /**
     * Returns an array of {@link HeaderElement}s
     * constructed from my value.
     * @see HeaderElement#parse
     */
    public HeaderElement[] getValues() throws HttpException {
        return HeaderElement.parse(getValue());
    }

}
