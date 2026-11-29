package aoc.xlang;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

public sealed interface XValue {

    record XString(String value) implements XValue {
        public static XString of(String value) {
            return new XString(value);
        }
    }

    record XBlock(List<XValue> elements) implements XValue {
        public static XBlock of(XValue... values) {
            return new XBlock(Arrays.asList(values));
        }

        public boolean isEmpty() {
            return elements.isEmpty();
        }
    }

    record XNumber(BigInteger value) implements XValue {
        public static XNumber of(int value) {
            return new XNumber(BigInteger.valueOf(value));
        }
    }

    record XWord(String value) implements XValue {
        public static XWord of(String value) {
            return new XWord(value);
        }
    }

    record XGetWord(String value) implements XValue {
        public static XGetWord of(String value) {
            return new XGetWord(value);
        }
    }

    record XSetWord(String value) implements XValue {
        public static XSetWord of(String value) {
            return new XSetWord(value);
        }
    }

    record XLitWord(String value) implements XValue {
        public static XLitWord of(String value) {
            return new XLitWord(value);
        }
    }

    record XBoolean(boolean value) implements XValue {
        public static final XBoolean TRUE = new XBoolean(true);
        public static final XBoolean FALSE = new XBoolean(false);
    }

    record XNone() implements XValue {
        public static final XNone NONE = new XNone();
    }
}
