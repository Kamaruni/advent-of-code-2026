package aoc.xlang;

import aoc.xlang.XValue.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.AccessFlag;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static aoc.xlang.XValue.XBoolean.FALSE;
import static aoc.xlang.XValue.XBoolean.TRUE;
import static aoc.xlang.XValue.XNone.NONE;

public class Builtins {

    private static final Evaluator evaluator = new Evaluator();

    public static final XFunction mold = func1(Builtins::mold);
    public static final XFunction to_boolean = func1(Builtins::toBoolean);
    public static final XFunction $if = func2(Builtins::$if);
    public static final XFunction $while = func2(Builtins::$while);
    public static final XFunction func = func2(Builtins::func);
    public static final XFunction read_file = func1(Builtins::readFile);
    public static final XFunction toString = func1(Builtins::toString);
    public static final XFunction print = func1(Builtins::print);

    public static final @XName("+") XFunction plus = func2(Builtins::plus);
    public static final @XName("<") XFunction lessThan = func2(Builtins::lessThan);

    public static XValue mold(Scope scope, XValue value) {
        if (value instanceof XString(String string)) {
            return XString.of("\"" + string + "\"");
        }
        return NONE;
    }

    public static XBoolean toBoolean(Scope scope, XValue value) {
        if (value instanceof XBoolean b) {
            return b;
        } else if (value instanceof XNone) {
            return FALSE;
        }
        return TRUE;
    }

    public static XValue $if(Scope scope, XValue condition, XValue value) {
        if (toBoolean(scope, condition).value()) {
            if (value instanceof XBlock block) {
                return evaluator.eval(scope, block);
            }
            return value;
        }
        return NONE;
    }

    public static XValue $while(Scope functionScope, XValue condition, XValue value) {
        XValue result = NONE;
        var scope = functionScope.parent();
        var conditionBlock = condition instanceof XBlock block ? block : XBlock.of(condition);
        while (toBoolean(scope, evaluator.eval(scope, conditionBlock)).value()) {
            if (value instanceof XBlock block) {
                result = evaluator.eval(scope, block);
            } else {
                result = value;
            }
        }
        return result;
    }

    public static XUserFunction func(Scope scope, XValue params, XValue body) {
        if (!(params instanceof XBlock block)) {
            throw new IllegalStateException("Function params must be block");
        }
        var paramList = new ArrayList<XWord>();
        for (var param : block.elements()) {
            if (!(param instanceof XWord word)) {
                throw new IllegalStateException("Function parameter must be word");
            }
            paramList.add(word);
        }

        if (!(body instanceof XBlock bodyBlock)) {
            throw new IllegalStateException("Function body must be block");
        }

        return XUserFunction.of(paramList, bodyBlock);
    }

    public static XString readFile(Scope scope, XValue fileName) {
        if (!(fileName instanceof XString(String path))) {
            throw new IllegalStateException("File name must be a string");
        }

        try {
            return XString.of(Files.readString(Path.of(path)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static XString toString(Scope scope, XValue value) {
        return switch (value) {
            case XString string -> string;
            case XNumber(BigInteger number) -> XString.of(number.toString());
            case XNone _ -> XString.of("#none");
            case XBoolean(boolean b) -> XString.of("#" + b);
            case XGetWord(String word) -> XString.of(word);
            case XSetWord(String word) -> XString.of(word);
            case XLitWord word -> XString.of(word.value());
            case XWord word -> XString.of(word.value());
            case XBuiltinFunction _ -> XString.of("#builtin");
            case XUserFunction _ -> XString.of("#function");
            case XBlock block -> XString.of(block.elements().stream().map(v -> toString(scope, v).value()).collect(Collectors.joining("")));
        };
    }

    public static XValue print(Scope scope, XValue value) {
        var string = toString(scope, value);
        System.out.println(string.value());
        return string;
    }

    public static XValue plus(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return new XNumber(l.add(r));
        }
        return NONE;
    }

    public static XValue lessThan(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return XBoolean.valueOf(l.compareTo(r) < 0);
        }
        return NONE;
    }

    public static void loadInto(Scope scope) {
        for (var field : Builtins.class.getDeclaredFields()) {
            if (field.accessFlags().contains(AccessFlag.PUBLIC) && field.accessFlags().contains(AccessFlag.STATIC) && field.getType().equals(XFunction.class)) {
                try {
                    var name = "";
                    if (field.isAnnotationPresent(XName.class)) {
                        name = field.getAnnotation(XName.class).value();
                    } else {
                        name = field.getName().replace("$", "").replace("_", "-");
                    }
                    scope.setValue(name, (XValue) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static XFunction func1(Func1 function) {
        var params = produceParams(1);

        return XBuiltinFunction.of(params, scope -> {
            var p0 = scope.getValue(params.getFirst());
            return function.apply(scope, p0);
        });
    }

    private static XFunction func2(Func2 function) {
        var params = produceParams(2);

        return XBuiltinFunction.of(params, scope -> {
            var p0 = scope.getValue(params.get(0));
            var p1 = scope.getValue(params.get(1));
            return function.apply(scope, p0, p1);
        });
    }

    private static List<XWord> produceParams(int arity) {
        var params = new ArrayList<XWord>();
        for (int i = 0; i < arity; i++) {
            params.add(XWord.of("_p" + i));
        }
        return params;
    }

    @FunctionalInterface interface Func1 {
        XValue apply(Scope scope, XValue p0);
    }

    @FunctionalInterface interface Func2 {
        XValue apply(Scope scope, XValue p0, XValue p1);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface XName {
        String value();
    }
}
