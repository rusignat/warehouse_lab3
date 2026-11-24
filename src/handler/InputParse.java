package handler;

import java.util.ArrayList;
import java.util.List;

public class InputParse {
    private InputParse() {};

    public static List<String> parseTokens(String input) {
        List<String> parametersInput = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean isQuotes = false;
        for (char c : input.trim().toCharArray()) {
            if (c == '"') {
                isQuotes = !isQuotes;
            }
            else if (c == ' ' && !isQuotes) {
                if (!current.isEmpty()) {
                    parametersInput.add(current.toString());
                    current.setLength(0);
                }
            }
            else {
                if (c == ' ' && (current.isEmpty() || current.charAt(current.length()-1) == ' ')) continue;
                current.append(c);
            }
        }
        if (!current.isEmpty()) {
            parametersInput.add(current.toString());
        }
        if (isQuotes) throw new IllegalArgumentException("Ошибка: в запросе пропущена кавычка \"");

        return parametersInput;
    }

    public static int parseToInt(String value, String name) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка: " + name + " должно быть целым числом, получено '" + value + "'");
        }
    }

    public static double parseToDouble(String value, String name) {
        try {
            double result = Double.parseDouble(value);
            if (!Double.isFinite(result)) throw new NumberFormatException();
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка: " + name + " должно быть числом, получено '" + value + "'");
        }
    }
}
