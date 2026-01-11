package com.scu.ipin.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppLifecycleListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Application started");
        // 可以在这里初始化一些资源
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Application shutdown");
        // 可以在这里释放资源
    }
}