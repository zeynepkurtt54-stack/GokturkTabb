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
                return base + suffix
                    
