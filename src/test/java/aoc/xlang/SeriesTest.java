package aoc.xlang;

import aoc.xlang.XValue.XBlock;
import aoc.xlang.XValue.XNumber;
import aoc.xlang.XValue.XString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SeriesTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void gets_element_at_index() {
        assertThat(runtime.eval("get-index [1 2 3] 1")).isEqualTo(XNumber.of(2));
        assertThat(runtime.eval("get-index \"abc\" 2")).isEqualTo(XString.of("c"));
    }

    @Test
    void appends_value_to_block() {
        var result = runtime.eval("append [1 2 3] 4");
        var expected = XBlock.of(XNumber.of(1), XNumber.of(2), XNumber.of(3), XNumber.of(4));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void appends_value_to_string() {
        var result = runtime.eval("append \"Hello \" \"World\"");
        var expected = XString.of("Hello World");
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void sets_value_at_index_in_block() {
        var result = runtime.eval("set-index [1 2 3] 1 23");
        var expected = XBlock.of(XNumber.of(1), XNumber.of(23), XNumber.of(3));
        assertThat(result).isEqualTo(expected);
    }
}
