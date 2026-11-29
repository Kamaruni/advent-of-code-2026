package aoc.xlang;

import aoc.xlang.XValue.XNumber;
import aoc.xlang.XValue.XString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
