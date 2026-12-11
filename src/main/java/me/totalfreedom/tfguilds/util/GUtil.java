package me.totalfreedom.tfguilds.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.totalfreedom.tfguilds.TFGuilds;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class GUtil
{

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("EEE d MMM yyyy HH:mm:ss");
    private static final List<String> BLACKLISTED_NAMES_AND_TAGS = Arrays.asList(
            "admin", "owner", "moderator", "developer", "console", "dev", "staff",
            "mod", "sra", "sta", "sa", "super admin", "telnet admin", "senior admin",
            "trial mod", "trial moderator", "trialmod", "trialmoderator");
    private static final Pattern HEX_COLOR = Pattern.compile("&#([a-f0-9A-F]{6})");
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    public static String colorize(String string)
    {
        if (string == null)
        {
            return null;
        }
        String expanded = HEX_COLOR.matcher(string).replaceAll(match -> {
            StringBuilder hex = new StringBuilder("\u00a7x");
            for (char digit : match.group(1).toLowerCase(java.util.Locale.ROOT).toCharArray())
            {
                hex.append('\u00a7').append(digit);
            }
            return Matcher.quoteReplacement(hex.toString());
        });
        return ChatColor.translateAlternateColorCodes('&', expanded);
    }

    public static Component legacyComponent(String string)
    {
        return LEGACY.deserialize(string);
    }

    public static String removeColorCodes(String string)
    {
        return string == null ? null : ChatColor.stripColor(colorize(string).replaceAll("(?i)\u00a7x", ""));
    }

    public static boolean containsBlacklistedWord(String string)
    {
        for (String blacklist : BLACKLISTED_NAMES_AND_TAGS)
        {
            if (string.contains(blacklist))
            {
                return true;
            }
        }
        return false;
    }

    public static List<String> getPlayerNames()
    {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers())
        {
            if (!TFGuilds.getPlugin().getTfmBridge().isVanished(player))
            {
                names.add(player.getName());
            }
        }
        return names;
    }

    public static String formatTime(long time)
    {
        Date date = new Date(time);
        return DATE_FORMAT.format(date);
    }
}
