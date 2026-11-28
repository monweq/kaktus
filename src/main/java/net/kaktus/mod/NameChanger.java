package net.kaktus.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Changes how your name looks on your own screen. */
public final class NameChanger {
    /** null means "use my real name". */
    public static volatile String override;

    public static void change(String name) {
        if (name.equalsIgnoreCase("reset")) {
            override = null;
            Messages.show("Name reset");
        } else {
            override = name;
            Messages.show("Your name is now " + name);
        }
    }

    /** Returns the text with every whole-word copy of your real name swapped out. */
    public static Component replace(Component original) {
        String fake = override;
        if (fake == null || original == null) return original;

        String real = Minecraft.getInstance().getUser().getName();
        Pattern pattern = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(real) + "(?![A-Za-z0-9_])");
        if (!pattern.matcher(original.getString()).find()) return original;

        MutableComponent out = Component.empty();
        original.visit((FormattedText.StyledContentConsumer<Object>) (style, part) -> {
            String swapped = pattern.matcher(part).replaceAll(Matcher.quoteReplacement(fake));
            out.append(Component.literal(swapped).setStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }
}
