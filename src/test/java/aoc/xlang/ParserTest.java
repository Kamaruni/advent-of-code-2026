package aoc.xlang;

import aoc.xlang.XValue.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ParserTest {

    Parser parser = new Parser();

    @Test
    void parses_string() {
        var result = parser.parseValue("\"Hello World\"");
        assertThat(result).isEqualTo(XString.of("Hello World"));
    }

    @Test
    void skips_whitespace_before_string() {
        var result = parser.parseValue(" \"hi\"");
        assertThat(result).isEqualTo(XString.of("hi"));
    }

    @Test
    void parses_block() {
        var result = parser.parseValue("[ \"content\" ]");
        var expected = XBlock.of(XString.of("content"));
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void parses_number() {
        var result = parser.parseValue("12345");
        assertThat(result).isEqualTo(XNumber.of(12345));
    }

    @Test
    void parses_word() {
        var result = parser.parseValue("hello");
        assertThat(result).isEqualTo(XWord.of("hello"));
    }

    @Test
    void parses_get_word() {
        var result = parser.parseValue(":test");
        assertThat(result).isEqualTo(XGetWord.of("test"));
    }

    @Test
    void parses_set_word() {
        var result = parser.parseValue("cool-test:");
        assertThat(result).isEqualTo(XSetWord.of("cool-test"));
    }

    @Test
    void parses_lit_word() {
        var result = parser.parseValue("'x");
        assertThat(result).isEqualTo(XLitWord.of("x"));
    }
}
