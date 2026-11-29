package aoc.xlang;

import aoc.xlang.XValue.*;

import static aoc.xlang.XValue.XNone.NONE;

public class Runtime {

    private final Parser parser = new Parser();
    private final Scope scope = new Scope();

    public XValue eval(String input) {
        var program = parser.parseAsBlock(input);
        var result = XResult.of(NONE, program);
        while (!result.rest().isEmpty()) {
            result = evalNext(result.rest());
        }
        return result.value();
    }

    private XResult evalNext(XBlock block) {
        var position = 0;
        var value = block.get(position);
        
        if (value instanceof XSetWord setWord) {
           var result = evalNext(block.rest(position));
           scope.setValue(setWord, result.value());
           return result;
        } else if (value instanceof XGetWord getWord) {
            return XResult.of(scope.getValue(getWord), block.rest(position));
        } else if (value instanceof XWord word) {
            return XResult.of(scope.getValue(word), block.rest(position));
        }

        var rest = block.rest(position);
        return XResult.of(value, rest);
    }
}
