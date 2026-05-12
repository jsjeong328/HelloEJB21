package com.jeus.servlet;

import jakarta.ejb.EJBMetaData;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import javax.naming.*;

import com.jeus.ejb2.HelloWorld2;
import com.jeus.ejb2.HelloWorldHome2;

import java.io.*;
import java.util.Hashtable;

public class HelloServlet2 extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String providerUrl = req.getParameter("url");
        // 기본값 설정 (포트 등은 환경에 맞춰 조절)
        if (providerUrl == null || providerUrl.isEmpty()) providerUrl = "localhost:19736";

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<html><body><h2>EJB 2 Client (JDK 8 - javax)</h2>");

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
        out.println("<input type='submit' value='Call EJB 2'></form>");

        try {
            Hashtable env = new Hashtable();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "jeus.jndi.JNSContextFactory");
            env.put(Context.PROVIDER_URL, providerUrl);
            env.put(Context.SECURITY_PRINCIPAL, "jeus");
            env.put(Context.SECURITY_CREDENTIALS, "jeus");

            InitialContext ctx = new InitialContext(env);

            // EJB 2 Lookup 및 Create
            HelloWorldHome2 home = (HelloWorldHome2) ctx.lookup("HelloWorld2");
            HelloWorld2 ejb = home.create();

            out.println("<h3 style='color:blue;'>Result: " + ejb.sayHello() + "</h3>");

            // --- 2. 신규 로직: Metadata Serialization 검증 (메소드 호출) ---
            out.println("<fieldset><legend><b>RMIEJBMetaDataImpl Test</b></legend>");
            testEJBMetaData(home, out);
            out.println("</fieldset>");

            ctx.close();
        } catch (Exception e) {
            out.println("<hr><b style='color:red;'>Call Failed:</b>");
            out.println("<pre style='color:red; background:#fff5f5; border:1px solid #ffcccc;'>");
            e.printStackTrace(out);
            out.println("</pre>");
        }
        out.println("</body></html>");
    }

    /**
     * RMIEJBMetaDataImpl의 직렬화, 복구 로직 및 클래스 로딩을 검증하는 별도 메소드
     */
    private void testEJBMetaData(HelloWorldHome2 home, PrintWriter out) {
        try {
            // 1. 메타데이터 추출
            EJBMetaData metaData = home.getEJBMetaData();
            out.println("1. Metadata acquired: " + metaData.getClass().getName() + "<br>");

            // 2. 직렬화 (writeObject 수행)
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(metaData);
            byte[] serialized = bos.toByteArray();
            out.println("2. Serialization complete (" + serialized.length + " bytes)<br>");

            // 3. 역직렬화 (readObject 수행)
            ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
            ObjectInputStream ois = new ObjectInputStream(bis);
            EJBMetaData deserializedMeta = (EJBMetaData) ois.readObject();
            out.println("3. Deserialization complete (Fields are currently unresolved)<br>");

            // --- 신규 검증: Class Loading 및 Interface 확인 ---
            out.println("<h4>4. Class Loading Verification</h4>");

            // getHomeInterfaceClass() 호출 시 내부적으로 ensureResolved()가 실행됨
            Class homeClass = deserializedMeta.getHomeInterfaceClass();
            Class remoteClass = deserializedMeta.getRemoteInterfaceClass();

            out.println("<ul>");
            out.println("<li>Home Interface: <b>" + homeClass.getName() + "</b></li>");
            out.println("<li>Remote Interface: <b>" + remoteClass.getName() + "</b></li>");

            // 실제 타입과 일치하는지 비교
            boolean isHomeMatch = homeClass.equals(HelloWorldHome2.class);
            boolean isRemoteMatch = remoteClass.equals(HelloWorld2.class);

            out.println("<li>Home Class Match: <b style='color:" + (isHomeMatch ? "blue" : "red") + "'>" + isHomeMatch + "</b></li>");
            out.println("<li>Remote Class Match: <b style='color:" + (isRemoteMatch ? "blue" : "red") + "'>" + isRemoteMatch + "</b></li>");
            out.println("</ul>");

            // 5. 최종 복구 및 재호출
            out.println("<h4>5. Final EJB Call from Metadata</h4>");
            HelloWorldHome2 recoveredHome = (HelloWorldHome2) deserializedMeta.getEJBHome();
            HelloWorld2 ejbFromMeta = recoveredHome.create();

            out.println("<p style='color:green; border-left:4px solid green; padding-left:10px;'>");
            out.println("<b>Result:</b> " + ejbFromMeta.sayHello() + "</p>");

        } catch (Exception e) {
            out.println("<p style='color:red; font-weight:bold;'>Metadata Test Failed!</p>");
            out.println("<pre style='color:red; background:#fff5f5; padding:10px;'>");
            e.printStackTrace(out);
            out.println("</pre>");
        }
    }
}