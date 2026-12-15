package io.student.rangiffler.jupiter.annotation;

import io.student.rangiffler.jupiter.extension.SessionExtension;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;

/** Requests an additional isolated browser session for a test parameter. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
@ExtendWith(SessionExtension.class)
public @interface Session {
  boolean useStubs() default false;
}
