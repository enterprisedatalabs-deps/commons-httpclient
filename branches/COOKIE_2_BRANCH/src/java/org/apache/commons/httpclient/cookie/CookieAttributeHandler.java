package org.apache.commons.httpclient.cookie;

import org.apache.commons.httpclient.Cookie;

/**
 * Ths interface represents a cookie attribute handler responsible
 * for parsing, validating, matching and formatting a specific
 * cookie attribute, such as path, domain, port, etc.
 *
 * Different cookie specifications can provide a specific
 * implementation for this class based on their cookie handling
 * rules.
 *
 * @author jain.samit@gmail.com (Samit Jain)
 */
public interface CookieAttributeHandler {

  /**
   * Parse the given cookie attribute value and update the corresponding
   * {@link org.apache.commons.httpclient.Cookie} property.
   *
   * @param cookie {@link org.apache.commons.httpclient.Cookie} to be updated
   * @param value cookie attribute value from the cookie response header
   */
  public void parse(Cookie cookie, String value)
          throws MalformedCookieException;

  /**
   * Peforms cookie validation for the given attribute value.
   *
   * @param cookie {@link org.apache.commons.httpclient.Cookie} to validate
   * @param value specific property of the host the cookie was received from.
   * @throws MalformedCookieException if cookie validation fails for this attribute
   */
  public void validate(Cookie cookie, String value)
          throws MalformedCookieException;

  /**
   * Matches the given value (property of the destination host where request is being
   * submitted) with the corresponding cookie attribute.
   *
   * @param cookie {@link org.apache.commons.httpclient.Cookie} to match
   * @param value specific property of the destination host
   * @return <tt>true</tt> if the match is successful; <tt>false</tt> otherwise
   */
  public boolean match(Cookie cookie, String value);

  /**
   * Format the cookie attribute suitable for sending in a cookie request header and
   * append it to the given buffer.
   *
   * @param buffer the string buffer to use for output
   * @param cookie {@link org.apache.commons.httpclient.Cookie} to get the attribute
   *        from.
   */
  public void format(StringBuffer buffer, Cookie cookie);
}
