package cmd;

public class Validate {
    public static boolean isValidString(String str) {
        return str.startsWith("\"") && str.endsWith("\"");
    }

    public static boolean isValidCharacterLiteral(String str) {
        return str.startsWith("'") && str.endsWith("'");
    }

    public static boolean isValidIdentifier(String name) {
        return name.matches("[a-zA-Z~^_][a-zA-Z0-9~^_]*");
    }

    public static boolean invalidLabelName(String name) {
        return !name.startsWith(":") || !isValidIdentifier(name.substring(1));
    }

    public static boolean isDefinedLabelName(String name) {
        return Globals.getLabels().containsKey(name);
    }

    public static boolean isDeclaredIdentifier(String name) {
        if (name.startsWith("@")) name = name.toUpperCase();
        return Globals.getIdentifiers().containsKey(name);
    }

    public static boolean isValidVariableName(String name) {
        return isValidIdentifier(name) && !isDeclaredIdentifier(name);
    }

    public static boolean isValidMemoryAddress(String token) {
        return token.startsWith("[") && token.endsWith("]");
    }

    public static boolean isComment(String line) {
        return line.startsWith(";") || line.startsWith("REM ");
    }
}
