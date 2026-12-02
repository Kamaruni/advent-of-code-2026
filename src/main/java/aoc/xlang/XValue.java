package aoc.xlang;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

public sealed interface XValue {

    sealed interface XSeries extends XValue {
    }

    record XString(String value) implements XSeries {
        public static XString of(String value) {
            return new XString(value);
        }

        public static XString of(char value) {
            return of(Character.toString(value));
        }
    }

    record XBlock(List<XValue> elements) implements XSeries {
        public static XBlock of(XValue... values) {
            return new XBlock(Arrays.asList(values));
        }

        public static XBlock of(List<XValue> values) {
            return new XBlock(values);
        }

        public boolean isEmpty() {
            return elements.isEmpty();
        }

        public XValue get(int index) {
            return elements.get(index);
        }

        public XBlock rest(int afterIndex) {
            var rest = elements.subList(afterIndex + 1, elements.size());
            return new XBlock(rest);
        }
    }

    record XNumber(BigInteger value) implements XValue {
        public static XNumber of(int value) {
            return new XNumber(BigInteger.valueOf(value));
        }
        public int intValue() {
            return value.intValue();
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
        public static XBoolean valueOf(boolean b) {
            return b ? TRUE : FALSE;
        }
    }

    record XNone() implements XValue {
        public static final XNone NONE = new XNone();
    }

    sealed interface XFunction extends XValue {
        Scope declarationScope();
        List<XWord> parameters();
    }

    record XBuiltinFunction(Scope declarationScope, List<XWord> parameters, BiFunction<Scope, Scope, XValue> function) implements XFunction {
        public static XBuiltinFunction of(Scope declarationScope, List<XWord> parameters, BiFunction<Scope, Scope, XValue> function) {
            return new XBuiltinFunction(declarationScope, parameters, function);
        }
    }

    record XUserFunction(Scope declarationScope, List<XWord> parameters, XBlock body) implements XFunction {
        public static XUserFunction of(Scope declarationScope, List<XWord> parameters, XBlock body) {
            return new XUserFunction(declarationScope, parameters, body);
        }
    }

    record XUserMacro(Scope declarationScope, List<XWord> parameters, XBlock body) implements XFunction {
        public static XUserMacro of(Scope declarationScope, List<XWord> parameters, XBlock body) {
            return new XUserMacro(declarationScope, parameters, body);
        }
    }

    record XResult(XValue value, XBlock rest) {
        public static XResult of(XValue value, XBlock rest) {
            return new XResult(value, rest);
        }
    }
}
