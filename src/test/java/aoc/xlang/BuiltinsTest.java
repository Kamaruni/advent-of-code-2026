package aoc.xlang;

import aoc.xlang.XValue.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static aoc.xlang.XValue.XBoolean.FALSE;
import static aoc.xlang.XValue.XBoolean.TRUE;
import static org.assertj.core.api.Assertions.assertThat;

class BuiltinsTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void molds_string() {
        var result = runtime.eval("mold \"hi\"");
        assertThat(result).isEqualTo(XString.of("\"hi\""));
    }

    @Test
    void either_with_true_condition_evaluates_to_first_body() {
        var result = runtime.eval("either 0 [1] [2]");
        assertThat(result).isEqualTo(XNumber.of(1));
    }

    @Test
    void either_with_false_condition_evaluates_to_second_body() {
        var result = runtime.eval("either #false [1] [2]");
        assertThat(result).isEqualTo(XNumber.of(2));
    }

    @Test
    void plus_adds_two_numbers() {
        var result = runtime.eval("+ 2 3");
        assertThat(result).isEqualTo(XNumber.of(5));
    }

    @Test
    void less_than_compares_two_numbers() {
        var result = runtime.eval("< 2 3");
        assertThat(result).isEqualTo(TRUE);
    }

    @Test
    void while_evaluates_while_condition_is_true() {
        var result = runtime.eval("x: 0 while [< x 5] [x: + :x 1] :x");
        assertThat(result).isEqualTo(XNumber.of(5));
    }

    @Test
    void reads_file_contents() {
        var result = runtime.eval("read-file \"src/test/resources/test-data/input.txt\"");
        assertThat(result).isEqualTo(XString.of("this is some input\n"));
    }

    @Test
    void do_evaluates_a_block() {
        var result = runtime.eval("blk: [+ 1 1] do :blk");
        assertThat(result).isEqualTo(XNumber.of(2));
    }

    @Test
    void reduce_collects_evaluated_values_of_a_block() {
        var result = runtime.eval("x: 1 reduce [:x 2 3 + 1 3]");
        var expected = XBlock.of(XNumber.of(1), XNumber.of(2), XNumber.of(3), XNumber.of(4));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void not_for_arbitrary_values() {
        assertThat(runtime.eval("not #true")).isEqualTo(FALSE);
        assertThat(runtime.eval("not 1")).isEqualTo(FALSE);

        assertThat(runtime.eval("not #false")).isEqualTo(TRUE);
        assertThat(runtime.eval("not #none")).isEqualTo(TRUE);
    }

    @Test
    void merges_two_maps() {
        var result = runtime.eval("merge create-map [a 1 b 2] create-map [b 3 c 4]");
        var expected = new XMap(Map.of(
            XWord.of("a"), XNumber.of(1),
            XWord.of("b"), XNumber.of(3),
            XWord.of("c"), XNumber.of(4)
        ));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void merges_map_with_block() {
        var result = runtime.eval("merge create-map [a 1 b 2] [b 3 c 4]");
        var expected = new XMap(Map.of(
            XWord.of("a"), XNumber.of(1),
            XWord.of("b"), XNumber.of(3),
            XWord.of("c"), XNumber.of(4)
        ));
        assertThat(result).isEqualTo(expected);
    }
}
