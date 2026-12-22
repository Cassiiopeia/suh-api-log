package kr.suhsaechan.suhapilog.logging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.FilteredClassLoader;

class LoggerBackendResolverTest {

  @Test
  void slf4j가_없으면_LOG4J2로_폴백한다() {
    // FilteredClassLoader(String...)는 테스트 클래스패스를 부모로 삼고 해당 패키지만 가린다
    try (FilteredClassLoader cl = new FilteredClassLoader("org.slf4j")) {
      assertThat(LoggerBackendResolver.detect(cl)).isEqualTo(LoggerBackend.LOG4J2);
    } catch (Exception e) {
      throw new AssertionError(e);
    }
  }

  @Test
  void slf4j도_log4j2도_없으면_JUL로_폴백한다() {
    try (FilteredClassLoader cl =
        new FilteredClassLoader("org.slf4j", "org.apache.logging.log4j")) {
      assertThat(LoggerBackendResolver.detect(cl)).isEqualTo(LoggerBackend.JUL);
    } catch (Exception e) {
      throw new AssertionError(e);
    }
  }
}
