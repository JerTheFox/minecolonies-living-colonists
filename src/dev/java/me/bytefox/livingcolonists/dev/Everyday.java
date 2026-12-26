package me.bytefox.livingcolonists.dev;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.interactionhandling.ChatPriority;
import com.minecolonies.api.colony.interactionhandling.InteractionValidatorRegistry;
import com.minecolonies.api.colony.requestsystem.requestable.Stack;
import com.minecolonies.api.inventory.InventoryCitizen;
import com.minecolonies.core.colony.interactionhandling.StandardInteraction;
import me.bytefox.livingcolonists.LivingColonists;
import me.bytefox.livingcolonists.ModLog;
import me.bytefox.livingcolonists.bonds.Promise;
import me.bytefox.livingcolonists.debug.Counters;
import me.bytefox.livingcolonists.errands.Errand;
import me.bytefox.livingcolonists.items.ModItems;
import me.bytefox.livingcolonists.llm.ToolCall;
import me.bytefox.livingcolonists.bonds.RequestResponses;
import me.bytefox.livingcolonists.talk.TalkService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/**
 * Live run {@code everyday}: what a player without a language model does with the mod, on the mod's own services and
 * MineColonies' own windows. The server asks the client for one thing at a time ({@code [live run] do ...}), the client
 * ({@link EverydayClient}) does it as a player would, and the server checks what came of it. It starts by comparing the
 * mod's saved data in the world with what the mod holds after loading it, so a world from an older version can be used.
 */
final class Everyday {
    static final String DO = "[live run] do: ";
    static final String NEED = "com.minecolonies.coremod.job.deliveryman.nowarehouse";
    /** Something no colony makes, so the request reaches the player. */
    private static final Item WANTED = Items.DRAGON_EGG;
    private static final int LIMIT = 20 * 45;

    private interface Check {
        /** Starts the step: null to wait for {@link #done}, or the result at once. */
        String start();

        /** Null while waiting. */
        String done();
    }

    private record Step(String name, Check check) {
    }

    private final MinecraftServer server;
    private final ServerPlayer player;
    private final IColony colony;
    private final TalkService talk;
    private final ICitizenData neighbour;
    private final ICitizenData worker;
    private final List<Step> steps = new ArrayList<>();
    private int index = -1;
    private int ticks;
    private int failed;
    private boolean waiting;
    private boolean finished;

    /** The mod's saved data as it came out of the world, by the file: set when the server starts. */
    private static String kept = "FAIL, not compared";

    Everyday(MinecraftServer server, ServerPlayer player, IColony colony) {
        this.server = server;
        this.player = player;
        this.colony = colony;
        this.talk = talk();
        List<ICitizenData> adults = colony.getCitizenManager().getCitizens().stream()
                .filter(c -> !c.isChild() && c.getEntity().isPresent()).toList();
        neighbour = adults.stream().filter(c -> c.getJob() == null).findFirst().orElse(adults.get(0));
        worker = adults.stream().filter(c -> c != neighbour && c.getWorkBuilding() != null && c.getJob() != null
                && !c.getJob().isGuard() && !c.getJob().getJobRegistryEntry().getKey().getPath().equals("deliveryman"))
                .findFirst().orElseThrow();
        player.setGameMode(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60 * 20, 4));
        ModLog.info("Live run everyday: {} is the neighbour, {} ({}) the worker", neighbour.getName(), worker.getName(),
                worker.getJob().getJobRegistryEntry().getKey());
        steps.add(new Step("saved data", now(() -> kept)));
        menu();
        gift();
        letter();
        request();
        need();
        notifyWhen();
        steps.add(new Step("guard gear", now(this::guardGear)));
    }

    /** The services of the running mod, not copies of them. */
    private static TalkService talk() {
        try {
            // FML keeps no instance; the mod's own listener for request windows does.
            var listener = RequestResponses.class.getDeclaredField("listener");
            listener.setAccessible(true);
            Object own = listener.get(null);
            var outer = own.getClass().getDeclaredField("this$0");
            outer.setAccessible(true);
            var field = LivingColonists.class.getDeclaredField("talk");
            field.setAccessible(true);
            return (TalkService) field.get(outer.get(own));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    void tick() {
        if (finished) {
            return;
        }
        if (!waiting) {
            if (++index >= steps.size()) {
                finished = true;
                ModLog.info("Live run everyday: {}, {} of {} steps passed", failed == 0 ? "PASS" : "FAIL",
                        steps.size() - failed, steps.size());
                return;
            }
            ticks = 0;
            waiting = true;
            record(attempt(() -> steps.get(index).check().start()));
            return;
        }
        if (++ticks % 10 != 0) {
            return;
        }
        String result = attempt(() -> steps.get(index).check().done());
        record(result == null && ticks > LIMIT ? "FAIL, timed out" : result);
    }

    private static String attempt(java.util.function.Supplier<String> step) {
        try {
            return step.get();
        } catch (RuntimeException | LinkageError e) {
            ModLog.warn("Live run everyday: a step threw", e);
            return "FAIL, " + e;
        }
    }

    private void record(String result) {
        if (result == null) {
            return;
        }
        waiting = false;
        failed += result.startsWith("PASS") ? 0 : 1;
        ModLog.info("Live run everyday step: {}: {}", steps.get(index).name(), result);
        ask("close");
    }

    private static Check now(java.util.function.Supplier<String> check) {
        return new Check() {
            @Override
            public String start() {
                return check.get();
            }

            @Override
            public String done() {
                return null;
            }
        };
    }

    private void step(String name, Runnable start, java.util.function.Supplier<String> done) {
        steps.add(new Step(name, new Check() {
            @Override
            public String start() {
                start.run();
                return null;
            }

            @Override
            public String done() {
                return done.get();
            }
        }));
    }

    private void ask(String what) {
        player.sendSystemMessage(Component.literal(DO + what));
    }

    /** Puts the colonist within reach of the player. */
    private void bring(ICitizenData citizen) {
        var entity = citizen.getEntity().orElseThrow();
        Vec3 front = player.position().add(player.getLookAngle().multiply(1.5, 0, 1.5));
        entity.getNavigation().stop();
        entity.teleportTo(front.x, player.getY(), front.z);
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, entity.getEyePosition());
    }

    /** Colonists walk off while the client is slow: back they come. */
    private void keepNear(ICitizenData citizen) {
        if (citizen.getEntity().isPresent() && citizen.getEntity().get().distanceTo(player) > 3) {
            bring(citizen);
        }
    }

    private int entity(ICitizenData citizen) {
        return citizen.getEntity().orElseThrow().getId();
    }

    private static long counted(String key) {
        return Counters.snapshot().getOrDefault(key, 0L);
    }

    // ---- the steps

    private void menu() {
        int[] before = new int[1];
        step("talk menu", () -> {
            before[0] = talk.bonds().playerRapport(neighbour, player.getUUID());
            bring(neighbour);
            ask("menu " + colony.getID() + " " + neighbour.getId());
        }, () -> {
            int now = talk.bonds().playerRapport(neighbour, player.getUUID());
            return counted("menu.how") > 0 && counted("menu.compliment") > 0
                    ? now > before[0] || now == 100 ? "PASS, friendship " + before[0] + " -> " + now : "FAIL, friendship stayed " + now
                    : null;
        });
    }

    private Set<String> tastes() {
        return talk.bonds().knownTastes(neighbour, player.getUUID()).values().stream().flatMap(List::stream).collect(Collectors.toSet());
    }

    private void gift() {
        Item[] gift = new Item[1];
        step("gift through MineColonies' inventory window", () -> {
            Set<String> known = tastes();
            gift[0] = List.of(Items.BREAD, Items.APPLE, Items.COOKIE, Items.CARROT, Items.PUMPKIN_PIE).stream()
                    .filter(item -> !known.contains(id(item))).findFirst().orElseThrow();
            player.getInventory().add(new ItemStack(gift[0], 2));
            bring(neighbour);
            ask("gift " + entity(neighbour) + " " + id(gift[0]));
        }, () -> {
            keepNear(neighbour);
            return tastes().contains(id(gift[0])) && counted("gifts") > 0 ? "PASS, " + id(gift[0]) + " taken as a gift" : null;
        });
    }

    private static String id(Item item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private void letter() {
        step("letter and notebook", () -> {
            talk.letters().sendNow(player.getUUID(), neighbour, "keepsake");
            if (player.getInventory().countItem(ModItems.PROMISE_BOOK.get()) == 0) {
                player.getInventory().add(new ItemStack(ModItems.PROMISE_BOOK.get()));
            }
            ask("notebook " + talk.letters().of(player.getUUID()).get(0).id());
        }, () -> talk.letters().of(player.getUUID()).get(0).taken() && counted("live.notebook") > 0
                ? "PASS, the gift was taken in the notebook and every section opened" : null);
    }

    private List<Promise> promises() {
        return talk.bonds().promises(worker);
    }

    private void request() {
        String[] token = new String[1];
        step("\"I will work on it!\" in a request window", () -> {
            var made = worker.getWorkBuilding().createRequest(worker, new Stack(new ItemStack(WANTED)), false);
            token[0] = made.getIdentifier().toString();
            bring(worker);
            ask("dialog " + entity(worker) + " request " + token[0] + " okay");
        }, () -> {
            keepNear(worker);
            return promises().stream().anyMatch(p -> p.isOpen() && token[0].equals(p.requestId())) ? "PASS, a promise was written down" : null;
        });
        step("the promised thing handed over in MineColonies' window", () -> {
            player.getInventory().add(new ItemStack(WANTED));
            bring(worker);
            ask("dialog " + entity(worker) + " request " + token[0] + " fulfill");
        }, () -> {
            keepNear(worker);
            Promise promise = promises().stream().filter(p -> token[0].equals(p.requestId())).findFirst().orElse(null);
            return promise == null || promise.isOpen() ? null
                    : promise.status() == Promise.Status.KEPT && player.getInventory().countItem(WANTED) == 0 ? "PASS, the promise was kept"
                    : "FAIL, the promise is " + promise.status() + ", " + player.getInventory().countItem(WANTED) + " left with the player";
        });
    }

    private void need() {
        String id = "dialog:" + NEED;
        step("\"I will work on it!\" in a need window", () -> {
            // The need itself is made up, the window and the answer are not.
            Component key = Component.translatable(NEED);
            InteractionValidatorRegistry.registerStandardPredicate(key, citizen -> true);
            for (Promise old : List.copyOf(promises())) {
                if (old.isOpen() && id.equals(old.requestId())) {
                    talk.bonds().answer(player, old.id(), false);
                }
            }
            worker.triggerInteraction(new StandardInteraction(key, ChatPriority.BLOCKING));
            bring(worker);
            ask("dialog " + entity(worker) + " need - okay");
        }, () -> {
            keepNear(worker);
            return promises().stream().anyMatch(p -> p.isOpen() && id.equals(p.requestId())) ? "PASS, a promise was written down" : null;
        });
    }

    private JsonObject call(String tool, String... arguments) {
        JsonObject json = new JsonObject();
        for (int i = 0; i + 1 < arguments.length; i += 2) {
            json.addProperty(arguments[i], arguments[i + 1]);
        }
        String reply = talk.errands().run(new ToolCall("live", tool, json.toString()),
                new Errand.Context(worker, colony, player, List.of()));
        return JsonParser.parseString(reply).getAsJsonObject();
    }

    private void notifyWhen() {
        step("\"tell me when you find it\"", () -> {
            call("notify_when", "item", "diamond", "count", "3");
            InventoryCitizen pockets = worker.getInventory();
            net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(pockets, new ItemStack(Items.DIAMOND, 2), false);
            ask("watch");
        }, () -> {
            var watch = talk.errands().watches(player).stream().filter(w -> w.item() == Items.DIAMOND).findFirst().orElse(null);
            if (watch != null && watch.found() == 2) {
                net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(worker.getInventory(), new ItemStack(Items.DIAMOND, 1), false);
                return null;
            }
            return watch == null && counted("live.told") > 0 ? "PASS, two were too few, the third was told in the chat" : null;
        });
    }

    /** What {@code guard_gear} says this guard lacks. */
    private String lacks(ICitizenData guard) {
        for (JsonElement line : call("guard_gear").getAsJsonArray("missing_gear")) {
            if (line.getAsString().startsWith(guard.getName() + " (")) {
                return line.getAsString().substring(line.getAsString().indexOf(" lacks "));
            }
        }
        return "";
    }

    /** A real knight's pockets, changed and put back within one tick: the guard's own AI never sees it. */
    private String guardGear() {
        ICitizenData knight = colony.getCitizenManager().getCitizens().stream()
                .filter(c -> c.getJob() instanceof com.minecolonies.core.colony.jobs.guard.JobKnight && c.getWorkBuilding() != null)
                .findFirst().orElse(null);
        if (knight == null) {
            return "FAIL, no knight in the colony";
        }
        InventoryCitizen pockets = knight.getInventory();
        List<ItemStack> own = new ArrayList<>();
        for (int slot = 0; slot < pockets.getSlots(); slot++) {
            own.add(pockets.getStackInSlot(slot).copy());
        }
        List<String> wrong = new ArrayList<>();
        int max = knight.getWorkBuilding().getMaxEquipmentLevel();
        try {
            for (int slot = 0; slot < pockets.getSlots(); slot++) {
                pockets.setStackInSlot(slot, ItemStack.EMPTY);
            }
            String empty = lacks(knight);
            expect(wrong, empty.contains("sword") && empty.contains("shield"), "empty pockets:" + empty);
            pockets.setStackInSlot(5, new ItemStack(Items.WOODEN_SWORD));
            String armed = lacks(knight);
            expect(wrong, !armed.contains("sword") && armed.contains("shield"), "a wooden sword:" + armed);
            pockets.setStackInSlot(6, new ItemStack(Items.SHIELD));
            String both = lacks(knight);
            expect(wrong, !both.contains("sword") && !both.contains("shield"), "a sword and a shield:" + both);
            pockets.setStackInSlot(5, new ItemStack(Items.NETHERITE_SWORD));
            String high = lacks(knight);
            expect(wrong, high.contains("sword") == max < 4, "a netherite sword in a hut that takes up to " + max + ":" + high);
        } finally {
            for (int slot = 0; slot < own.size(); slot++) {
                pockets.setStackInSlot(slot, own.get(slot));
            }
        }
        return wrong.isEmpty() ? "PASS, " + knight.getName() + ", hut takes gear up to level " + max : "FAIL, " + wrong;
    }

    private static void expect(List<String> wrong, boolean right, String what) {
        if (!right) {
            wrong.add(what);
        }
    }

    /** The client did what it was asked and saw what it should. */
    void told(String what) {
        Counters.add("live." + what);
    }

    /**
     * Compares each of the mod's files in the world with what the mod holds after reading it: anything it dropped or
     * changed while loading a world of an older version shows. Called once the mod has read its data.
     */
    @SuppressWarnings("unchecked")
    static void compareSaved(MinecraftServer server) {
        try {
            var storage = server.overworld().getDataStorage();
            var cache = storage.getClass().getDeclaredField("cache");
            cache.setAccessible(true);
            Map<String, SavedData> loaded = (Map<String, SavedData>) cache.get(storage);
            List<String> same = new ArrayList<>();
            List<String> changed = new ArrayList<>();
            Path data = server.getWorldPath(LevelResource.ROOT).resolve("data");
            try (var files = Files.list(data)) {
                for (Path file : files.filter(f -> f.getFileName().toString().startsWith("livingcolonists_")).sorted().toList()) {
                    String name = file.getFileName().toString().replace(".dat", "");
                    CompoundTag saved = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data");
                    SavedData held = loaded.get(name);
                    CompoundTag now = held == null ? null : held.save(new CompoundTag(), server.registryAccess());
                    if (now != null && !saved.contains("formatVersion")) {
                        // A file from before versions were written down gets one the next time it is saved.
                        now.remove("formatVersion");
                    }
                    if (saved.equals(now)) {
                        same.add(name.replace("livingcolonists_", "") + " " + saved.toString().length());
                    } else {
                        changed.add(name);
                        ModLog.info("Live run everyday: {} was {} and is {}", name, saved, now);
                    }
                }
            }
            kept = (changed.isEmpty() ? "PASS" : "FAIL") + ", unchanged after loading: " + same + ", changed: " + changed;
        } catch (ReflectiveOperationException | java.io.IOException e) {
            kept = "FAIL, " + e;
        }
        ModLog.info("Live run everyday: saved data, {}", kept);
    }
}
