package com.gokturksmp.tab;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GokturkTabPaper extends JavaPlugin implements Listener {

    private List<String> swayFrames = new ArrayList<>();
    private String flagPrefix = "&4[&c☪★&4] ";
    private String footerText = "&7GöktürkSMP'yi &c%online% &7oynuyor";
    private String animationLocation = "header";
    private String animationType = "sway";
    private String animatedText = "&c&lGöktürk&f&lSMP";
    private int swayIntervalTicks = 3;
    private int frameIndex = 0;

    private static final String[] PULSE_PREFIXES = {
        "&4&l", "&c&l", "&f&l", "&c&l", "&4&l"
    };

    private static final String[] DOT_SUFFIXES = {
        "", " &c.", " &c..", " &c..."
    };

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadTabSettings();

        Bukkit.getPluginManager().registerEvents(this, this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            int maxFrames = getFrameCount();
            if (maxFrames > 0) {
                frameIndex = (frameIndex + 1) % maxFrames;
            }
            updateAllTabs();
        }, 0L, swayIntervalTicks);
    }

    private int getFrameCount() {
        switch (animationType) {
            case "pulse":
                return PULSE_PREFIXES.length;
            case "dots":
                return DOT_SUFFIXES.length;
            case "sway":
            default:
                return Math.max(1, swayFrames.size());
        }
    }

    private String getCurrentAnimationFrame() {
        switch (animationType) {
            case "pulse": {
                String clean = ChatColor.stripColor(colorize(animatedText));
                String prefix = colorize(PULSE_PREFIXES[frameIndex % PULSE_PREFIXES.length]);
                return prefix + clean;
            }
            case "dots": {
                String base = colorize(animatedText);
                String suffix = colorize(DOT_SUFFIXES[frameIndex % DOT_SUFFIXES.length]);
                return base + suffix;
            }
            case "sway":
            default: {
                if (swayFrames.isEmpty()) {
                    return colorize(animatedText);
                }
                return swayFrames.get(frameIndex % swayFrames.size());
            }
        }
    }

    private void loadTabSettings() {
        reloadConfig();
        swayIntervalTicks = Math.max(1, getConfig().getInt("sway-interval-ticks", 3));
        flagPrefix = colorize(getConfig().getString("flag-prefix", "&4[&c☪★&4] "));
        footerText = colorize(getConfig().getString("footer-text", "&7GöktürkSMP'yi &c%online% &7oynuyor"));
        animationLocation = getConfig().getString("animation-location", "header").toLowerCase(Locale.ROOT);
        animationType = getConfig().getString("animation-type", "sway").toLowerCase(Locale.ROOT);
        animatedText = getConfig().getString("animated-text", "&c&lGöktürk&f&lSMP");

        List<String> rawFrames = getConfig().getStringList("sway-frames");
        swayFrames.clear();
        if (rawFrames.isEmpty()) {
            swayFrames.add(colorize(animatedText));
        } else {
            for (String frame : rawFrames) {
                swayFrames.add(colorize(frame));
            }
        }
        frameIndex = 0;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        updatePlayerTab(event.getPlayer());
    }

    private void updateAllTabs() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updatePlayerTab(player);
        }
    }

    private void updatePlayerTab(Player player) {
        int onlineCount = Bukkit.getOnlinePlayers().size();
        int ping = player.getPing();

        ChatColor pingColor;
        if (ping < 80) {
            pingColor = ChatColor.GREEN;
        } else if (ping < 160) {
            pingColor = ChatColor.YELLOW;
        } else {
            pingColor = ChatColor.RED;
        }

        String activeAnim = getCurrentAnimationFrame();
        String resolvedFooter = footerText.replace("%online%", String.valueOf(onlineCount));

        String headerText;
        String finalFooterText;
        String extraTabSuffix = "";

        switch (animationLocation) {
            case "footer":
                headerText = colorize("&c&lGöktürk&f&lSMP");
                finalFooterText = resolvedFooter + "\n" + activeAnim;
                break;
            case "tab-name":
                headerText = colorize("&c&lGöktürk&f&lSMP");
                finalFooterText = resolvedFooter;
                extraTabSuffix = " " + activeAnim;
                break;
            case "header":
            default:
                headerText = activeAnim;
                finalFooterText = resolvedFooter;
                break;
        }

        String tabName = flagPrefix + ChatColor.WHITE + player.getName() + " " + pingColor + ping + "ms" + extraTabSuffix;
        player.setPlayerListName(tabName);

        String header = "\n" + headerText + "\n";
        String footer = "\n" + finalFooterText + "\n";

        player.setPlayerListHeaderFooter(header, footer);
    }
}
