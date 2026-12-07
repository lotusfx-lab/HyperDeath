package dev.hyperdeath.common.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal, dependency-free YAML subset parser/writer for HyperDeath config.
 * Supports: nested maps (indentation), scalar values, comments, quoted strings.
 * This keeps the config system platform- and version-agnostic (no SnakeYAML).
 */
public final class SimpleYaml {

    private SimpleYaml() {}

    public static Map<String, Object> parse(Reader reader) throws IOException {
        List<String> lines = new ArrayList<String>();
        BufferedReader br = new BufferedReader(reader);
        String line;
        while ((line = br.readLine()) != null) {
            lines.add(line);
        }
        ParseState state = new ParseState(lines);
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        parseMap(state, 0, root);
        return root;
    }

    private static void parseMap(ParseState state, int indent, Map<String, Object> target) {
        while (state.index < state.lines.size()) {
            String raw = state.lines.get(state.index);
            if (isBlankOrComment(raw)) {
                state.index++;
                continue;
            }
            int lineIndent = countIndent(raw);
            if (lineIndent < indent) {
                return;
            }
            if (lineIndent > indent) {
                // Skip malformed deeper line to avoid infinite loops.
                state.index++;
                continue;
            }

            String trimmed = raw.trim();
            // List item at this level is not expected in a map context.
            if (trimmed.startsWith("- ")) {
                return;
            }
            int colon = findColon(trimmed);
            if (colon < 0) {
                state.index++;
                continue;
            }

            String key = trimmed.substring(0, colon).trim();
            String valuePart = trimmed.substring(colon + 1).trim();
            state.index++;

            if (valuePart.isEmpty()) {
                int nextIndent = peekNextIndent(state);
                String nextTrimmed = peekNextTrimmed(state);
                if (nextIndent > indent && nextTrimmed.startsWith("- ")) {
                    List<Object> list = new ArrayList<Object>();
                    parseList(state, nextIndent, list);
                    target.put(key, list);
                } else if (nextIndent > indent) {
                    Map<String, Object> child = new LinkedHashMap<String, Object>();
                    parseMap(state, nextIndent, child);
                    target.put(key, child);
                } else {
                    target.put(key, "");
                }
            } else {
                // Support inline simple list: [A, B]
                if (valuePart.startsWith("[") && valuePart.endsWith("]")) {
                    target.put(key, parseInlineList(valuePart));
                } else {
                    target.put(key, parseScalar(valuePart));
                }
            }
        }
    }

    private static void parseList(ParseState state, int indent, List<Object> target) {
        while (state.index < state.lines.size()) {
            String raw = state.lines.get(state.index);
            if (isBlankOrComment(raw)) {
                state.index++;
                continue;
            }
            int lineIndent = countIndent(raw);
            if (lineIndent < indent) return;
            String trimmed = raw.trim();
            if (!trimmed.startsWith("- ")) {
                if (lineIndent == indent) return;
                state.index++;
                continue;
            }
            String valuePart = trimmed.substring(2).trim();
            state.index++;
            if (valuePart.isEmpty()) {
                int nextIndent = peekNextIndent(state);
                if (nextIndent > indent) {
                    Map<String, Object> child = new LinkedHashMap<String, Object>();
                    parseMap(state, nextIndent, child);
                    target.add(child);
                } else {
                    target.add("");
                }
            } else {
                target.add(parseScalar(valuePart));
            }
        }
    }

    private static List<Object> parseInlineList(String value) {
        List<Object> out = new ArrayList<Object>();
        String inner = value.substring(1, value.length() - 1).trim();
        if (inner.isEmpty()) return out;
        // simple split (no nested brackets support needed)
        String[] parts = inner.split(",");
        for (String part : parts) {
            String p = part.trim();
            if (!p.isEmpty()) out.add(parseScalar(p));
        }
        return out;
    }

    private static String peekNextTrimmed(ParseState state) {
        for (int i = state.index; i < state.lines.size(); i++) {
            String raw = state.lines.get(i);
            if (isBlankOrComment(raw)) continue;
            return raw.trim();
        }
        return "";
    }

    private static int peekNextIndent(ParseState state) {
        for (int i = state.index; i < state.lines.size(); i++) {
            String raw = state.lines.get(i);
            if (isBlankOrComment(raw)) continue;
            return countIndent(raw);
        }
        return -1;
    }

    private static boolean isBlankOrComment(String line) {
        String t = line.trim();
        return t.isEmpty() || t.startsWith("#");
    }

    private static int countIndent(String line) {
        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ' ') count++;
            else if (c == '\t') count += 2;
            else break;
        }
        return count;
    }

    private static int findColon(String trimmed) {
        boolean inSingle = false;
        boolean inDouble = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '\'' && !inDouble) inSingle = !inSingle;
            else if (c == '"' && !inSingle) inDouble = !inDouble;
            else if (c == ':' && !inSingle && !inDouble) return i;
        }
        return -1;
    }

    private static Object parseScalar(String value) {
        // Strip inline comment for unquoted values.
        String v = stripInlineComment(value).trim();
        if (v.isEmpty()) return "";
        if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
            String inner = v.substring(1, v.length() - 1);
            if (v.startsWith("\"")) {
                inner = inner.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
            }
            return inner;
        }
        String lower = v.toLowerCase();
        if ("true".equals(lower)) return Boolean.TRUE;
        if ("false".equals(lower)) return Boolean.FALSE;
        if ("null".equals(lower) || "~".equals(lower)) return "";
        // number
        try {
            if (lower.contains(".")) {
                return Double.valueOf(v);
            }
            long n = Long.parseLong(v);
            if (n >= Integer.MIN_VALUE && n <= Integer.MAX_VALUE) return Integer.valueOf((int) n);
            return Long.valueOf(n);
        } catch (NumberFormatException ignored) {
        }
        return v;
    }

    private static String stripInlineComment(String value) {
        boolean inSingle = false;
        boolean inDouble = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\'' && !inDouble) inSingle = !inSingle;
            else if (c == '"' && !inSingle) inDouble = !inDouble;
            else if (c == '#' && !inSingle && !inDouble) {
                // comment only if preceded by whitespace
                if (i == 0 || Character.isWhitespace(value.charAt(i - 1))) {
                    return value.substring(0, i);
                }
            }
        }
        return value;
    }

    public static String toYaml(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        writeMap(sb, map, 0);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void writeMap(StringBuilder sb, Map<String, Object> map, int indent) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            appendIndent(sb, indent);
            sb.append(entry.getKey()).append(":");
            Object value = entry.getValue();
            if (value instanceof Map) {
                sb.append('\n');
                writeMap(sb, (Map<String, Object>) value, indent + 2);
            } else if (value instanceof List) {
                List<?> list = (List<?>) value;
                if (list.isEmpty()) {
                    sb.append(" []\n");
                } else {
                    sb.append('\n');
                    for (Object item : list) {
                        appendIndent(sb, indent + 2);
                        sb.append("- ").append(formatScalar(item)).append('\n');
                    }
                }
            } else {
                sb.append(' ').append(formatScalar(value)).append('\n');
            }
        }
    }

    private static void appendIndent(StringBuilder sb, int indent) {
        for (int i = 0; i < indent; i++) sb.append(' ');
    }

    private static String formatScalar(Object value) {
        if (value == null) return "\"\"";
        if (value instanceof Boolean || value instanceof Number) return String.valueOf(value);
        String s = String.valueOf(value);
        if (s.isEmpty()) return "\"\"";
        boolean needsQuote = s.contains(":") || s.contains("#") || s.contains("\n") || s.startsWith(" ") || s.endsWith(" ")
                || s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false") || s.equalsIgnoreCase("null") || s.equals("~");
        if (needsQuote) {
            return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
        }
        return s;
    }

    private static final class ParseState {
        final List<String> lines;
        int index = 0;
        ParseState(List<String> lines) { this.lines = lines; }
    }
}
