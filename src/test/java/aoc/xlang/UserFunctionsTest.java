package aoc.xlang;

import aoc.xlang.XValue.XNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static aoc.xlang.XValue.XNone.NONE;
import static org.assertj.core.api.Assertions.assertThat;

class UserFunctionsTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void empty_function_returns_none() {
        var result = runtime.eval("f: func [] [] f");
        assertThat(result).isEqualTo(NONE);
    }

    @Test
    void function_producing_static_value() {
        var result = runtime.eval("f: func [] [1] f");
        assertThat(result).isEqualTo(XNumber.of(1));
    }

    @Test
    void identity_function() {
        var result = runtime.eval("f: func [x] [:x] f 23");
        assertThat(result).isEqualTo(XNumber.of(23));
    }

    @Test
    void function_has_own_local_scope() {
        var result = runtime.eval("n: 0 f: func [x] [n::x] f 23 :n");
        assertThat(result).isEqualTo(XNumber.of(0));
    }

    @Test
    void higher_order_functions() {
        var result = runtime.eval("adder: func [n] [ print \"adder\" print :n func [x] [print :x print :n + :n :x] ] plus1: adder 1 plus1 4");
        assertThat(result).isEqualTo(XNumber.of(5));
    }
}
