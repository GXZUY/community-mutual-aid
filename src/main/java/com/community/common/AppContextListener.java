package com.community.common;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * 应用生命周期监听器：关闭时释放连接池。
 * 注册在 web.xml 的 <listener> 中。
 */
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().log("community-aid 启动");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DBUtil.shutdown();
        sce.getServletContext().log("community-aid 关闭，连接池已释放");
    }
}
