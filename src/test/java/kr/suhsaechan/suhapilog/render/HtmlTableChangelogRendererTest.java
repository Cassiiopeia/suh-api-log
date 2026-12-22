package kr.suhsaechan.suhapilog.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import kr.suhsaechan.suhapilog.render.HtmlTableChangelogRenderer.Column;
import kr.suhsaechan.suhapilog.render.HtmlTableChangelogRenderer.Options;
import kr.suhsaechan.suhapilog.render.HtmlTableChangelogRenderer.Sort;
import kr.suhsaechan.suhapilog.spi.ApiLogEntry;
import org.junit.jupiter.api.Test;

class HtmlTableChangelogRendererTest {

  private ApiLogEntry entry(String date, String desc) {
    return new ApiLogEntry(date, "서새찬", desc, 17,
        "https://github.com/o/r/issues/17", "로깅 위임");
  }

  @Test
  void HTML_특수문자_다섯_개를_모두_이스케이프한다() {
    ApiLogEntry entry = new ApiLogEntry("2026-07-27", "a&b",
        "<script>alert('x')</script>", 17, "https://github.com/o/r/issues/17", "\"제목\"");

    String html = new HtmlTableChangelogRenderer(Options.defaults()).render(List.of(entry));

    assertThat(html)
        .contains("a&amp;b")
        .contains("&lt;script&gt;")
        .contains("&#39;")
        .contains("&quot;제목&quot;")
        .doesNotContain("<script>");
  }
}
