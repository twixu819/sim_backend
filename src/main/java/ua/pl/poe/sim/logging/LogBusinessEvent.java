package ua.pl.poe.sim.logging;

import ua.pl.poe.sim.entity.dictionary.BusinessEventEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogBusinessEvent {
    BusinessEventEnum businessEvent() default BusinessEventEnum.ACTIVATE;
}
