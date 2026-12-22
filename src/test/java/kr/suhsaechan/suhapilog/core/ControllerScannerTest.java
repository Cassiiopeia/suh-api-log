package kr.suhsaechan.suhapilog.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Set;
import kr.suhsaechan.suhapilog.annotation.ApiLog;
import org.junit.jupiter.api.Test;

class ControllerScannerTest {

  interface UserApi {
    @ApiLog(date = "2026-01-01", author = "A", description = "인터페이스 선언", issueNumber = 11)
    void fromInterface();
  }

  static class UserController implements UserApi {

    @Override
    public void fromInterface() {
    }

    @ApiLog(date = "2026-02-01", author = "B", description = "단일", issueNumber = 22)
    public void single() {
    }

    @ApiLog(date = "2026-03-01", author = "C", description = "반복1", issueNumber = 33)
    @ApiLog(date = "2026-03-02", author = "C", description = "반복2", issueNumber = 44)
    public void repeated() {
    }

    @ApiLog(date = "2026-04-01", author = "D", description = "이슈 없음")
    public void noIssue() {
    }

    public void plain() {
    }
  }

  static class Empty {
    public void nothing() {
    }
  }

  @Test
  void 인터페이스에_선언된_어노테이션을_구현_메서드에서_찾는다() throws Exception {
    Method method = UserController.class.getMethod("fromInterface");

    ApiLog[] logs = ApiLogAnnotations.find(method);

    assertThat(logs).hasSize(1);
    assertThat(logs[0].issueNumber()).isEqualTo(11);
  }
}
