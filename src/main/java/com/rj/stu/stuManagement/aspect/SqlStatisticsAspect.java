package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.CaptureSql;
import org.apache.shiro.session.mgt.SessionFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.websocket.Session;

import org.hibernate.stat.Statistics;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceUnit;

@Aspect
@Component
public class SqlStatisticsAspect {

    @PersistenceUnit
    private EntityManagerFactory emf;

    @Around("@annotation(captureSql)")
    public Object captureSql(ProceedingJoinPoint joinPoint, CaptureSql captureSql) throws Throwable {
        // 获取Hibernate Statistics
        Statistics statistics = emf.unwrap(org.hibernate.SessionFactory.class)
                .getStatistics();

        boolean wasEnabled = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        try {
            Object result = joinPoint.proceed();

            // 输出统计信息
            System.out.println("===== SQL Statistics =====");
            System.out.println("Query Count: " + statistics.getQueryExecutionCount());
            for (String query : statistics.getQueries()) {
                System.out.println("Executed: " + query);
            }

            return result;
        } finally {
            statistics.setStatisticsEnabled(wasEnabled);
        }
    }
}

