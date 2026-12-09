package com.gokturksmp.tab;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class GokturkTabPaper extends JavaPlugin implements Listener {

    // En ustteki "GöktürkSMP" yazisinin saga-sola sallanma animasyonu
    private static final String[] SWAY_FRAMES = {
        ChatColor.DARK_RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.GRAY + "" + ChatColor.BOLD + "SMP",
        " " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP",
        "  " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP",
        "   " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP",
        "    " + ChatColor.DARK_RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.GRAY + "" + ChatColor.BOLD + "SMP",
        "   " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP",
        "  " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP",
        " " + ChatColor.RED + "" + ChatColor.BOLD + "Göktürk" + ChatColor.WHITE + "" + ChatColor.BOLD + "SMP"
    };

    private int frameIndex = 0;

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);

        // Her 3 tickte bir sallanma karesini gunceller
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            frameIndex = (frameIndex + 1) % SWAY_FRAMES.length;
            updateAllTabs();
        }, 0L, 3L);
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

        // Sadece Tab listesindeki satir (oyun ici isim etiketine dokunmaz)
        String flag = ChatColor.DARK_RED + "[" + ChatColor.RED + "☪★" + ChatColor.DARK_RED + "] ";
        String tabName = flag + ChatColor.WHITE + player.getName() + " " + pingColor + ping + "ms";
        player.setPlayerListName(tabName);

        // En ust: Sallanan GokturkSMP | En alt: Oyuncu sayisi
        String header = "\n" + SWAY_FRAMES[frameIndex] + "\n";
        String footer = "\n" + ChatColor.GRAY + "GöktürkSMP'yi " + ChatColor.RED + onlineCount + ChatColor.GRAY + " oynuyor" + "\n";

        player.setPlayerListHeaderFooter(header, footer);
    }
      }
