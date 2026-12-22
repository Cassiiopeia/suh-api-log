package kr.suhsaechan.suhapilog.fetch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import kr.suhsaechan.suhapilog.fetch.JsoupIssueFetcher.Options;
import kr.suhsaechan.suhapilog.render.DefaultTitleNormalizer;
import kr.suhsaechan.suhapilog.spi.IssueRef;
import org.junit.jupiter.api.Test;

class JsoupIssueFetcherTest {

  private static final String BASE = "https://github.com/Cassiiopeia/suh-api-log/issues/";

  /** 네트워크 대신 미리 정해둔 응답/예외를 돌려주는 테스트 더블 */
  private static class StubFetcher extends JsoupIssueFetcher {
    final AtomicInteger calls = new AtomicInteger();
    private final String title;
    private final boolean fail;

    StubFetcher(String title, boolean fail, Options options) {
      super(BASE, new DefaultTitleNormalizer(), options);
      this.title = title;
      this.fail = fail;
    }

    @Override
    protected String fetchRawTitle(String url) throws IOException {
      calls.incrementAndGet();
      if (fail) {
        throw new IOException("연결 실패");
      }
      return title;
    }
  }

  private Options fastOptions(int maxAttempts, Duration negativeTtl) {
    return new Options(Duration.ofSeconds(1), maxAttempts, Duration.ZERO,
        "suh-api-log/test", negativeTtl);
  }

  @Test
  void 재시도_중_interrupt되면_남은_재시도를_중단하고_실패로_기억하지_않는다() {
    AtomicInteger calls = new AtomicInteger();
    JsoupIssueFetcher fetcher = new JsoupIssueFetcher(BASE, new DefaultTitleNormalizer(),
        new Options(Duration.ofSeconds(1), 3, Duration.ofMillis(50), "suh-api-log/test",
            Duration.ofMinutes(10))) {
      @Override
      protected String fetchRawTitle(String url) throws IOException {
        // 첫 시도 실패 + 앱 종료 신호(interrupt)
        if (calls.incrementAndGet() == 1) {
          Thread.currentThread().interrupt();
          throw new IOException("연결 실패");
        }
        return "제목 · Issue #17 · o/r";
      }
    };

    try {
      assertThat(fetcher.fetch(17)).isEmpty();
      assertThat(calls.get()).isEqualTo(1);
    } finally {
      Thread.interrupted(); // 다른 테스트로 interrupt 상태가 새지 않게
    }

    // 실패로 기억하지 않았으므로 다음 조회는 바로 네트워크로 나간다
    assertThat(fetcher.fetch(17)).isPresent();
    assertThat(calls.get()).isEqualTo(2);
  }

  @Test
  void 실패한_이슈는_negative_TTL_동안_재요청하지_않는다() {
    StubFetcher fetcher = new StubFetcher(null, true, fastOptions(1, Duration.ofMinutes(10)));

    fetcher.fetch(17);
    fetcher.fetch(17);
    fetcher.fetch(17);

    assertThat(fetcher.calls.get()).isEqualTo(1); // 2·3회차는 캐시된 실패로 즉시 반환
  }

  @Test
  void base_url이_비면_네트워크에_나가지_않고_빈값을_반환한다() {
    JsoupIssueFetcher fetcher =
        new JsoupIssueFetcher("", new DefaultTitleNormalizer(), Options.defaults());

    assertThat(fetcher.fetch(17)).isEmpty();
  }
}
