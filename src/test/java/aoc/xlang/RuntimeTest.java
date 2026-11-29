package aoc.xlang;

import aoc.xlang.XValue.XNumber;
import aoc.xlang.XValue.XString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static aoc.xlang.XValue.XNone.NONE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class RuntimeTest {

    Runtime runtime;

    @BeforeEach
    void setup() {
        runtime = new Runtime();
    }

    @Test
    void empty_program_evals_to_none() {
        var result = runtime.eval("");
        assertThat(result).isEqualTo(NONE);
    }

    @Test
    void one_value_evaluates_to_itself() {
        var result = runtime.eval("1");
        assertThat(result).isEqualTo(XNumber.of(1));
    }

    @Test
    void multiple_values_evaluate_to_last_one() {
        var result = runtime.eval("1 2 3 \"hi\"");
        assertThat(result).isEqualTo(XString.of("hi"));
    }

    @Test
    void getting_and_setting_variable_values() {
        var result = runtime.eval("a: 1 :a");
        assertThat(result).isEqualTo(XNumber.of(1));
    }

    @Test
    void getting_with_word() {
        var result = runtime.eval("x: 23 x");
        assertThat(result).isEqualTo(XNumber.of(23));
    }
}
