package com.jeus.ejb2;
import jakarta.ejb.EJBHome;
import java.rmi.RemoteException;
import jakarta.ejb.CreateException;

public interface HelloWorldHome2 extends EJBHome {
    HelloWorld2 create() throws RemoteException, CreateException;
}