package org.apache.commons.httpclient;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.util.*;

public class RedirectServlet extends MultiMethodServlet {
    protected void genericService(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String to = null;
        if(null != request.getParameter("loop")) {
            to = HttpUtils.getRequestURL(request).append("?").append(request.getQueryString()).toString();
        } else {
            to = request.getParameter("to");
        }
        if(null == to) {
            to = "/";
        }
        response.sendRedirect(to);
    }
}

