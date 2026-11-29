package aoc.xlang;

public class Runtime {

    private final Parser parser;
    private final Scope scope;
    private final Evaluator evaluator;

    public Runtime() {
        parser = new Parser();
        scope = new Scope();
        evaluator = new Evaluator();
        Builtins.registerInScope(scope);
        Mezzanine.register(this);
    }

    public XValue eval(String input) {
        var program = parser.parseAsBlock(input);
        return evaluator.eval(scope, program);
    }
}
