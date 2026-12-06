package aoc.xlang;

import aoc.xlang.XValue.XNumber;
import aoc.xlang.XValue.XString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static aoc.xlang.XValue.XBoolean.FALSE;
import static aoc.xlang.XValue.XBoolean.TRUE;
import static aoc.xlang.XValue.XNone.NONE;
import static org.assertj.core.api.Assertions.assertThat;

public class MezzanineTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void if_with_true_condition_evaluates_block() {
        var result = runtime.eval("if 1 [2]");
        assertThat(result).isEqualTo(XNumber.of(2));
    }

    @Test
    void if_with_false_condition_evaluates_to_none() {
        var result = runtime.eval("if #false [2]");
        assertThat(result).isEqualTo(NONE);
    }

    @Test
    void if_can_set_outer_variable() {
        var result = runtime.eval("x: 0 if #true [x: 1] :x");
        assertThat(result).isEqualTo(XNumber.of(1));
    }

    @Test
    void find_index_of_value_in_block() {
        assertThat(runtime.eval("index-of [0 1 2] 1")).isEqualTo(XNumber.of(1));
        assertThat(runtime.eval("index-of [0 1 2] 3")).isEqualTo(NONE);
        assertThat(runtime.eval("index-of [0 1 \"a\"] \"a\"")).isEqualTo(XNumber.of(2));
    }

    @Test
    void iterates_via_each() {
        assertThat(runtime.eval("sum: 0 each [1 2 3] 'n [sum: + :sum :n] :sum")).isEqualTo(XNumber.of(6));
    }

    @Test
    void determines_if_none_in_block_are_true() {
        assertThat(runtime.eval("none [#false #none #false]")).isEqualTo(TRUE);
        assertThat(runtime.eval("none [#false 1 #false]")).isEqualTo(FALSE);
        assertThat(runtime.eval("none []")).isEqualTo(TRUE);
    }
}
