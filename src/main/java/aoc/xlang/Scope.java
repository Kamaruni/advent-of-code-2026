package aoc.xlang;

import aoc.xlang.XValue.XGetWord;
import aoc.xlang.XValue.XSetWord;
import aoc.xlang.XValue.XWord;

import java.util.HashMap;
import java.util.Map;

class Scope {

    private final Map<String, XValue> bindings = new HashMap<>();

    public void setValue(XSetWord word, XValue value) {
        bindings.put(word.value(), value);
    }

    public XValue getValue(XGetWord word) {
        return bindings.get(word.value());
    }

    public XValue getValue(XWord word) {
        return bindings.get(word.value());
    }
}
