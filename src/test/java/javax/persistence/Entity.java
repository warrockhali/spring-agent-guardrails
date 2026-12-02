package javax.persistence;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** 테스트용 가짜 어노테이션. 옛 JPA 패키지 사용을 흉내 낸다. */
@Retention(RetentionPolicy.RUNTIME)
public @interface Entity {}
