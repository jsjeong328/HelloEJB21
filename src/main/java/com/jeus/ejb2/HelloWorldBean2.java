package com.jeus.ejb2;
import jakarta.ejb.SessionBean;
import jakarta.ejb.SessionContext;

public class HelloWorldBean2 implements SessionBean {
    public String sayHello() { return "Hello from EJB 2 (JDK 8 - javax)!"; }
    public void ejbCreate() {}
    public void setSessionContext(SessionContext ctx) {}
    public void ejbRemove() {}
    public void ejbActivate() {}
    public void ejbPassivate() {}
}
