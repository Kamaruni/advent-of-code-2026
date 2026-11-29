package aoc.xlang;

import aoc.xlang.XValue.*;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Set;

public class Parser {

    public XValue parseValue(String input) {
        var parser = new StatefulParser(input);
        return parser.parseValue();
    }

    private static final class StatefulParser {

        private static final Set<Character> NON_WORD_CHARACTERS = Set.of(
            '"', '[', ']', '\0', ':'
        );

        private int position = 0;
        private final String input;

        public StatefulParser(String input) {
            this.input = input;
        }

        public XValue parseValue() {
            XValue result = null;

            skipWhitespace();

            result = tryParseString();

            if (result == null) {
                result = tryParseBlock();
            }

            if (result == null) {
                result = tryParseNumber();
            }

            if (result == null) {
                result = tryParseWord();
            }

            return result;
        }

        private void skipWhitespace() {
            while (Character.isWhitespace(currentChar())) {
                next();
            }
        }

        private XValue tryParseString() {
            if (currentChar() != '"') {
                return null;
            }
            next();

            var sb = new StringBuilder();
            while (currentChar() != '"') {
                sb.append(currentChar());
                next();
            }
            next();

            return XString.of(sb.toString());
        }

        private XValue tryParseBlock() {
            if (currentChar() != '[') {
                return null;
            }
            next();

            var elements = new ArrayList<XValue>();
            while (currentChar() != ']') {
                elements.add(parseValue());
                skipWhitespace();
            }
            next();

            return new XBlock(elements);
        }

        private XValue tryParseNumber() {
            if (!Character.isDigit(currentChar())) {
                return null;
            }

            var sb = new StringBuilder();
            while (Character.isDigit(currentChar())) {
                sb.append(currentChar());
                next();
            }

            return new XNumber(new BigInteger(sb.toString()));
        }

        private XValue tryParseWord() {
            var getWord = false;
            var litWord = false;
            if (currentChar() == ':') {
                getWord = true;
                next();
            } else if (currentChar() == '\'') {
                litWord = true;
                next();
            }

            if (NON_WORD_CHARACTERS.contains(currentChar())) {
                return null;
            }

            var sb = new StringBuilder();
            while (!NON_WORD_CHARACTERS.contains(currentChar()) && !Character.isWhitespace(currentChar())) {
                sb.append(currentChar());
                next();
            }

            if (!getWord && !litWord && currentChar() == ':') {
               next();
               return XSetWord.of(sb.toString());
            }

            if (getWord) {
                return XGetWord.of(sb.toString());
            } else if (litWord) {
                return XLitWord.of(sb.toString());
            }

            return XWord.of(sb.toString());
        }

        private char currentChar() {
            if (position >= input.length()) {
                return '\0';
            }
            return input.charAt(position);
        }

        private void next() {
            position++;
        }
    }
}
