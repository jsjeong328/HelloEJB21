package com.jeus.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import javax.naming.*;

import com.jeus.ejb3.HelloWorld3;

import java.io.*;
import java.util.Hashtable;

public class HelloServlet3 extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String providerUrl = req.getParameter("url");
        if (providerUrl == null || providerUrl.isEmpty()) providerUrl = "localhost:19736";

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<html><body><h2>EJB 3 Client (JDK 8 - javax)</h2>");

        // 1. PROVIDER URL 확인 출력
        out.println("<div style='background-color:#f4f4f4; padding:10px; border:1px solid #ccc;'>");
        out.println("<strong>Current Provider URL:</strong> <span style='color:green;'>" + providerUrl + "</span>");
        out.println("</div><br>");

        // 2. IIOP 프로토콜 확인 로직
        if (providerUrl.toLowerCase().startsWith("iiop://")) {
            out.println("<div style='color:white; background-color:darkblue; padding:5px; margin-bottom:10px;'>");
            out.println("<b>[CHECK] IIOP Protocol detected and applied.</b>");
            out.println("</div>");
        }

        out.println("<form>Provider URL: <input type='text' name='url' size='40' value='"+providerUrl+"'>");
        out.println("<input type='submit' value='Call EJB 3'></form>");

        try {
            Hashtable env = new Hashtable();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "jeus.jndi.JNSContextFactory");
            env.put(Context.PROVIDER_URL, providerUrl);
            env.put(Context.SECURITY_PRINCIPAL, "jeus");
            env.put(Context.SECURITY_CREDENTIALS, "jeus");

            InitialContext ctx = new InitialContext(env);

            // PortableRemoteObject 없이 직접 캐스팅
            HelloWorld3 ejb = (HelloWorld3) ctx.lookup("HelloWorld3");

            out.println("<h3 style='color:green;'>Result: " + ejb.sayHello() + "</h3>");
            ctx.close();
        } catch (Exception e) {
            out.println("<hr><b style='color:red;'>Call Failed:</b>");
            out.println("<pre style='color:red; background:#fff5f5; border:1px solid #ffcccc;'>");
            e.printStackTrace(out);
            out.println("</pre>");
        }
        out.println("</body></html>");
    }
}