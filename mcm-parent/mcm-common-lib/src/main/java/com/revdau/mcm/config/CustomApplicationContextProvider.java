package com.revdau.mcm.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CustomApplicationContextProvider {

    private static ApplicationContext context;

    @EventListener
    public void handleContextRefresh(ContextRefreshedEvent event) {
        context = event.getApplicationContext();
    }

    public static ApplicationContext getApplicationContext() {
        return context;
    }
}
