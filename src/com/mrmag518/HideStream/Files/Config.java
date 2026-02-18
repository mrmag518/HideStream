package com.mrmag518.HideStream.Files;

import com.mrmag518.HideStream.Main;
import com.mrmag518.HideStream.Util.Log;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.World;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class Config {
    private static FileConfiguration config = null;
    private static File configFile = null;
    
    public static boolean       ENABLED;
    public static boolean       UPDATE_CHECK;
    public static boolean       PPT_ENABLED;
    public static boolean       PPT_STREAM_ENABLED_BY_DEF;
    public static String        NO_ACCESS_MESSAGE;
    
    public static boolean       JOIN_HIDE;
    public static boolean       JOIN_USE_PERMS;
    public static int           JOIN_ONLINE_AMOUNT;
    public static List<String>  JOIN_EXCLUDED_WORLDS;
    
    public static boolean       QUIT_HIDE;
    public static boolean       QUIT_USE_PERMS;
    public static int           QUIT_ONLINE_AMOUNT;
    public static List<String>  QUIT_EXCLUDED_WORLDS;
    
    public static boolean       KICK_HIDE;
    public static boolean       KICK_USE_PERMS;
    public static int           KICK_ONLINE_AMOUNT;
    public static List<String>  KICK_EXCLUDED_WORLDS;
    
    public static boolean       DEATH_HIDE;
    public static boolean       DEATH_USE_PERMS;
    public static int           DEATH_ONLINE_AMOUNT;
    public static List<String>  DEATH_EXCLUDED_WORLDS;
    
    public static void init() {
        reload(); load(); reload();
    }
    
    private static List<String> getExcludedWorlds(String section) {
        if (config.get(section + ".ExcludedWorlds") != null) {
            List<?> raw = config.getList(section + ".ExcludedWorlds");
            List<String> out = new ArrayList<>();
            if (raw != null) for (Object o : raw) if (o != null) out.add(o.toString());
            return out;
        }
        List<?> rawAffected = config.getList(section + ".AffectedWorlds");
        if (rawAffected != null && !rawAffected.isEmpty()) {
            List<String> affected = new ArrayList<>();
            for (Object o : rawAffected) if (o != null) affected.add(o.toString());
            List<String> excluded = new ArrayList<>();
            for (World w : Bukkit.getServer().getWorlds()) {
                if (!affected.contains(w.getName())) excluded.add(w.getName());
            }
            return excluded;
        }
        return new ArrayList<>();
    }
    
    private static void load() {
        config.options().header("If you need help with these settings, please visit\n"
                + "https://dev.bukkit.org/projects/hidestream/pages/config-explanation\n"
                + "ExcludedWorlds: worlds in this list are excluded (all other worlds are affected). Empty = all worlds affected.\n");

        config.addDefault("Enabled", true);
        config.addDefault("CheckForUpdates", true);
        config.addDefault("NoCommandPermissionMsg", "&cYou do not have permission to do that!");
        
        config.addDefault("PerPlayerToggle.Enable", false);
        
        for(String s : new String[]{"Join", "Quit", "Kick", "Death"}) {
            if(config.get(s + ".Enabled") != null) {
                config.set(s + ".Hide" + s, config.getBoolean(s + ".Enabled"));
                config.set(s + ".Enabled", null);
            }
            
            config.addDefault(s + ".Hide" + s, true);
            config.addDefault(s + ".NeedsToBeOnline", 0);
            if(!s.equals("Death")) {
                config.addDefault(s + ".OnlyForNewPlayers", false);
                config.addDefault(s + ".OnlyForOldPlayers", false);
            }
            config.addDefault(s + ".Permissions.UsePermissions", false);
            config.addDefault(s + ".Permissions.HideOnlyIfHasPermission", false);
            config.addDefault(s + ".Permissions.HideOnlyIfWithoutPermission", false);
            config.addDefault(s + ".ExcludedWorlds", new ArrayList<String>());
        }
        
        getConfig().options().copyDefaults(true);
        save();
        
        ENABLED = config.getBoolean("Enabled");
        UPDATE_CHECK = config.getBoolean("CheckForUpdates");
        NO_ACCESS_MESSAGE = config.getString("NoCommandPermissionMsg");
        PPT_ENABLED = config.getBoolean("PerPlayerToggle.Enable");
        PPT_STREAM_ENABLED_BY_DEF = config.getBoolean("PerPlayerToggle.StreamEnabledByDefault");
        
        JOIN_HIDE = config.getBoolean("Join.HideJoin");
        JOIN_USE_PERMS = config.getBoolean("Join.Permissions.UsePermissions");
        JOIN_ONLINE_AMOUNT = config.getInt("Join.NeedsToBeOnline");
        JOIN_EXCLUDED_WORLDS = getExcludedWorlds("Join");
        
        QUIT_HIDE = config.getBoolean("Quit.HideQuit");
        QUIT_USE_PERMS = config.getBoolean("Quit.Permissions.UsePermissions");
        QUIT_ONLINE_AMOUNT = config.getInt("Quit.NeedsToBeOnline");
        QUIT_EXCLUDED_WORLDS = getExcludedWorlds("Quit");
        
        KICK_HIDE = config.getBoolean("Kick.HideKick");
        KICK_USE_PERMS = config.getBoolean("Kick.Permissions.UsePermissions");
        KICK_ONLINE_AMOUNT = config.getInt("Kick.NeedsToBeOnline");
        KICK_EXCLUDED_WORLDS = getExcludedWorlds("Kick");
        
        DEATH_HIDE = config.getBoolean("Death.HideDeath");
        DEATH_USE_PERMS = config.getBoolean("Death.Permissions.UsePermissions");
        DEATH_ONLINE_AMOUNT = config.getInt("Death.NeedsToBeOnline");
        DEATH_EXCLUDED_WORLDS = getExcludedWorlds("Death");
    }
    
    public static void reload() {
        if(configFile == null) {
            configFile = new File(Main.instance.getDataFolder(), "config.yml");
        }
        config = YamlConfiguration.loadConfiguration(configFile);
    }
    
    public static FileConfiguration getConfig() {
        if(config == null) reload();
        return config;
    }
    
    public static void save() {
        if(config == null || configFile == null) {
            return;
        }
        
        try {
            config.save(configFile);
        } catch(IOException ex) {
            Log.severe("Could not save config.yml to " + configFile.getAbsolutePath());
        }
    }
    
    public static String colorize(String s) {
        if(s == null) return "";
        return s.replaceAll("&([0-9a-f])", "\u00A7$1");
    }
}
