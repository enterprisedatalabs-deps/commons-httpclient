package org.apache.commons.httpclient;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.util.*;

public class BasicAuthServlet extends HttpServlet {
    // rather then make this servlet depend upon a base64 impl,
    // we'll just hard code some base65 encodings
    private static final HashMap creds = new HashMap();
    static {
        creds.put("dW5hbWU6cGFzc3dk","uname:passwd");
        creds.put("amFrYXJ0YTpjb21tb25z","jakarta:commons");
        creds.put("amFrYXJ0YS5hcGFjaGUub3JnL2NvbW1vbnM6aHR0cGNsaWVudA==","jakarta.apache.org/commons:httpclient");
    }

    protected void genericService(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String auth = request.getHeader("authorization");
        if(null == auth) {
            response.setStatus(response.SC_UNAUTHORIZED);
            response.addHeader("www-authenticate","Basic realm=\"BasicAuthServlet\"");
            PrintWriter out = response.getWriter();
            response.setContentType("text/html");
            out.println("<html>");
            out.println("<head><title>BasicAuth Servlet: " + request.getMethod() + "</title></head>");
            out.println("<body>");
            out.println("<p>This is a response to an HTTP " + request.getMethod() + " request.</p>");
            out.println("<p>Not authorized.</p>");
            out.println("</body>");
            out.println("</html>");
        } else {
            String role = (String)(creds.get(auth.substring("basic ".length(),auth.length())));
            if(null == role) {
                response.setStatus(response.SC_UNAUTHORIZED);
                response.addHeader("www-authenticate","Basic realm=\"BasicAuthServlet\"");
                PrintWriter out = response.getWriter();
                response.setContentType("text/html");
                out.println("<html>");
                out.println("<head><title>BasicAuth Servlet: " + request.getMethod() + "</title></head>");
                out.println("<body>");
                out.println("<p>This is a response to an HTTP " + request.getMethod() + " request.</p>");
                out.println("<p>Not authorized. \"" + auth + "\" not recognized.</p>");
                out.println("</body>");
                out.println("</html>");
            } else {
                response.setContentType("text/html");
                PrintWriter out = response.getWriter();
                out.println("<html>");
                out.println("<head><title>BasicAuth Servlet: " + request.getMethod() + "</title></head>");
                out.println("<body>");
                out.println("<p>This is a response to an HTTP " + request.getMethod() + " request.</p>");
                out.println("<p>You have authenticated as \"" + role + "\"</p>");
                out.println("</body>");
                out.println("</html>");
            }
        }

    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        genericService(request,response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        genericService(request,response);
    }

    public void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        genericService(request,response);
    }

    public void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        genericService(request,response);
    }
}

