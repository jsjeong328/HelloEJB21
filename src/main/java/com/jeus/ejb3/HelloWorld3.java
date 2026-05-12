package com.jeus.ejb3;

import jakarta.ejb.Remote;

@Remote
public interface HelloWorld3 {
    String sayHello();
}