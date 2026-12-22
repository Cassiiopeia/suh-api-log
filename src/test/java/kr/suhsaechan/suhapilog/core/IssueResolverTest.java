package kr.suhsaechan.suhapilog.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import kr.suhsaechan.suhapilog.spi.IssueFetcher;
import kr.suhsaechan.suhapilog.spi.IssueRef;
import kr.suhsaechan.suhapilog.testsupport.InMemoryIssueRepository;
import org.junit.jupiter.api.Test;

class IssueResolverTest {

  static class CountingFetcher implements IssueFetcher {
    final AtomicInteger calls = new AtomicInteger();
    private final boolean succeed;

    CountingFetcher(boolean succeed) {
      this.succeed = succeed;
    }

    @Override
    public Optional<IssueRef> fetch(int issueNumber) {
      calls.incrementAndGet();
      return succeed
          ? Optional.of(new IssueRef(issueNumber, "제목" + issueNumber, "raw", "url",
              LocalDateTime.now()))
          : Optional.empty();
    }
  }

  @Test
  void 조회에_실패하면_빈값을_반환하고_예외를_던지지_않는다() {
    IssueResolver resolver =
        new IssueResolver(new InMemoryIssueRepository(), new CountingFetcher(false), null);

    assertThat(resolver.resolve(17)).isEmpty();
  }

  @Test
  void 조회에_실패해도_만료된_캐시가_있으면_그것을_돌려준다() {
    InMemoryIssueRepository repo = new InMemoryIssueRepository();
    repo.save(new IssueRef(17, "만료된 제목", "raw", "url", LocalDateTime.now().minusDays(2)));

    IssueRef ref = new IssueResolver(repo, new CountingFetcher(false), Duration.ofHours(1))
        .resolve(17).orElseThrow();

    assertThat(ref.cleanTitle()).isEqualTo("만료된 제목");
  }
}
