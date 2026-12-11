package ru.ArAdSn.infrastructure;

import java.util.*;

/** Минимальный JSON для массива объектов с плоскими полями (string/number/boolean/null). */
final class SimpleJson {

    private SimpleJson() {}

    // ---------------- Serialize ----------------

    static String stringify(List<Map<String, Object>> objects) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < objects.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(stringifyObject(objects.get(i)));
        }
        return sb.append("]").toString();
    }

    private static String stringifyObject(Map<String, Object> obj) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : obj.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(quote(e.getKey())).append(":");
            Object v = e.getValue();
            if (v == null)                      sb.append("null");
            else if (v instanceof String)       sb.append(quote((String) v));
            else if (v instanceof Number ||
                    v instanceof Boolean)      sb.append(v);
            else throw new IllegalArgumentException("Unsupported: " + v.getClass());
        }
        return sb.append("}").toString();
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:   sb.append(c);
            }
        }
        return sb.append("\"").toString();
    }

    // ---------------- Parse ----------------

    static List<Map<String, Object>> parseArrayOfObjects(String json) {
        Parser p = new Parser(json);
        p.skipWs();
        p.expect('[');
        List<Map<String, Object>> out = new ArrayList<>();
        p.skipWs();
        if (p.peek() == ']') { p.pos++; return out; }
        while (true) {
            out.add(p.parseObject());
            p.skipWs();
            char c = p.next();
            if (c == ']') return out;
            if (c != ',') throw p.error("expected , or ]");
        }
    }

    private static final class Parser {
        final String s; int pos;
        Parser(String s) { this.s = s; }

        char peek()      { return s.charAt(pos); }
        char next()      { return s.charAt(pos++); }
        void expect(char c) { char g = next(); if (g != c) throw error("expected '" + c + "' got '" + g + "'"); }
        void skipWs()    { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
        RuntimeException error(String msg) {
            return new IllegalArgumentException("JSON error @" + pos + ": " + msg);
        }

        Map<String, Object> parseObject() {
            skipWs(); expect('{');
            Map<String, Object> obj = new LinkedHashMap<>();
            skipWs();
            if (peek() == '}') { pos++; return obj; }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs(); expect(':');
                skipWs();
                obj.put(key, parseValue());
                skipWs();
                char c = next();
                if (c == '}') return obj;
                if (c != ',') throw error("expected , or }");
            }
        }

        Object parseValue() {
            char c = peek();
            if (c == '"') return parseString();
            if (c == 't') { word("true");  return Boolean.TRUE;  }
            if (c == 'f') { word("false"); return Boolean.FALSE; }
            if (c == 'n') { word("null");  return null;          }
            return parseNumber();
        }

        void word(String w) { if (!s.startsWith(w, pos)) throw error("expected " + w); pos += w.length(); }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = next();
                    switch (e) {
                        case '"':  sb.append('"');  break;
                        case '\\': sb.append('\\'); break;
                        case '/':  sb.append('/');  break;
                        case 'n':  sb.append('\n'); break;
                        case 'r':  sb.append('\r'); break;
                        case 't':  sb.append('\t'); break;
                        case 'b':  sb.append('\b'); break;
                        case 'f':  sb.append('\f'); break;
                        case 'u':
                            sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            pos += 4; break;
                        default: throw error("bad escape \\" + e);
                    }
                } else sb.append(c);
            }
        }

        Number parseNumber() {
            int start = pos;
            if (peek() == '-') pos++;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (!(Character.isDigit(c) || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-')) break;
                pos++;
            }
            String n = s.substring(start, pos);
            return (n.contains(".") || n.contains("e") || n.contains("E"))
                    ? Double.parseDouble(n)
                    : Long.parseLong(n);
        }
    }
}