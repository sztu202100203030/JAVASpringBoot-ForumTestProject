package com.example.forumtest.aspect;


import com.example.forumtest.annotation.Loggable;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.lang.reflect.Method;

@Aspect  //标记这是一个切面类
@Component  //将这个切面类注册到Spring容器中，让Spring管理这个Bean
public class LoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);//创建日志记录器，记录日志信息   LoggerFactory.getLogger()会根据类名生成日志记录器名称

    @Around("@annotation(loggable)")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable {
        //获取方法信息
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();  //获取方法签名
        Method method = methodSignature.getMethod();  //获取方法对象
        String methodName = method.getName(); //获取方法名
        String className = joinPoint.getTarget().getClass().getSimpleName();  //获取类名

        //获取注解配置
        String description = loggable.value().isEmpty() ? methodName : loggable.value(); // 获取注解配置的描述信息，如果有配置，则使用配置的描述信息，否则使用方法名作为描述信息
        boolean logParameters = loggable.logParameters();  //获取注解配置,是否记录参数信息
        boolean logResult = loggable.logResult();  //获取注解配置的是否记录返回结果信息
        boolean logExecutionTime = loggable.logExecutionTime();  //获取注解配置的是否记录方法执行时间

        //记录方法执行日志
        if(logParameters) {
            Object[] args = joinPoint.getArgs();
            logger.info("[{}]开始执行 - 类:{}, 方法:{}, 参数:{}", description, className, methodName, args);
        }else {
            logger.info("[{}]开始执行 - 类:{}, 方法:{}", description, className, methodName);
        }

        //创建计时器
        StopWatch stopWatch = new StopWatch();
        Object result = null;
        try {
            stopWatch.start();  //开始计时
            result = joinPoint.proceed();  //执行方法
            stopWatch.stop();  //停止计时

            long executionTime = stopWatch.getTotalTimeMillis();  //获取方法执行时间
            if(logResult && logExecutionTime) {
                logger.info("[{}]执行成功 - 耗时:{}ms, 结果:{}", description, executionTime, result);
            }else if(logResult) {
                logger.info("[{}]执行成功 - 结果:{}", description, result);
            }else if(logExecutionTime) {
                logger.info("[{}]执行成功 - 耗时:{}ms", description, executionTime);
            }else {
                logger.info("[{}]执行成功", description);
            }
        } catch (Exception e) {
            stopWatch.stop();  //停止计时
            long executionTime = stopWatch.getTotalTimeMillis();  //获取方法执行时间
            logger.error("[{}]执行失败 - 耗时:{}ms, 异常信息:{}", description, executionTime,e.getClass().getSimpleName() , e.getMessage());
            throw e;
        }
        return result;
    }

}
