package aoc.xlang;

import java.math.BigInteger;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static aoc.xlang.XValue.XNone.NONE;

public sealed interface XValue {

    sealed interface XSeries extends XValue, Iterable<XValue> {
    }

    sealed interface XAssoc extends XValue {
        XValue getByKey(XValue key);
        XValue setByKey(XValue key, XValue value);
        XSeries extractKeys();
        XSeries extractValues();
        Map<XValue, XValue> mapValue();
    }

    record XString(String value) implements XSeries {
        public static XString of(String value) {
            return new XString(value);
        }

        public static XString of(char value) {
            return of(Character.toString(value));
        }

        @Override
        public Iterator<XValue> iterator() {
            return value.chars().mapToObj(c -> (XValue) XString.of((char) c)).iterator();
        }
    }

    record XBlock(List<XValue> elements, Scope scope) implements XSeries, XAssoc {

        public XBlock(List<XValue> elements) {
            this(elements, new Scope());
        }

        public static XBlock of(XValue... values) {
            return new XBlock(Arrays.asList(values));
        }

        public static XBlock of(List<XValue> values) {
            return new XBlock(values);
        }

        public static XBlock of(Collection<? extends XValue> values) {
            return new XBlock(new ArrayList<>(values));
        }

        public boolean isEmpty() {
            return elements.isEmpty();
        }

        public XValue get(int index) {
            return elements.get(index);
        }

        public XBlock rest(int afterIndex) {
            var rest = elements.subList(afterIndex + 1, elements.size());
            return new XBlock(rest);
        }

        public XValue setIndex(int index, XValue value) {
            var list = new ArrayList<>(elements);
            list.set(index, value);
            return XBlock.of(list);
        }

        @Override
        public XValue getByKey(XValue key) {
            for (var i = 0; i < elements.size(); i += 2) {
                var next = i + 1;
                if (elements.get(i).equals(key) && next < elements.size()) {
                    return elements.get(next);
                }
            }
            return XNone.NONE;
        }

        public XValue removeIndex(int index) {
            var list = new ArrayList<>(elements);
            list.remove(index);
            return new XBlock(list, scope);
        }

        public XValue append(XValue value) {
            var elements = new ArrayList<>(elements());
            elements.add(value);
            return XBlock.of(elements);
        }

        @Override
        public XValue setByKey(XValue key, XValue value) {
            for (var i = 0; i < elements.size(); i += 2) {
                var next = i + 1;
                if (elements.get(i).equals(key)) {
                    return setIndex(next, value);
                }
            }
            var list = new ArrayList<XValue>(elements.size() + 2);
            list.addAll(elements);
            list.add(key);
            list.add(value);
            return new XBlock(list);
        }

        @Override
        public XSeries extractKeys() {
            var result = new ArrayList<XValue>();
            for (var i = 0; i < elements.size(); i += 2) {
                result.add(elements.get(i));
            }
            return XBlock.of(result);
        }

        @Override
        public XSeries extractValues() {
            var result = new ArrayList<XValue>();
            for (var i = 1; i < elements.size(); i += 2) {
                result.add(elements.get(i));
            }
            return XBlock.of(result);
        }

        @Override
        public Map<XValue, XValue> mapValue() {
            var map = new HashMap<XValue, XValue>();
            for (var i = 0; i < elements.size(); i += 2) {
                var value = (i + 1) < elements.size() ? elements.get(i + 1) : NONE;
                map.put(elements.get(i), value);
            }
            return map;
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof XBlock other)) {
                return false;
            }
            return elements.equals(other.elements);
        }

        @Override
        public int hashCode() {
            return elements.hashCode();
        }

        @Override
        public Iterator<XValue> iterator() {
            return elements.iterator();
        }

        public Stream<XValue> stream() {
            return elements.stream();
        }

        public int size() {
            return elements.size();
        }

        public XBlock concat(XBlock other) {
            var list = new ArrayList<XValue>(elements.size() + other.size());
            list.addAll(elements);
            list.addAll(other.elements());
            return XBlock.of(list);
        }

        public XBlock take(int number) {
            return XBlock.of(elements.subList(0, number));
        }

        public XValue sortAsc() {
            var list = new ArrayList<>(elements);
            list.sort(Builtins::compareValues);
            return XBlock.of(list);
        }

        public XValue sortDesc() {
            var list = new ArrayList<>(elements);
            list.sort((l, r) -> Builtins.compareValues(r, l));
            return XBlock.of(list);
        }

        public XValue toMap() {
            var map = new HashMap<XValue, XValue>();
            for (var i = 0; i < elements.size(); i += 2) {
                var key = elements.get(i);
                var value = (i + 1) < elements.size() ? elements.get(i + 1) : NONE;
                map.put(key, value);
            }
            return new XMap(map);
        }

        public XBoolean contains(XValue value) {
            return XBoolean.valueOf(elements.contains(value));
        }

        public XValue reverse() {
            return new XBlock(elements.reversed());
        }
    }

    record XMap(Map<XValue, XValue> map) implements XAssoc {
        @Override
        public XValue getByKey(XValue key) {
            return nullAsNone(map.get(key));
        }

        @Override
        public XValue setByKey(XValue key, XValue value) {
            var newMap = new HashMap<>(map);
            newMap.put(key, value);
            return new XMap(newMap);
        }

        @Override
        public XSeries extractKeys() {
            return XBlock.of(map.keySet());
        }

        @Override
        public XSeries extractValues() {
            return XBlock.of(map.values());
        }

        @Override
        public Map<XValue, XValue> mapValue() {
            return new HashMap<>(map);
        }

        private XValue nullAsNone(XValue value) {
            return value == null ? XNone.NONE : value;
        }
    }

    record XNumber(BigInteger value) implements XValue {
        public static XNumber of(int value) {
            return new XNumber(BigInteger.valueOf(value));
        }
        public int intValue() {
            return value.intValue();
        }
    }

    record XWord(String value) implements XValue {
        public static XWord of(String value) {
            return new XWord(value);
        }
    }

    record XGetWord(String value) implements XValue {
        public static XGetWord of(String value) {
            return new XGetWord(value);
        }
    }

    record XSetWord(String value) implements XValue {
        public static XSetWord of(String value) {
            return new XSetWord(value);
        }
    }

    record XLitWord(String value) implements XValue {
        public static XLitWord of(String value) {
            return new XLitWord(value);
        }
    }

    record XBoolean(boolean value) implements XValue {
        public static final XBoolean TRUE = new XBoolean(true);
        public static final XBoolean FALSE = new XBoolean(false);
        public static XBoolean valueOf(boolean b) {
            return b ? TRUE : FALSE;
        }
    }

    record XNone() implements XValue {
        public static final XNone NONE = new XNone();
    }

    sealed interface XFunction extends XValue {
        Scope declarationScope();
        List<XWord> parameters();
    }

    record XBuiltinFunction(Scope declarationScope, List<XWord> parameters, BiFunction<Scope, Scope, XValue> function) implements XFunction {
        public static XBuiltinFunction of(Scope declarationScope, List<XWord> parameters, BiFunction<Scope, Scope, XValue> function) {
            return new XBuiltinFunction(declarationScope, parameters, function);
        }
    }

    record XUserFunction(Scope declarationScope, List<XWord> parameters, XBlock body) implements XFunction {
        public static XUserFunction of(Scope declarationScope, List<XWord> parameters, XBlock body) {
            return new XUserFunction(declarationScope, parameters, body);
        }
    }

    record XResult(XValue value, XBlock rest) {
        public static XResult of(XValue value, XBlock rest) {
            return new XResult(value, rest);
        }
    }
}
