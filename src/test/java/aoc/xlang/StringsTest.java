package aoc.xlang;

import aoc.xlang.XValue.XBlock;
import aoc.xlang.XValue.XString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class StringsTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void splits_a_string() {
        var result = runtime.eval(" split \"abc def\" \" \" ");
        var expected = XBlock.of(XString.of("abc"), XString.of("def"));
        assertThat(result).isEqualTo(expected);
    }
}
