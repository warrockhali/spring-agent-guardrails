package org.springframework.beans.factory.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** 테스트용 가짜 어노테이션. 규칙은 이름으로만 비교하므로 실제 Spring이 필요 없다. */
@Retention(RetentionPolicy.RUNTIME)
public @interface Autowired {}
