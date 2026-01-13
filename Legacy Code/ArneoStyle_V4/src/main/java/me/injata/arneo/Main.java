package me.injata.arneo;

import com.destroystokyo.paper.ParticleBuilder;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import me.injata.arneo.admin.*;
import me.injata.arneo.clans.ClanHandler;
import me.injata.arneo.clans.MarriageHandler;
import me.injata.arneo.combat.*;
import me.injata.arneo.duels.DuelHandler;
import me.injata.arneo.itemstuff.*;
import me.injata.arneo.npcstuff.Blacksmith;
import me.injata.arneo.npcstuff.NPCShop;

import me.injata.arneo.rubiks.RubiksCube;
import me.injata.arneo.rubiks.RubiksScrambler;
import me.injata.arneo.timerewards.TimedReward;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


//todo: duels plugin//gun duels + support n players, integrate with clan for war mode / clan ffa


//daily reward


//add rubiks cube


//clan level 1 = 4 players max, clan level 2 = 5 players,3=6, 4=7, 5=10 players
//level 1= 4 slots vault, level 2 = 9 slots, level 3 slots = 13, level 4 = 18, level 5 = 27 level 6 = 36, level 7 = 45


//clan wars
//clan cosmetics color for clan level, perhaps clans can buy home, particle effect?


//to enchant, must have number of kills using item
//accesory bag: command accessed inventory where you can put abillity modifiers (and medals)//this bag will contain the ability to hide, air assasinate, strength chain etc
//reforge

//accessories that increase player health, perhaps leveling up increases player health slightly too


//list of plugins this is essentially in one: duels, custom items, assassins abillities, parkour, clans, chestloot, cosmetics, randomtp
//the ParticleEffect class is not made by me
public class Main extends JavaPlugin implements Listener, CommandExecutor {


    private static final int INTERACT_COOLDOWN = 200;

    private static final String DENY_MESSAGE = "§cWait before doing this";


    public static final String IS_INT_REGEX = "^-?\\d+$";

    private String currentEvent = "";
    private ConsoleCommandSender console;



    private CombatTag combatTag;
    private Scores scores;

    private Cosmetics cosmetics;

    private Bounty bounty;

    private ChatGame chatGame;

    private ClanHandler clanHandler;

    private MarriageHandler marriageHandler;

    private AdminHandler adminHandler;

    private ReportHandler reportHandler;

    private CustomContents customContents;

    private DuelHandler duelHandler;

    private EasterEggs easterEggs;

    private CustomItems customItems;

    private PiggyBank piggyBank;

    private AccessoryBag accessoryBag;

    private Experience experience;

    private Playtime playTime;

    private NPCShop npcShop;

    private Ranks ranks;

    private RubiksCube rubiksCube;

    private Blacksmith blacksmith;
    private TrophyBag trophyBag;

    private Information information;
    private BadApple badApple;

    private CrouchBarriers crouchBarriers;
    private CustomItemActions customItemActions;

    private BlockProtection blockProtection;

    private BlockCommands blockCommands;

    private ChestLoot chestLoot;

    private BlockParticles blockParticles;

    private Sitting sitting;

    private GlassBreaker glassBreaker;
    private Recording recording;

    private Holograms holograms;

    private Calendar calendar;

    private MoneyHandler moneyHandler;

    private TimedReward guiInteractTiming;

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (cmd.getName().equalsIgnoreCase("hub") || cmd.getName().equalsIgnoreCase("lobby")) {
            Bukkit.dispatchCommand(sender, "spawn");
        }


        if (!(args.length > 1)) {
            return false;
        }

        if (!(sender.isOp())) {
            return false;
        }

        givePlayerXp(Bukkit.getPlayer(args[0]), Integer.parseInt(args[1]));

        return true;


    }

    public Holograms getHolograms() {
        return holograms;
    }


    @Override
    public void onEnable() {


        // this.saveDefaultConfig(); //config.yml

        System.out.println("sidebar by injata has started");

        console = Bukkit.getServer().getConsoleSender();


        CustomItems.setTableValues();

        //   wipeData();

        calendar = Calendar.getInstance();



        holograms = new Holograms(this);///holograms must be above all things that need holograms
        holograms.restoreData();
        chestLoot = new ChestLoot(this);


        customItemActions = new CustomItemActions(this);


        bounty = new Bounty(this);

        combatTag = new CombatTag(this);
        combatTag.restore();

        cosmetics = new Cosmetics(this);
        cosmetics.restore();

        adminHandler = new AdminHandler(this);
        adminHandler.restore();

        reportHandler = new ReportHandler(this);

        piggyBank = new PiggyBank(this);
        piggyBank.restore();

        experience = new Experience(this);
        experience.restore();


        chatGame = new ChatGame(this);

        clanHandler = new ClanHandler(this);
        clanHandler.restore();

        marriageHandler = new MarriageHandler(this);
        marriageHandler.restore();

        customContents = new CustomContents(this);
        customContents.restore();


        duelHandler = new DuelHandler(this);
        duelHandler.restore();

        easterEggs = new EasterEggs(this);
        easterEggs.restore();
        customItems = new CustomItems(this);
        customItems.restore();

        accessoryBag = new AccessoryBag(this);
        accessoryBag.restore();

        scores = new Scores(this);

        playTime = new Playtime(this);
        playTime.restore();

        npcShop = new NPCShop(this);
        npcShop.restore();


        ranks = new Ranks(this);
        ranks.restore();

        rubiksCube = new RubiksCube(this);

        blacksmith = new Blacksmith(this);

        trophyBag = new TrophyBag(this);
        trophyBag.restore();

        information = new Information(this);

        badApple = new BadApple(this);
        badApple.initialise();

        crouchBarriers = new CrouchBarriers(this);

        blockProtection = new BlockProtection(this);
        blockProtection.restore();

        blockCommands = new BlockCommands(this);
        blockCommands.restore();

        blockParticles = new BlockParticles(this);
        blockParticles.restore();

        sitting = new Sitting(this);
        blacksmith.restore();

        glassBreaker = new GlassBreaker(this);

        CopySmaller copySmaller = new CopySmaller(this);
        recording = new Recording(this);
        recording.restoreData();

        moneyHandler = new MoneyHandler(this);
        moneyHandler.restore();
        guiInteractTiming = new TimedReward(this);


        RubiksScrambler.initializeScrambleLegal();

        getServer().getPluginManager().registerEvents(moneyHandler, this);
        getServer().getPluginManager().registerEvents(holograms, this);
        getServer().getPluginManager().registerEvents(recording, this);
        getServer().getPluginManager().registerEvents(glassBreaker, this);
        getServer().getPluginManager().registerEvents(customItems, this);
        getServer().getPluginManager().registerEvents(copySmaller, this);
        getServer().getPluginManager().registerEvents(sitting, this);
        getServer().getPluginManager().registerEvents(blockParticles, this);
        getServer().getPluginManager().registerEvents(blockCommands, this);
        getServer().getPluginManager().registerEvents(crouchBarriers, this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(customItemActions, this);
        getServer().getPluginManager().registerEvents(combatTag, this);
        getServer().getPluginManager().registerEvents(new AssasinSkills(this), this);

        getServer().getPluginManager().registerEvents(new RewardListener(this), this);

        getServer().getPluginManager().registerEvents(cosmetics, this);
        getServer().getPluginManager().registerEvents(bounty, this);
        getServer().getPluginManager().registerEvents(chatGame, this);
        getServer().getPluginManager().registerEvents(clanHandler, this);
        getServer().getPluginManager().registerEvents(blockProtection, this);


        getServer().getPluginManager().registerEvents(marriageHandler, this);//12/08/2023



        getServer().getPluginManager().registerEvents(chestLoot, this);
        getServer().getPluginManager().registerEvents(new ChatHandler(this), this);
        getServer().getPluginManager().registerEvents(adminHandler, this);
        getServer().getPluginManager().registerEvents(customContents, this);
        getServer().getPluginManager().registerEvents(duelHandler, this);
        getServer().getPluginManager().registerEvents(easterEggs, this);
        getServer().getPluginManager().registerEvents(piggyBank, this);
        getServer().getPluginManager().registerEvents(new GeneralGUI(this), this);
        getServer().getPluginManager().registerEvents(playTime, this);
        getServer().getPluginManager().registerEvents(accessoryBag, this);
        getServer().getPluginManager().registerEvents(npcShop, this);
        getServer().getPluginManager().registerEvents(ranks, this);
        getServer().getPluginManager().registerEvents(rubiksCube, this);
        getServer().getPluginManager().registerEvents(blacksmith, this);
        getServer().getPluginManager().registerEvents(trophyBag, this);
        getServer().getPluginManager().registerEvents(information, this);
        getServer().getPluginManager().registerEvents(new RunningJump(), this);

        this.getCommand("recording").setExecutor(recording);
        this.getCommand("blacksmith").setExecutor(blacksmith);
        this.getCommand("copysmaller").setExecutor(copySmaller);
        this.getCommand("lay").setExecutor(sitting);
        this.getCommand("sit").setExecutor(sitting);
        this.getCommand("blockparticle").setExecutor(blockParticles);
        this.getCommand("blockcommand").setExecutor(blockCommands);
        this.getCommand("trophy").setExecutor(trophyBag);
        this.getCommand("blockprotection").setExecutor(blockProtection);
        this.getCommand("givecustom").setExecutor(customItems);

        this.getCommand("cosmetics").setExecutor(cosmetics);
        this.getCommand("bounty").setExecutor(bounty);
        this.getCommand("chatgame").setExecutor(chatGame);
        this.getCommand("clan").setExecutor(clanHandler);

        this.getCommand("marry").setExecutor(marriageHandler);

        this.getCommand("player").setExecutor(adminHandler);
        this.getCommand("randomtp").setExecutor(new RandomTp());
        this.getCommand("report").setExecutor(reportHandler);
        this.getCommand("duel").setExecutor(duelHandler);
        this.getCommand("duels").setExecutor(duelHandler);
        this.getCommand("customcontents").setExecutor(customContents);
        this.getCommand("playtime").setExecutor(playTime);
        this.getCommand("setrank").setExecutor(ranks);
        this.getCommand("hiderank").setExecutor(ranks);
        this.getCommand("hr").setExecutor(ranks);
        this.getCommand("fakejoin").setExecutor(ranks);
        this.getCommand("fakeleave").setExecutor(ranks);
        this.getCommand("fakerank").setExecutor(ranks);
        this.getCommand("anonymous").setExecutor(ranks);
        this.getCommand("a").setExecutor(ranks);
        this.getCommand("rubiks").setExecutor(rubiksCube);
        this.getCommand("levels").setExecutor(information);
        this.getCommand("skills").setExecutor(information);
        this.getCommand("information").setExecutor(information);
        this.getCommand("rules").setExecutor(information);
        this.getCommand("badapple").setExecutor(badApple);
        this.getCommand("playvideo").setExecutor(badApple);
        this.getCommand("displayimage").setExecutor(badApple);
        this.getCommand("lootchest").setExecutor(chestLoot);


        this.getCommand("hub").setExecutor(this);
        this.getCommand("lobby").setExecutor(this);
        this.getCommand("savenpc").setExecutor(npcShop);


        new BukkitRunnable() {
            @Override
            public void run() {
                calendar = Calendar.getInstance();
                dateFormatted = "";
                currentEvent = "";
                for (Player player : getServer().getOnlinePlayers()) {
                    applySidebar(player);

                }

                //cancel();

            }
        }.runTaskTimer(this, 20 * 120, 20 * 60);

    }

    interface STRINGVALUE {
        public String toString();


    }



    public int randomRange(int incLower, int higher) {
        return (int)(Math.random()*(higher-incLower)+incLower);

    }

    public ChestLoot getChestLoot() {
        return chestLoot;
    }
    public static enum EVENTS implements STRINGVALUE{
        NEW_YEARS {
            public String toString() {
                return "§fNew Years";
            }
        },
        CHRISTMAS {
            public String toString() {
                return "§fChristmas";
            }
        },
        HALLOWEEN {
            public String toString() {
                return "§cHalloween";
            }
        },
        VALENTINES_DAY {
            public String toString() {
                return "§4Valentines Day";
            }
        },


    }

    public String getCurrentEvent() {
        if (currentEvent.length() == 0) {
            if (calendar.get(Calendar.DAY_OF_YEAR) > 364 || calendar.get(Calendar.DAY_OF_YEAR) < 2) {
                currentEvent = EVENTS.NEW_YEARS.toString();

            } else if (calendar.get(Calendar.WEEK_OF_YEAR) >= 49) {
                currentEvent = EVENTS.CHRISTMAS.toString();
            } else if (calendar.get(Calendar.MONTH) == Calendar.FEBRUARY && calendar.get(Calendar.DAY_OF_MONTH) ==14) {
                currentEvent = EVENTS.VALENTINES_DAY.toString();
            } else if (calendar.get(Calendar.MONTH) == Calendar.OCTOBER && calendar.get(Calendar.DAY_OF_MONTH) >=20) {
                currentEvent = EVENTS.HALLOWEEN.toString();
            } else {
                currentEvent = " ";
            }


        }
        return currentEvent;
    }

    public void spawnParticle(Location location, Color color, int size) {
        ParticleBuilder builder = new ParticleBuilder(Particle.REDSTONE);

        //    builder.color(Color.AQUA);
        builder.color(color, size);
        // builder.receivers(100);
        builder.location(location);

        builder.spawn();
    }

    public void spawnLineParticle(Location location, Location location2, Color color, int size) {


        double rightTriangle = location.distance(location2);
        double factor = 1 / rightTriangle;


        for (int j = 0; j < rightTriangle; j++) {

            double cx = location2.getX() - location.getX();
            double cy = location2.getY() - location.getY();
            double cz = location2.getZ() - location.getZ();
            spawnParticle(location.clone().add(cx * (j * factor), cy * (j * factor), cz * (j * factor)), color, size);

        }
    }

    public void spawnParticle(Location location, Particle particle) {
        ParticleBuilder builder = new ParticleBuilder(particle);
        //    builder.color(Color.AQUA);
        // builder.receivers(100);

        builder.location(location);
        builder.spawn();
    }

    public void spawnParticle(Location location, Particle particle, int amount) {
        for (int i = 0; i < amount; i++) {
            ParticleBuilder builder = new ParticleBuilder(particle);
            //    builder.color(Color.AQUA);
            // builder.receivers(100);

            builder.location(location);


            builder.spawn();
        }
    }

    public void particleHSphere(Location location, float size, int height, int particleSize, Color color) {
        for (int i = 0; i < 8 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * size);
            particleLoc.setY(location.getY() + Math.sin(Math.random() * 30 * size) * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * size);

            spawnParticle(particleLoc, color, particleSize);


        }


    }

    public void particleSphere(Location location, float size, int height, int particleSize, Color color) {
        for (int i = 0; i < 15 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * Math.random() * size);
            particleLoc.setY(location.getY() + Math.sin(Math.random() * 30 * size) * Math.random() * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * Math.random() * size);

            spawnParticle(particleLoc, color, particleSize);


        }


    }

    public void spawnLineCircle(Location location, float size, int height, int particleSize, Color color) {

        for (int d = 0; d <= 5 * size; d++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(d) * size);
            particleLoc.setZ(location.getZ() + Math.sin(d) * size);
            spawnParticle(particleLoc, color, particleSize);
        }
    }

    public void spawnBlockCrack(Material material, Location location, World world, int count) {
        ItemStack itemCrackData = new ItemStack(material);

        world.spawnParticle(Particle.ITEM_CRACK, location, count, 0.3, 0.5, 0.3, 0.1, itemCrackData);

    }

    public void spawnFullCircle(Location location, float size, int height, int particleSize, Color color) {
        for (int i = 0; i < 3 * size * size; i++) {
            Location particleLoc = new Location(location.getWorld(), location.getX(), location.getY() + height, location.getZ());
            particleLoc.setX(location.getX() + Math.cos(i * size) * Math.random() * size);
            particleLoc.setZ(location.getZ() + Math.sin(i * size) * Math.random() * size);
            //location.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 1, new Particle.DustOptions(color, particleSize));
            spawnParticle(particleLoc, color, particleSize);

        }

    }

    public void launchFirework(World world, Location location, int power, FireworkEffect.Type type, boolean silent, Color... color) {
        boolean instant = false;
        if (power == -1) {
            power = 0;
            instant = true;
        }
        Firework firework = world.spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();

        if (color.length > 3) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).withColor(color[2]).withColor(color[3]).with(type).withFlicker().build());
        } else if (color.length > 2) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).withColor(color[2]).with(type).withFlicker().build());
        } else if (color.length > 1) {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).withColor(color[1]).with(type).withFlicker().build());
        } else {
            meta.addEffects(FireworkEffect.builder().withColor(color[0]).with(type).withFlicker().build());
        }
        meta.setPower(power);
        firework.setFireworkMeta(meta);
        firework.setSilent(true);
        if (silent) {
            firework.setSilent(true);
        }

        if (instant) {
            firework.detonate();
        }
    }

    public ConsoleCommandSender getConsole() {
        return console;
    }

    public AccessoryBag getAccessoryBag() {
        return accessoryBag;
    }

    public DuelHandler getDuelHandler() {
        return duelHandler;
    }

    public ClanHandler getClanHandler() {
        return clanHandler;
    }

    public MarriageHandler getMarriageHandler() {
        return marriageHandler;
    }

    public void deathCosmetics(Player whoHit, Player victim) {
        cosmetics.deathCosmetics(whoHit, victim);
    }

    public boolean isDeathNoteKill(String name) {
        return customItemActions.deathnoteKills.getOrDefault(name, false);
    }


    public PiggyBank getPiggyBank() {
        return piggyBank;
    }

    public CustomContents getCustomContents() {
        return customContents;
    }

    public Blacksmith getBlacksmith() {
        return blacksmith;
    }


    public float applySpeed(Player player, float speed) {


        float knightDebuff = 0.8f;

        if (checkItemName(player.getEquipment().getBoots(), CustomItems.CustomItem.knightboots.getItemName())) {
            speed = speed * knightDebuff;
        }
        if (checkItemName(player.getEquipment().getLeggings(), CustomItems.CustomItem.knightleggings.getItemName())) {
            speed = speed * knightDebuff;
        }
        if (checkItemName(player.getEquipment().getChestplate(), CustomItems.CustomItem.knightchestplate.getItemName())) {
            speed = speed * knightDebuff;
        }


        return speed;
    }


    public Experience getExperience() {
        return experience;
    }

    /*
    @EventHandler
    public void fixItem(PlayerInteractEvent e) {
       ItemStack itemInHand = e.getPlayer().getInventory().getItemInMainHand();


        ItemMeta itemHand = itemInHand.getItemMeta();

        if (itemInHand.getItemMeta() == null) {
            return;
        }


        itemHand.setDisplayName(itemHand.getDisplayName().replace("&", "§"));
        List<String> lore = itemHand.getLore();
        List<String> newLore = new LinkedList<>();
        for (String s : lore) {
            newLore.add(s.replace("&", "§"));
        }
        itemHand.setLore(newLore);
        itemInHand.setItemMeta(itemHand);
        e.getPlayer().getInventory().removeItem(e.getPlayer().getItemInUse());
        e.getPlayer().getInventory().addItem(itemInHand);



    }

     */


    @EventHandler
    public void closeAccessory(InventoryOpenEvent e) {


        if (e.getPlayer().getEquipment().getBoots() != null) {
            if (e.getPlayer().getEquipment().getBoots().getType() == Material.REDSTONE) {
                e.getPlayer().getEquipment().setBoots(null);
            }
        }

        if (e.getPlayer().getEquipment().getLeggings() != null) {
            if (e.getPlayer().getEquipment().getLeggings().getType() == Material.REDSTONE) {
                e.getPlayer().getEquipment().setLeggings(null);
            }
        }

        if (e.getPlayer().getEquipment().getChestplate() != null) {
            if (e.getPlayer().getEquipment().getChestplate().getType() == Material.REDSTONE) {
                e.getPlayer().getEquipment().setChestplate(null);
            }
        }


    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void playerJoin(PlayerJoinEvent e) {
        applySidebar(e.getPlayer());

        new BukkitRunnable() {

            @Override
            public void run() {
                modifiers(e.getPlayer());
                accessoryBag.applyVisionTotem(e.getPlayer());

            }
        }.runTaskLater(this, 20);


    }

    public boolean scanForMaterial(Location location, Material material, int radius) {
        if (location.getBlock().getType() == material) {
            return true;
        }
        for (int x = -radius; x < radius + 1; x++) {
            for (int y = -radius; y < radius + 1; y++) {
                for (int z = -radius; z < radius + 1; z++) {
                    if (location.add(x, y, z).getBlock().getType() == material) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @EventHandler
    public void teleportUpdate(PlayerTeleportEvent e) {
        new BukkitRunnable() {

            @Override
            public void run() {
                applySidebar(e.getPlayer());
            }
        }.runTaskLater(this, 5);
    }

    public String getStatus(Player player) {


        if (duelHandler.isPlayerInDuel(player.getUniqueId())) {
            return "§cin a " + duelHandler.getDuelEvent().getKit() + " duel";
        }
        if (bounty.getPlayerBounty(player.getName()) > 0) {
            return "§cBounty: " + bounty.getPlayerBounty(player.getName());
        }
        if (isInCombat(player)) {
            return "§cin combat";
        }

        if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return "§7hiding";
        }

        if (combatTag.getKillStreak(player) > 0) {
            return "§cKillstreak: " + combatTag.getKillStreak(player);
        }

        if (isSafe(player)) {
            return "§aSafezone";
        } else {
            return "§cCombat Zone";
        }

    }

    @EventHandler
    public void respawn(PlayerRespawnEvent e) {
        new BukkitRunnable() {

            @Override
            public void run() {
                applySidebar(e.getPlayer());
                accessoryBag.applyVisionTotem(e.getPlayer());
                modifiers(e.getPlayer());


            }
        }.runTaskLater(this, 10);

    }

    public void applySidebar(String name) {
        applySidebar(Bukkit.getPlayer(name));

    }


    public Calendar getCalendar() {
        return calendar;
    }

    private String dateFormatted = "";

    public String getDateFormatted() {
        if (dateFormatted.length() == 0) {
            dateFormatted = new SimpleDateFormat("dd/MM/yyyy  HH:mm").format(calendar.getTime());
        }
        return dateFormatted;
    }

    public void applySidebar(Player player) {
        String piggybankText = ((piggyBank.getTotalGold(player) > 0) ? "piggy bank: §d" + piggyBank.getSavedGold(player) + "" : "");
        String balanceText = "balance: §6" + moneyHandler.getBalance(player.getUniqueId());

        String activityText = getStatus(player);


        if (activityText.contains("parkour")) {




        } else {

            scores.setSidebar(player, "§c==== §6Arneo §c====",
                    "§7" + getDateFormatted(),
                    getCurrentEvent() ,
                    balanceText,
                    piggybankText,
                    "",
                    "level: §b" + String.format("%.2f", (player.getLevel() + (player.getExp()))),
                    "playtime: §e" + formatSecondsBrief(playTime.getPlaytimeSeconds(player.getUniqueId())),
                    "kills: §c" + player.getStatistic(Statistic.PLAYER_KILLS),
                    "Daily K/D: §c" + String.format("%.2f", ((combatTag.getKills(player) * 1.0) / (combatTag.getDeaths(player) * 1.0))),
                    "",
                    "Status:",
                    activityText,
                    "",
                    "§eac.arneo-style.net"
            );
        }


    }

    public CombatTag getCombatTag() {
        return combatTag;
    }


    public void modifiers(Player player) {

        double health = 20;

        float speed = 0.2f;


        //knight armor
        speed = applySpeed(player, speed);


        health += experience.getExtraLvlHeatlh(player.getLevel());


        if (accessoryBag.playerHasAccessory(player, CustomItems.CustomItem.healthgem.getItemName())) {
            health += 1;
        }
        if (accessoryBag.playerHasAccessory(player, CustomItems.CustomItem.feathertotem.getItemName())) {
            health = Math.max(health - 20, 1);

        }



        player.setMaximumNoDamageTicks(20);
        if (getDuelHandler().isPlayerInDuel(player.getUniqueId())) {
            speed = 0.2f;
            health = 20;
            if (getDuelHandler().getDuelEvent().getKit().equalsIgnoreCase("combo")) {
                player.setMaximumNoDamageTicks(0);
            } else {
                player.setMaximumNoDamageTicks(20);
            }
        }


        player.setWalkSpeed(speed);
        player.setMaxHealth(health);
    }

    public boolean canPlayerInteract(Player player) {
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        WorldGuardPlugin wg = (WorldGuardPlugin) getServer().getPluginManager().getPlugin("WorldGuard");
        com.sk89q.worldedit.util.Location loc = BukkitAdapter.adapt(player.getLocation());

        return query.testState(loc, wg.wrapPlayer(player), Flags.INTERACT);

    }


    public boolean checkItemName(ItemStack itemStack, String name) {
        if (itemStack == null) {
            return false;
        }
        if (itemStack.getItemMeta() == null) {
            return false;
        }
        if (itemStack.getItemMeta().getDisplayName() == null) {
            return false;
        }
        return itemStack.getItemMeta().getDisplayName().equals(name);
    }


    public String getDeathMessage(Player killer) {
        return cosmetics.getDeathMessage(killer);
    }

    public MoneyHandler getEconomy() {
        return moneyHandler;
    }



    public String getItemText(ItemStack item) {

        String lore = "";

        if (item.getItemMeta() == null) {
            return item.getType().toString();
        }
        lore = lore + item.getItemMeta().getDisplayName() + "\n";
        if (item.getItemMeta().getLore() == null) {
            return lore;
        }
        int i = 0;

        for (String s : item.getItemMeta().getLore()) {
            if (i > 0) {
                lore = lore + "\n";
            }
            i++;
            lore = lore + "§r" + s;

        }

        return lore;


    }

    public BlockCommands getBlockCommands() {
        return blockCommands;
    }

    public boolean testGUIClick(UUID playerUuid) {
        return guiInteractTiming.giveRewardMilli(playerUuid,"guiInteract",INTERACT_COOLDOWN, DENY_MESSAGE);
    }

    public void givePlayerMoneySilent(String name, float amount) {
        moneyHandler.giveMoney(name, amount);
        //Bukkit.dispatchCommand(console, "eco give " + name + " " + amount);
        applySidebar(name);

    }

    public void takePlayerMoneySilent(String name, float amount) {
        moneyHandler.takeMoney(name, amount);
        // Bukkit.dispatchCommand(console, "eco take " + name + " " + amount);
        applySidebar(name);
    }
    public void givePlayerMoney(String name, float amount) {

       givePlayerMoneySilent(name, amount);

       if (isPlayerOnline(name)) {
           Bukkit.getPlayer(name).sendMessage("§a+ " + amount + " §6added to your balance");
       }

    }

    public void takePlayerMoney(String name, float amount) {
        takePlayerMoneySilent(name, amount);
        if (isPlayerOnline(name)) {
            Bukkit.getPlayer(name).sendMessage("§c- " + amount + " §6taken to your balance");
        }
    }
    public boolean isPlayerOnline(String playerName) {
        return getServer().getPlayer(playerName) != null;
    }
    public boolean playerHasCosmetic(Player player, String cosmetic) {
        return cosmetics.playerHasCosmetic(player, cosmetic);
    }



    public int getPlayerBounty(String player) {
        return bounty.getPlayerBounty(player);
    }

    public void clearBounty(String player) {
        bounty.clearBounty(player);
    }


    public String getAttacker(String player) {
        return combatTag.getAttacker(player);
    }

    public BlockProtection getBlockProtection() {
        return blockProtection;
    }

    public void wipeData() {

        this.getConfig().set("cosmetics", null);
        this.getConfig().set("cosmeticSize", null);


        this.getConfig().set("topKillers", null);

        this.getConfig().set("parkour", null);
        for (int i = 0; i < 10; i++) {
            this.getConfig().set("top10_" + i, null);
        }
        this.saveConfig();

    }


    public ReportHandler getReportHandler() {
        return reportHandler;
    }

    public boolean isSafe(Player player) {
        return combatTag.isSafe(player);
    }

    public String getClanName(Player player) {
        return clanHandler.getPlayerClan(player.getUniqueId());
    }

    public Cosmetics getCosmetics() {
        return cosmetics;
    }

    public boolean isInCombat(Player player) {
        return combatTag.isInCombat(player.getName());
    }

    public void updatePlayerActionBar(Player player) {
        //    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent("sdf"));
    }




    public void givePlayerXp(Player player, double amount, Player victim) {
        experience.givePlayerXp(player, amount, victim);
        applySidebar(player);
    }

    public void givePlayerXp(Player player, double amount) {
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        experience.givePlayerXp(player, amount, true);
        applySidebar(player);

    }

    public boolean isRightClick(PlayerInteractEvent e) {
        return (e.getAction().equals(Action.RIGHT_CLICK_AIR) || e.getAction().equals(Action.RIGHT_CLICK_BLOCK));
    }

    public CustomItems getCustomItems() {
        return customItems;
    }

    @EventHandler
    public void getItem(PlayerPickupItemEvent e) {
        ItemStack item = e.getItem().getItemStack();

        if (item.getItemMeta() == null) {
            return;
        }
        if (item.getItemMeta().getLore() == null) {
            return;
        }
        List<String> newlore = new LinkedList<>();
        for (int i = 0; i < item.getItemMeta().getLore().size(); i++) {
            if (!item.getItemMeta().getLore().get(i).contains("§")) {
                newlore.add("§7" + item.getItemMeta().getLore().get(i));
            } else {
                newlore.add(item.getItemMeta().getLore().get(i));
            }
        }
        ItemMeta itemMeta = item.getItemMeta();
        itemMeta.setLore(newlore);
        item.setItemMeta(itemMeta);
    }

    @EventHandler
    public void onVanillCraft(CraftItemEvent e) {
        ItemStack result = e.getRecipe().getResult();
        String s = result.getType().name().replace("_", " ").toLowerCase();
        if (result.getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE) {
            e.setCurrentItem(customItems.getCustomItem("goldplate"));
        }

    }

    @EventHandler
    public void onVanillCraftNugget(CraftItemEvent e) {
        ItemStack result = e.getRecipe().getResult();
        String s = result.getType().name().replace("_", " ").toLowerCase();
        if (result.getType() == Material.GOLD_NUGGET) {
            ItemStack item = customItems.getNumberItem(customItems.getCustomItem("penny"), 9);
            List<String> lore = new LinkedList<>();
            lore.add("§7(crafted version)");
            lore.add("§7you scammed yourself");
            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setLore(lore);
            item.setItemMeta(itemMeta);

            e.setCurrentItem(item);
        }

    }

    public String formatSeconds(Long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds) * 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) * 60);


        if (day > 0) {

            return day + " days, " + hours + " hours";
        }

        if (hours > 0) {
            return hours + " hours, " + minute + " minutes";
        }

        if (minute > 0) {
            return minute + " minutes, " + second + " seconds";
        }

        return second + " seconds";

    }

    public String formatHours(long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds) * 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) * 60);


        if (hours > 0) {
            return String.format("%.2f", ((hours + day * 24) + (minute / 60.0))) + "h";
        }

        if (minute > 0) {
            return String.format("%.2f", (minute + (second / 60.0))) + "m";
        }

        return second + "s";

    }

    public String formatSecondsBrief(Long seconds) {
        int day = (int) TimeUnit.SECONDS.toDays(seconds);
        long hours = TimeUnit.SECONDS.toHours(seconds) - (day * 24L);
        long minute = TimeUnit.SECONDS.toMinutes(seconds) - (TimeUnit.SECONDS.toHours(seconds) * 60);
        long second = TimeUnit.SECONDS.toSeconds(seconds) - (TimeUnit.SECONDS.toMinutes(seconds) * 60);


        if (day > 0) {

            return String.format("%.2f", (day + (hours / 24.0))) + "d";
        }

        if (hours > 0) {
            return String.format("%.2f", (hours + (minute / 60.0))) + "h";
        }

        if (minute > 0) {
            return String.format("%.2f", (minute + (second / 60.0))) + "m";
        }

        return second + "s";

    }

    public Ranks getRanks() {
        return ranks;
    }

    @Override
    public void onDisable() {

        sitting.save();
        crouchBarriers.onDisable();

        combatTag.save();
        blockCommands.save();

        adminHandler.save();
        customContents.save();
        duelHandler.save();

        easterEggs.save();

        cosmetics.save();
        customItems.save();
        clanHandler.save();

        marriageHandler.save(); //12/08/2023
        blockProtection.save();

        piggyBank.save();
        accessoryBag.save();
        experience.save();
        playTime.save();
        npcShop.save();
        trophyBag.save();

        ranks.save();
        blockParticles.save();
        blacksmith.save();
        recording.saveData();
        moneyHandler.save();
        System.out.println("plugin is stopping");
        glassBreaker.onDisable();
        customItemActions.onDisable();
        sitting.onDisable();

        recording.onDisable();
        holograms.saveData();
        holograms.onDisable();
    }

}
