package kr.suhsaechan.suhapilog.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import kr.suhsaechan.suhapilog.logging.LogLevel;
import kr.suhsaechan.suhapilog.logging.LoggerBackend;
import kr.suhsaechan.suhapilog.logging.SuhLogSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.mock.env.MockEnvironment;

class SuhApiLogEnvironmentPostProcessorTest {

  private final SuhApiLogEnvironmentPostProcessor processor =
      new SuhApiLogEnvironmentPostProcessor();

  @AfterEach
  void tearDown() {
    SuhLogSettings.reset();
  }

  @Test
  void ConfigData보다_늦게_실행되도록_가장_낮은_우선순위를_가진다() {
    assertThat(processor.getOrder()).isEqualTo(Ordered.LOWEST_PRECEDENCE);
  }
}
