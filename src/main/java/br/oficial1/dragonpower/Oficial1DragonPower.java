package br.oficial1.dragonpower;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Oficial1DragonPower extends JavaPlugin implements Listener {

    private static final int EFFECT_DURATION_TICKS = 60;
    private static final int EFFECT_AMPLIFIER = 1; // Força II

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);

        // Verifica o inventário de todos os jogadores a cada segundo.
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updateDragonPower(player);
            }
        }, 1L, 20L);

        getLogger().info("Oficial1DragonPower ativado!");
    }

    @Override
    public void onDisable() {
        // Remove o efeito aplicado pelo plugin ao desligar.
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.removePotionEffect(PotionEffectType.STRENGTH);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTask(this, () -> updateDragonPower(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Não é necessário manter dados do jogador.
    }

    private void updateDragonPower(Player player) {
        if (hasDragonEgg(player)) {
            PotionEffect current = player.getPotionEffect(PotionEffectType.STRENGTH);

            // Renova o efeito para que ele continue ativo enquanto o ovo estiver no inventário.
            if (current == null
                    || current.getAmplifier() < EFFECT_AMPLIFIER
                    || current.getDuration() <= 40) {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.STRENGTH,
                        EFFECT_DURATION_TICKS,
                        EFFECT_AMPLIFIER,
                        false,
                        false,
                        true
                ), true);
            }
        } else {
            // Só remove Força quando não há Ovo de Dragão no inventário.
            player.removePotionEffect(PotionEffectType.STRENGTH);
        }
    }

    private boolean hasDragonEgg(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.DRAGON_EGG) {
                return true;
            }
        }
        return false;
    }
}
