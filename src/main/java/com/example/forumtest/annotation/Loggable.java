package com.example.forumtest.annotation;


import java.lang.annotation.*;


@Target(ElementType.METHOD)  //表示这个注解只能用于方法上
@Retention(RetentionPolicy.RUNTIME) //表示这个注解在运行时可以被注解处理器读取
@Documented  //表示这个注解可以被javadoc工具提取
public @interface Loggable {

    String value() default "";  //操作描述,日志描述信息
    boolean logParameters() default true;  //是否记录方法参数
    boolean logResult() default true;  //是否记录方法返回值
    boolean logExecutionTime() default true;  //是否记录方法执行时间

}
