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

        if (value instanceof XBlock blockLiteral) {
            return XResult.of(new XBlock(blockLiteral.elements(), scope), block.rest(position));
        } else if (value instanceof XSetWord setWord) {
            var result = evalNext(scope, block.rest(position));
            scope.setValue(setWord, result.value());
            return result;
        } else if (value instanceof XGetWord getWord) {
            return XResult.of(scope.getValue(getWord), block.rest(position));
        } else if (value instanceof XLitWord litWord) {
            return XResult.of(XWord.of(litWord.value()), block.rest(position));
        } else if (value instanceof XValue.XWord word) {
            var resolvedValue = scope.getValue(word);

            if (resolvedValue instanceof XFunction function) {
                var stack = scope.advanceStack(word.value());
                var functionScope = function.declarationScope().createChildScope(stack);
                var rest = block.rest(position);
                for (var parameter : function.parameters()) {
                    if (rest.isEmpty()) {
                        throw new IllegalStateException("Not enough parameters passed to function " + word.value());
                    }

                    var parameterResult = evalNext(scope, rest);
                    functionScope.setValue(parameter, parameterResult.value());
                    rest = parameterResult.rest();
                }

                try {
                    return switch (function) {
                        case XBuiltinFunction builtin -> XResult.of(builtin.function().apply(scope, functionScope), rest);
                        case XUserFunction userFunction -> XResult.of(eval(functionScope, userFunction.body()), rest);
                    };
                } catch (RuntimeException e) {
                    functionScope.printStackTrace(e.getMessage());
                    e.printStackTrace();
                    System.exit(1);
                }
            }

            return XResult.of(scope.getValue(word), block.rest(position));
        }

        var rest = block.rest(position);
        return XResult.of(value, rest);
    }
}
