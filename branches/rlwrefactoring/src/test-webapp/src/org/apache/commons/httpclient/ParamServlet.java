package org.apache.commons.httpclient;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.util.*;

public class ParamServlet extends HttpServlet {
    protected void genericService(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html>");
        out.println("<head><title>Param Servlet: " + request.getMethod() + "</title></head>");
        out.println("<body>");

        out.println("<p>This is a response to an HTTP " + request.getMethod() + " request.</p>");

        out.print("<p>QueryString=");
        if(null == request.getQueryString()) {
            out.print("null");
        } else {
            out.print("\"" + request.getQueryString() + "\"");
        }
        out.println("</p>");

        out.println("<p>Parameters</p>");
        Enumeration enum = request.getParameterNames();
        while(enum.hasMoreElements()) {
            String name = (String)(enum.nextElement());
            String[] values = request.getParameterValues(name);
            if(null == values || values.length < 1) {
                out.println("name=\"" + name + "\";value=null<br>");
            } else {
                for(int i=0;i<values.length;i++) {
                    if(null == values[i]) {
                        out.println("name=\"" + name + "\";value=null<br>");
                    } else {
                        out.println("name=\"" + name + "\";value=\"" + values[i] + "\"<br>");
                    }
                }
            }

        }

        out.println("</body>");
        out.println("</html>");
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

