package aoc.xlang;

import aoc.xlang.XValue.XGetWord;
import aoc.xlang.XValue.XSetWord;
import aoc.xlang.XValue.XWord;

import java.util.HashMap;
import java.util.Map;

import static aoc.xlang.XValue.XNone.NONE;

public class Scope {

    private final Scope parent;
    private final Map<String, XValue> bindings;

    public Scope() {
        this(null);
    }

    private Scope(Scope parent) {
        this.parent = parent;
        this.bindings = new HashMap<>();
    }

    public void setValue(XSetWord word, XValue value) {
        setValue(word.value(), value);
    }

    public void setValue(XWord word, XValue value) {
        setValue(word.value(), value);
    }

    public Scope setValue(String word, XValue value) {
        bindings.put(word, value);
        return this;
    }

    public XValue getValue(XGetWord word) {
        return getValue(word.value());
    }

    public XValue getValue(XWord word) {
        return getValue(word.value());
    }

    public XValue getValue(String word) {
        var result = bindings.get(word);
        if (result == null && parent != null) {
            return parent.getValue(word);
        } else if (result == null) {
            throw new IllegalStateException("Unbound value: " + word);
        }
        return result;
    }

    public Scope createChildScope() {
        return new Scope(this);
    }

    public Scope parent() {
        if (parent == null) {
            throw new IllegalStateException("Tried to access parent of root scope");
        }
        return parent;
    }
}
