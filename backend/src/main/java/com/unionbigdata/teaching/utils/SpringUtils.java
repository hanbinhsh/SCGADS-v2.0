package com.unionbigdata.teaching.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringUtils implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringUtils.context = applicationContext;
    }

    public static <T> T getBean(Class<T> clazz) {
        if (context == null) {
            throw new IllegalStateException("Spring ApplicationContext 尚未初始化完成");
        }
        return context.getBean(clazz);
    }

    public static Object getBean(String name) {
        if (context == null) {
            throw new IllegalStateException("Spring ApplicationContext 尚未初始化完成");
        }
        return context.getBean(name);
    }
}
