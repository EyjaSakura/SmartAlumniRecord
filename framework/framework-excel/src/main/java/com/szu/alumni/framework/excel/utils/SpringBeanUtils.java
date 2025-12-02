package com.szu.alumni.framework.excel.utils;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 10:47
 */

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring Bean工具类
 */
@Component
public class SpringBeanUtils implements ApplicationContextAware {
    // 静态持有Spring上下文（容器启动时注入）
    private static ApplicationContext applicationContext;

    /**
     * Spring容器启动时自动调用，注入上下文
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringBeanUtils.applicationContext = applicationContext;
    }

    /**
     * 静态方法：获取Bean（支持类型获取，无则返回null）
     */
    public static <T> T getBean(Class<T> clazz) {
        if (applicationContext == null) {
            return null;
        }
        try {
            return applicationContext.getBean(clazz);
        } catch (BeansException e) {
            // 获取不到Bean时返回null，不抛异常（弱依赖）
            return null;
        }
    }

    /**
     * 静态方法：获取Bean（指定名称，无则返回null）
     */
    public static Object getBean(String beanName) {
        if (applicationContext == null) {
            return null;
        }
        try {
            return applicationContext.getBean(beanName);
        } catch (BeansException e) {
            return null;
        }
    }

    /**
     * 判断容器中是否存在指定类型的Bean
     */
    public static boolean containsBean(Class<?> clazz) {
        if (applicationContext == null) {
            return false;
        }
        return applicationContext.getBeansOfType(clazz).size() > 0;
    }
}
