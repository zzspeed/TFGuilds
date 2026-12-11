package me.totalfreedom.tfguilds.listener;

import me.totalfreedom.tfguilds.Common;
import me.totalfreedom.tfguilds.TFGuilds;
import me.totalfreedom.tfguilds.config.ConfigEntry;
import me.totalfreedom.tfguilds.guild.Guild;
import me.totalfreedom.tfguilds.guild.User;
import me.totalfreedom.tfguilds.util.GUtil;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.ChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ChatListener implements Listener
{

    public ChatListener(TFGuilds plugin)
    {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    // Guild state and the optional TFM bridge are not thread-safe.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerChat(ChatEvent event)
    {
        Player player = event.getPlayer();
        Guild guild = Guild.getGuild(player);
        if (guild == null)
        {
            return;
        }

        if (Common.GUILD_CHAT.contains(player))
        {
            event.setCancelled(true);
            guild.chat(player, PlainTextComponentSerializer.plainText().serialize(event.message()), false);
            return;
        }

        if (!ConfigEntry.GUILD_TAGS.getBoolean())
        {
            return;
        }

        User user = User.getUserFromPlayer(player);
        if (guild.canUseTag() && guild.getTag() != null && user != null && user.displayTag())
        {
            int maxLength = ConfigEntry.GLOBAL_TAG_MAX_LENGTH.getInteger();
            String tfmTag = TFGuilds.getPlugin().getTfmBridge().getTag(player);
            if (tfmTag != null && maxLength > 0)
            {
                int length = GUtil.removeColorCodes(tfmTag).length() + GUtil.removeColorCodes(guild.getTag()).length();
                if (length > maxLength)
                {
                    TFGuilds.getPlugin().getTfmBridge().clearTag(player);
                }
            }
            Component prefix = GUtil.legacyComponent(GUtil.colorize(guild.getTag().replace("%rank%", guild.getPlayerRank(player))));
            ChatRenderer previous = event.renderer();
            event.renderer((source, displayName, message, viewer) -> Component.empty()
                    .append(prefix)
                    .append(Component.space())
                    .append(previous.render(source, displayName, message, viewer)));
        }
    }
}
