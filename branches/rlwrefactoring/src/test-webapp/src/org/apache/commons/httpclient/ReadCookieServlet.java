package org.apache.commons.httpclient;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.http.Cookie;
import java.util.*;

public class ReadCookieServlet extends MultiMethodServlet {
    protected void genericService(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html>");
        out.println("<head><title>ReadCookieServlet: " + request.getMethod() + "</title></head>");
        out.println("<body>");
        out.println("<p>This is a response to an HTTP " + request.getMethod() + " request.</p>");
        out.println("<p><tt>Cookie: " + request.getHeader("Cookie") + "</tt></p>");
        Cookie[] cookies = request.getCookies();
        if(null != cookies) {
            for(int i=0;i<cookies.length;i++) {
                out.println("<tt>" + cookies[i].getName() + "=" + cookies[i].getValue() + "</tt><br>");
            }
        }
        out.println("</body>");
        out.println("</html>");
    }
}

