package com.servidor.optimizador;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class NexusOptimizador extends JavaPlugin {

    private BukkitTask tareaLimpieza;
    private static final long INTERVALO_TICKS = 20L * 60L * 5L; // Cada 5 minutos

    @Override
    public void onEnable() {
        tareaLimpieza = Bukkit.getScheduler().runTaskTimer(this, this::optimizarServidor, INTERVALO_TICKS, INTERVALO_TICKS);
        getLogger().info("NexusOptimizador (Java + Bedrock) activado.");
    }

    @Override
    public void onDisable() {
        if (tareaLimpieza != null) {
            tareaLimpieza.cancel();
            tareaLimpieza = null;
        }
    }

    public int optimizarServidor() {
        int limpiados = 0;

        for (World world : Bukkit.getWorlds()) {
            for (Item item : world.getEntitiesByClass(Item.class)) {
                if (item.isValid()) {
                    item.remove();
                    limpiados++;
                }
            }

            for (Chunk chunk : world.getLoadedChunks()) {
                if (!chunk.isForceLoaded() && !tieneJugadorCerca(world, chunk)) {
                    chunk.unload(true);
                }
            }
        }

        System.gc();
        return limpiados;
    }

    private boolean tieneJugadorCerca(World world, Chunk chunk) {
        int cx = chunk.getX();
        int cz = chunk.getZ();

        return world.getPlayers().stream().anyMatch(p -> {
            Chunk pc = p.getLocation().getChunk();
            return Math.abs(pc.getX() - cx) <= 4 && Math.abs(pc.getZ() - cz) <= 4;
        });
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("optserver")) {
            return false;
        }

        int eliminados = optimizarServidor();
        sender.sendMessage(ChatColor.GREEN + "Optimización completada (Java/Bedrock). Ítems limpiados: " + eliminados);
        return true;
    }
}
