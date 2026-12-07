package jakarta.persistence;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** 테스트용 가짜 어노테이션. JPA 의존성 없이 공통 엔티티 부모를 흉내 낸다. */
@Retention(RetentionPolicy.RUNTIME)
public @interface MappedSuperclass {}
