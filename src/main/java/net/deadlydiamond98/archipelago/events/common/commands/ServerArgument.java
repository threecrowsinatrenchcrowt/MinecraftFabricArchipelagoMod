package net.deadlydiamond98.archipelago.events.common.commands;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A server address (host:port, IPv4, [IPv6], optional scheme and path) without quotes, or anything quoted. */
public final class ServerArgument implements ArgumentType<String> {
    private static final List<String> EXAMPLES = List.of("archipelago.gg:38281", "localhost:38281", "192.168.1.5:38281",
            "[::1]:38281", "wss://example.com:38281");
    private static final String LABEL = "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?";
    private static final Pattern ADDRESS = Pattern.compile("(?i)(?:(?:wss?|https?)://)?"
            + "(?:\\[[0-9a-f:.]+(?:%[A-Za-z0-9]+)?]|" + LABEL + "(?:\\." + LABEL + ")*\\.?)"
            + "(?::(\\d{1,5}))?(?:/[^\\s]*)?");
    private static final SimpleCommandExceptionType NOT_AN_ADDRESS = new SimpleCommandExceptionType(new LiteralMessage(
            "Not a server address (like archipelago.gg:38281 or localhost:38281)"));

    public static ServerArgument server() {
        return new ServerArgument();
    }

    public static String get(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && StringReader.isQuotedStringStart(reader.peek())) {
            return reader.readQuotedString();
        }
        int start = reader.getCursor();
        while (reader.canRead() && !Character.isWhitespace(reader.peek())) {
            reader.skip();
        }
        String text = reader.getString().substring(start, reader.getCursor());
        if (!valid(text)) {
            reader.setCursor(start);
            throw NOT_AN_ADDRESS.createWithContext(reader);
        }
        return text;
    }

    public static boolean valid(String text) {
        Matcher matcher = ADDRESS.matcher(text);
        if (text.isEmpty() || !matcher.matches()) {
            return false;
        }
        String port = matcher.group(1);
        if (port == null) {
            return true;
        }
        int value = Integer.parseInt(port);
        return value >= 1 && value <= 65535;
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
