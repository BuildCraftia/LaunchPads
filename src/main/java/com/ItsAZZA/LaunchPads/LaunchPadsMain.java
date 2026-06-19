package com.ItsAZZA.LaunchPads;

import com.ItsAZZA.LaunchPads.command.LaunchPadsCommand;
import com.ItsAZZA.LaunchPads.events.OnPlayerTakeDamage;
import com.ItsAZZA.LaunchPads.events.OnSignPlace;
import com.ItsAZZA.LaunchPads.events.OnStep;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public final class LaunchPadsMain extends JavaPlugin {
    public static LaunchPadsMain instance;

    // Bukkit Particle enum constants renamed in 1.20.5 — older configs may still use the old names.
    private static final Map<String, String> LEGACY_PARTICLES = Map.of(
            "EXPLOSION_NORMAL", "POOF",
            "EXPLOSION_LARGE", "EXPLOSION",
            "EXPLOSION_HUGE", "EXPLOSION_EMITTER",
            "VILLAGER_HAPPY", "HAPPY_VILLAGER",
            "VILLAGER_ANGRY", "ANGRY_VILLAGER"
    );

    @Override
    public void onEnable() {
        this.saveDefaultConfig();
        instance = this;
        Bukkit.getServer().getPluginManager().registerEvents(new OnStep(), this);
        Bukkit.getServer().getPluginManager().registerEvents(new OnSignPlace(), this);
        if (getConfig().getBoolean("falldamage.prevent")) {
            Bukkit.getServer().getPluginManager().registerEvents(new OnPlayerTakeDamage(), this);
        }
        this.getCommand("launchpads").setExecutor(new LaunchPadsCommand());
        new Metrics(this, 10774);
    }

    public void setConfig(String path, Object value) {
        this.getConfig().set(path, value);
    }

    /**
     * Resolve a Sound by its legacy enum-style name (e.g. UI_TOAST_IN). On Paper 1.21.8 Sound is a
     * registry-backed interface with no valueOf(), so iterate the registry and match on the OldEnum
     * name or the namespaced key value (ui.toast.in -> UI_TOAST_IN).
     */
    public static Sound soundByName(String string) {
        if (string == null) return null;
        String name = string.toUpperCase();
        for (Sound s : Registry.SOUNDS) {
            if (s.name().equalsIgnoreCase(name)) return s;
            if (s.getKey().getKey().toUpperCase().replace('.', '_').equals(name)) return s;
        }
        return null;
    }

    /** Resolve a Particle by name, mapping pre-1.20.5 enum names (EXPLOSION_LARGE etc.) to current ones. */
    public static Particle particleByName(String string) {
        if (string == null) return null;
        String name = string.toUpperCase();
        try {
            return Particle.valueOf(name);
        } catch (IllegalArgumentException ignored) {
        }
        String mapped = LEGACY_PARTICLES.get(name);
        if (mapped != null) {
            try {
                return Particle.valueOf(mapped);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }
}
