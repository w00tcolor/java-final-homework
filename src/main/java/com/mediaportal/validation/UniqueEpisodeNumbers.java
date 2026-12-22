package com.mediaportal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The annotated list of episodes must not contain two episodes with the same number.
 */
@Documented
@Constraint(validatedBy = UniqueEpisodeNumbersValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueEpisodeNumbers {

    String message() default "episode numbers must be unique";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
