package aoc.xlang;

import aoc.xlang.XValue.XGetWord;
import aoc.xlang.XValue.XSetWord;
import aoc.xlang.XValue.XWord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static aoc.xlang.XValue.XNone.NONE;

public class Scope {

    private final Scope parent;
    private final Map<String, XValue> bindings;
    private final List<String> stack;

    public Scope() {
        this(null, new ArrayList<>());
    }

    private Scope(Scope parent, List<String> stack) {
        this.parent = parent;
        this.bindings = new HashMap<>();
        this.stack = stack;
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

    public Scope createChildScope(List<String> stack) {
        return new Scope(this, stack);
    }

    public Scope parent() {
        if (parent == null) {
            throw new IllegalStateException("Tried to access parent of root scope");
        }
        return parent;
    }

    public List<String> advanceStack(String context) {
        var result = new ArrayList<String>(stack.size() + 1);
        result.addAll(stack);
        result.add(context);
        return result;
    }

    public void printStackTrace(String errorMessage) {
        var sb = new StringBuilder(errorMessage).append("\n");
        for (int i = stack.size() - 1; i >= 0; i--) {
            var context = stack.get(i);
            sb.append("  ").append(context).append("\n");
        }
        System.out.println(sb);
    }
}
