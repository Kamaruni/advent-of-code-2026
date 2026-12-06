package aoc.xlang;

import aoc.xlang.XValue.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static aoc.xlang.XValue.XBoolean.FALSE;
import static aoc.xlang.XValue.XBoolean.TRUE;
import static aoc.xlang.XValue.XNone.NONE;

public class Builtins {

    private static final Evaluator evaluator = new Evaluator();

    private final Scope declarationScope;

    public static void registerInScope(Scope scope) {
        new Builtins(scope).load();
    }

    private Builtins(Scope scope) {
        this.declarationScope = scope;
    }

    private void load() {
        declarationScope
            .setValue("set", func2(Builtins::set))
            .setValue("mold", func1(Builtins::mold))
            .setValue("to-boolean", func1(Builtins::toBoolean))
            .setValue("to-number", func1(Builtins::toNumber))
            .setValue("is-number", func1(Builtins::isNumber))
            .setValue("not", func1(Builtins::not))
            .setValue("either", func3(Builtins::either))
            .setValue("while", func2(Builtins::$while))
            .setValue("func", func2(Builtins::func))
            .setValue("read-file", func1(Builtins::readFile))
            .setValue("to-string", func1(Builtins::toString))
            .setValue("to-string-with-radix", func2(Builtins::toStringWithRadix))
            .setValue("print", func1(Builtins::print))
            .setValue("do", func1(Builtins::$do))
            .setValue("do-scoped", func2(Builtins::doScoped))
            .setValue("reduce", func1(Builtins::reduce))
            .setValue("reduce-scoped", func2(Builtins::reduceScoped))
            .setValue("get-index", func2(Builtins::getIndex))
            .setValue("set-index", func3(Builtins::setIndex))
            .setValue("remove-index", func2(Builtins::removeIndex))
            .setValue("append", func2(Builtins::append))
            .setValue("split", func2(Builtins::split))
            .setValue("replace", func3(Builtins::replace))
            .setValue("contains", func2(Builtins::contains))
            .setValue("count", func1(Builtins::size))
            .setValue("and", func2(Builtins::and))
            .setValue("or", func2(Builtins::or))
            .setValue("sort-asc", func1(Builtins::sortAsc))
            .setValue("sort-desc", func1(Builtins::sortDesc))
            .setValue("reverse", func1(Builtins::reverse))
            .setValue("trim", func1(Builtins::trim))
            .setValue("neg", func1(Builtins::neg))
            .setValue("create-map", func1(Builtins::createMap))
            .setValue("get-key", func2(Builtins::getByKey))
            .setValue("set-key", func3(Builtins::setByKey))
            .setValue("extract-keys", func1(Builtins::extractKeys))
            .setValue("extract-values", func1(Builtins::extractValues))
            .setValue("concat", func2(Builtins::concat))
            .setValue("take", func2(Builtins::take))
            .setValue("merge", func2(Builtins::merge))
            .setValue("+", func2(Builtins::plus))
            .setValue("-", func2(Builtins::minus))
            .setValue("*", func2(Builtins::mult))
            .setValue("/", func2(Builtins::div))
            .setValue("<", func2(Builtins::lessThan))
            .setValue("<=", func2(Builtins::lessThanOrEqualTo))
            .setValue(">", func2(Builtins::greaterThan))
            .setValue(">=", func2(Builtins::greaterThanOrEqualTo))
            .setValue("==", func2(Builtins::equalTo))
            .setValue("mod", func2(Builtins::mod));
    }

    public static XValue set(Scope scope, XValue word, XValue value) {
        if (!(word instanceof XWord w)) {
            throw new IllegalStateException("Expected a word");
        }
        scope.setValue(w, value);
        return value;
    }

    public static XString mold(Scope scope, XValue value) {
        if (value instanceof XString(String string)) {
            return XString.of("\"" + string + "\"");
        } else if (value instanceof XBlock block) {
            return XString.of(block.stream()
                .map(v -> mold(scope, v).value())
                .collect(Collectors.joining(" ", "[ ", " ]")));
        } else if (value instanceof XNumber number) {
            return XString.of(number.value().toString());
        } else if (value instanceof XWord word) {
            return XString.of(word.value().toString());
        } else if (value instanceof XMap map) {
            var sb = new StringBuilder("create-map [ ");
            for (var key : map.extractKeys()) {
                sb.append(mold(scope, key).value());
                sb.append(" ");
                sb.append(mold(scope, map.getByKey(key)).value());
                sb.append(" ");
            }
            sb.append("]");
            return XString.of(sb.toString());
        } else if(value instanceof XBoolean b) {
            return new XString("#" + b.value());
        }
        return new XString("#none");
    }

    public static XBoolean toBoolean(Scope scope, XValue value) {
        if (value instanceof XBoolean b) {
            return b;
        } else if (value instanceof XNone) {
            return FALSE;
        }
        return TRUE;
    }

    public static XNumber toNumber(Scope scope, XValue value) {
        if (!(value instanceof XString string)) {
            throw new IllegalStateException("Expected a string: " + value);
        }

        return new XNumber(new BigInteger(string.value()));
    }

    public static XBoolean isNumber(Scope scope, XValue value) {
        return XBoolean.valueOf(value instanceof XNumber);
    }

    public static XBoolean not(Scope scope, XValue value) {
        var b = toBoolean(scope, value);
        return XBoolean.valueOf(!b.value());
    }

    public static XValue either(Scope scope, XValue condition, XValue onTrue, XValue onFalse) {
        if (toBoolean(scope, condition).value()) {
            if (onTrue instanceof XBlock block) {
                return evaluator.eval(block.scope(), block);
            }
            return onTrue;
        } else {
            if (onFalse instanceof XBlock block) {
                return evaluator.eval(block.scope(), block);
            }
            return onFalse;
        }
    }

    public static XValue $while(Scope scope, XValue condition, XValue value) {
        XValue result = NONE;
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
        for (var param : block) {
            if (!(param instanceof XWord word)) {
                throw new IllegalStateException("Function parameter must be word");
            }
            paramList.add(word);
        }

        if (!(body instanceof XBlock bodyBlock)) {
            throw new IllegalStateException("Function body must be block");
        }

        return XUserFunction.of(scope, paramList, bodyBlock);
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
            case XBlock block -> XString.of(block.stream().map(v -> toString(scope, v).value()).collect(Collectors.joining("")));
            case XMap _ -> XString.of("#map");
        };
    }

    public static XString toStringWithRadix(Scope scope, XValue value, XValue radix) {
        if (!(value instanceof XNumber n) || !(radix instanceof XNumber r)) {
            throw new IllegalStateException("Expected a number");
        }

        return XString.of(n.value().toString(r.intValue()));
    }

    public static XValue print(Scope scope, XValue value) {
        var string = toString(scope, value);
        System.out.println(string.value());
        return string;
    }

    public static XValue $do(Scope scope, XValue value) {
        if (value instanceof XBlock block) {
            return evaluator.eval(block.scope(), block);
        }
        return value;
    }

    public static XValue doScoped(Scope scope, XValue target, XValue scopeDefinition) {
        if (target instanceof XBlock block) {
            return evaluator.eval(bindToScope(block.scope(), scopeDefinition), block);
        }
        return target;
    }

    public static XValue reduce(Scope scope, XValue value) {
        if (value instanceof XBlock block) {
            return reduce(block.scope(), block);
        }
        return value;
    }

    private static XBlock reduce(Scope blockScope, XBlock block) {
        var result = new XResult(NONE, block);
        var reduced = new ArrayList<XValue>();
        while (!result.rest().isEmpty()) {
            result = evaluator.evalNext(blockScope, result.rest());
            reduced.add(result.value());
        }
        return new XBlock(reduced);
    }

    public static XValue reduceScoped(Scope scope, XValue target, XValue scopeDefinition) {
        if (!(target instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block");
        }
        return reduce(bindToScope(block.scope(), scopeDefinition), block);
    }

    private static Scope bindToScope(Scope scope, XValue scopeDefinition) {
        if (!(scopeDefinition instanceof XBlock scopeBlock)) {
            throw new IllegalStateException("Expected a block");
        }
        var map = (XBlock) reduce(scopeBlock.scope(), scopeDefinition);
        for (var key : map.extractKeys()) {
            if (!(key instanceof XWord word)) {
                throw new IllegalStateException("Expected a word");
            }
            var value = map.getByKey(key);
            scope.setValue(word, value);
        }
        return scope;
    }

    public static XValue getIndex(Scope scope, XValue series, XValue index) {
        if (!(index instanceof XNumber i)) {
            throw new IllegalStateException("Index must be numeric");
        }

        return switch (series) {
            case XBlock block -> block.get(i.intValue());
            case XString string -> XString.of(string.value().charAt(i.intValue()));
            default -> throw new IllegalStateException("Expected a series");
        };
    }

    public static XValue setIndex(Scope scope, XValue series, XValue index, XValue value) {
        if (!(index instanceof XNumber i)) {
            throw new IllegalStateException("Index must be numeric");
        }

        return switch (series) {
            case XBlock block -> block.setIndex(i.intValue(), value);
            default -> throw new IllegalStateException("Expected a series");
        };
    }

    public static XValue removeIndex(Scope scope, XValue series, XValue index) {
        if (!(index instanceof XNumber i)) {
            throw new IllegalStateException("Index must be numeric");
        }

        return switch (series) {
            case XBlock block -> block.removeIndex(i.intValue());
            default -> throw new IllegalStateException("Expected a series");
        };
    }

    public static XValue append(Scope scope, XValue series, XValue value) {
        return switch (series) {
            case XBlock block -> block.append(value);
            case XString string -> XString.of(string.value() + toString(scope, value).value());
            default -> throw new IllegalStateException("Expected a series");
        };
    }

    public static XValue split(Scope scope, XValue string, XValue delimiter) {
        if (!(string instanceof XString(String s)) || !(delimiter instanceof XString(String d))) {
            throw new IllegalStateException("Expected a string");
        }

        var parts = s.split(d);
        return XBlock.of(Arrays.stream(parts).map(XString::of).collect(Collectors.toList()));
    }

    public static XValue replace(Scope scope, XValue string, XValue sequence, XValue replacement) {
        if (!(string instanceof XString(String v)) ||
            !(sequence instanceof XString(String s)) ||
            !(replacement instanceof XString(String r))) {

            throw new IllegalStateException("Expected a string");
        }

        return XString.of(v.replaceAll(Pattern.quote(s), r));
    }

    public static XValue contains(Scope scope, XValue series, XValue value) {
        if (series instanceof XBlock block) {
            return block.contains(value);
        }

        if (!(series instanceof XString(String v)) ||
            !(value instanceof XString(String s))) {

            throw new IllegalStateException("Expected a string");
        }

        return XBoolean.valueOf(v.contains(s));
    }

    public static XValue size(Scope scope, XValue value) {
        return switch (value) {
            case XString(String str) -> XNumber.of(str.length());
            case XBlock block -> XNumber.of(block.size());
            default -> throw new IllegalStateException("Expected a series: " + value);
        };
    }

    public static XValue and(Scope scope, XValue lhs, XValue rhs) {
        return XBoolean.valueOf(toBoolean(scope, lhs).value() && toBoolean(scope, rhs).value());
    }

    public static XValue or(Scope scope, XValue lhs, XValue rhs) {
        return XBoolean.valueOf(toBoolean(scope, lhs).value() || toBoolean(scope, rhs).value());
    }

    public static XValue sortAsc(Scope scope, XValue value) {
        if (!(value instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block!");
        }

        return block.sortAsc();
    }

    public static XValue sortDesc(Scope scope, XValue value) {
        if (!(value instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block!");
        }

        return block.sortDesc();
    }

    public static int compareValues(XValue lhs, XValue rhs) {
        if (!(lhs instanceof XNumber l) || !(rhs instanceof XNumber r)) {
            return 0;
        }
        return l.value().compareTo(r.value());
    }

    public static XValue reverse(Scope scope, XValue value) {
        if (!(value instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block!");
        }

        return block.reverse();
    }

    public static XValue trim(Scope scope, XValue value) {
        if (!(value instanceof XString string)) {
            throw new IllegalStateException("Expected a string");
        }
        return new XString(string.value().trim());
    }

    public static XValue neg(Scope scope, XValue value) {
        if (!(value instanceof XNumber number)) {
            throw new IllegalStateException("Expected a number");
        }
        return new XNumber(number.value().negate());
    }

    public static XValue createMap(Scope scope, XValue mapLike) {
        if (!(mapLike instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block");
        }
        return block.toMap();
    }

    public static XValue getByKey(Scope scope, XValue mapLike, XValue key) {
        if (!(mapLike instanceof XAssoc assoc)) {
            throw new IllegalStateException("Expected an assoc");
        }
        return assoc.getByKey(key);
    }

    public static XValue setByKey(Scope scope, XValue mapLike, XValue key, XValue value) {
        if (!(mapLike instanceof XAssoc assoc)) {
            throw new IllegalStateException("Expected an assoc");
        }
        return assoc.setByKey(key, value);
    }

    public static XValue extractKeys(Scope scope, XValue mapLike) {
        if (!(mapLike instanceof XAssoc assoc)) {
            throw new IllegalStateException("Expected an assoc");
        }
        return assoc.extractKeys();
    }

    public static XValue extractValues(Scope scope, XValue mapLike) {
        if (!(mapLike instanceof XAssoc assoc)) {
            throw new IllegalStateException("Expected an assoc");
        }
        return assoc.extractValues();
    }

    public static XValue concat(Scope scope, XValue left, XValue right) {
        if (!(left instanceof XBlock lhs) || !(right instanceof XBlock rhs)) {
            throw new IllegalStateException("Expected two blocks");
        }
        return lhs.concat(rhs);
    }

    public static XValue take(Scope scope, XValue value, XValue count) {
        if (!(value instanceof XBlock block)) {
            throw new IllegalStateException("Expected a block");
        }
        if (!(count instanceof XNumber number)) {
            throw new IllegalStateException("Expected a number");
        }
        return block.take(number.intValue());
    }

    public static XMap merge(Scope scope, XValue lhs, XValue rhs) {
        if (!(lhs instanceof XAssoc left)) {
            throw new IllegalStateException("Expected an assoc");
        }
        if (!(rhs instanceof XAssoc right)) {
            throw new IllegalStateException("Expected an assoc");
        }
        var result = left.mapValue();
        result.putAll(right.mapValue());
        return new XMap(result);
    }

    public static XValue plus(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return new XNumber(l.add(r));
        }
        return NONE;
    }

    public static XValue minus(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return new XNumber(l.subtract(r));
        }
        return NONE;
    }

    public static XValue mult(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return new XNumber(l.multiply(r));
        }
        return NONE;
    }

    public static XValue div(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return new XNumber(l.divide(r));
        }
        return NONE;
    }

    public static XValue lessThan(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return XBoolean.valueOf(l.compareTo(r) < 0);
        }
        return NONE;
    }

    public static XValue lessThanOrEqualTo(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return XBoolean.valueOf(l.compareTo(r) <= 0);
        }
        return NONE;
    }

    public static XValue greaterThan(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return XBoolean.valueOf(l.compareTo(r) > 0);
        }
        return NONE;
    }

    public static XValue greaterThanOrEqualTo(Scope scope, XValue lhs, XValue rhs) {
        if (lhs instanceof XNumber(BigInteger l) && rhs instanceof XNumber(BigInteger r)) {
            return XBoolean.valueOf(l.compareTo(r) >= 0);
        }
        return NONE;
    }

    public static XValue equalTo(Scope scope, XValue lhs, XValue rhs) {
        if (lhs.getClass() != rhs.getClass()) {
            return FALSE;
        }

        return XBoolean.valueOf(lhs.equals(rhs));
    }

    public static XValue mod(Scope scope, XValue lhs, XValue rhs) {
        if (!(lhs instanceof XNumber left) || (!(rhs instanceof XNumber right))) {
            throw new IllegalStateException("Expected a number");
        }
        return new XNumber(left.value().mod(right.value()));
    }

    private XFunction func1(Func1 function) {
        var params = produceParams(1);

        return XBuiltinFunction.of(declarationScope, params, (dynamicScope, callScope) -> {
            var p0 = callScope.getValue(params.getFirst());
            return function.apply(dynamicScope, p0);
        });
    }

    private XFunction func2(Func2 function) {
        var params = produceParams(2);

        return XBuiltinFunction.of(declarationScope, params, (dynamicScope, callScope) -> {
            var p0 = callScope.getValue(params.get(0));
            var p1 = callScope.getValue(params.get(1));
            return function.apply(dynamicScope, p0, p1);
        });
    }

    private XFunction func3(Func3 function) {
        var params = produceParams(3);

        return XBuiltinFunction.of(declarationScope, params, (dynamicScope, callScope) -> {
            var p0 = callScope.getValue(params.get(0));
            var p1 = callScope.getValue(params.get(1));
            var p2 = callScope.getValue(params.get(2));
            return function.apply(dynamicScope, p0, p1, p2);
        });
    }

    private List<XWord> produceParams(int arity) {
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

    @FunctionalInterface interface Func3 {
        XValue apply(Scope scope, XValue p0, XValue p1, XValue p2);
    }
}
