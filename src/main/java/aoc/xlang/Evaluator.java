package aoc.xlang;

import aoc.xlang.XValue.*;

import static aoc.xlang.XValue.XNone.NONE;

public class Evaluator {

    public XValue eval(Scope scope, XBlock program) {
        var result = XResult.of(NONE, program);
        while (!result.rest().isEmpty()) {
            result = evalNext(scope, result.rest());
        }
        return result.value();
    }

    public XResult evalNext(Scope scope, XBlock block) {
        var position = 0;
        var value = block.get(position);

        if (value instanceof XValue.XSetWord setWord) {
            var result = evalNext(scope, block.rest(position));
            scope.setValue(setWord, result.value());
            return result;
        } else if (value instanceof XValue.XGetWord getWord) {
            return XResult.of(scope.getValue(getWord), block.rest(position));
        } else if (value instanceof XLitWord litWord) {
            return XResult.of(XWord.of(litWord.value()), block.rest(position));
        } else if (value instanceof XValue.XWord word) {
            var resolvedValue = scope.getValue(word);

            if (resolvedValue instanceof XFunction function) {
                var functionScope = function instanceof XUserMacro ? scope : function.declarationScope().createChildScope();
                var rest = block.rest(position);
                for (var parameter : function.parameters()) {
                    var parameterResult = evalNext(scope, rest);
                    functionScope.setValue(parameter, parameterResult.value());
                    rest = parameterResult.rest();
                }

                return switch (function) {
                    case XBuiltinFunction builtin -> XResult.of(builtin.function().apply(scope, functionScope), rest);
                    case XUserFunction userFunction -> XResult.of(eval(functionScope, userFunction.body()), rest);
                    case XUserMacro userMacro -> XResult.of(eval(functionScope, userMacro.body()), rest);
                };
            }

            return XResult.of(scope.getValue(word), block.rest(position));
        }

        var rest = block.rest(position);
        return XResult.of(value, rest);
    }
}
