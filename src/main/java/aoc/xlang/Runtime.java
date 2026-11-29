package aoc.xlang;

import aoc.xlang.XValue.XBlock;
import aoc.xlang.XValue.XResult;

import static aoc.xlang.XValue.XNone.NONE;

public class Runtime {

    private final Parser parser = new Parser();

    public XValue eval(String input) {
        var program = parser.parseAsBlock(input);
        var result = XResult.of(NONE, program);
        while (!result.rest().isEmpty()) {
            result = evalNext(result.rest());
        }
        return result.value();
    }

    private XResult evalNext(XBlock block) {
        var value = block.get(0);
        var rest = block.rest(0);
        return XResult.of(value, rest);
    }
}
