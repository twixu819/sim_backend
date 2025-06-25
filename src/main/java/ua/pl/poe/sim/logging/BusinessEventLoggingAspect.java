package ua.pl.poe.sim.logging;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class BusinessEventLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(BusinessEventLoggingAspect.class);

    @AfterReturning(pointcut = "@annotation(ua.pl.poe.sim.logging.LogBusinessEvent)", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        Object[] args = joinPoint.getArgs();
        log.info("Method {} with args: {} returned: {}", joinPoint.getSignature().getName(), args, result);
    }
}
