package me.bytefox.livingcolonists.errands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.google.gson.JsonObject;
import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.colony.jobs.IJob;
import com.minecolonies.api.inventory.InventoryCitizen;
import com.minecolonies.core.colony.jobs.guard.JobKnight;
import com.minecolonies.core.colony.jobs.guard.JobRanger;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * What colonists carry, read through MineColonies' own InventoryCitizen and InventoryUtils, never stand-ins: 1.1.1451
 * dropped the methods the mod called, and nothing but a real call shows that.
 */
class InventoryLookupsTest {
    /** A guard tower that takes gear up to iron. */
    private static final int IRON = 2;

    private final IColony colony = mock(IColony.class, RETURNS_DEEP_STUBS);
    private final ICitizenData citizen = mock(ICitizenData.class, RETURNS_DEEP_STUBS);
    private final InventoryCitizen inventory = new InventoryCitizen("Darcy Abbott", true);

    @BeforeEach
    void setUp() {
        when(citizen.getName()).thenReturn("Darcy Abbott");
        when(citizen.getId()).thenReturn(1);
        when(citizen.getInventory()).thenReturn(inventory);
        when(colony.getID()).thenReturn(1);
        when(colony.getDimension()).thenReturn(Level.OVERWORLD);
        when(colony.getCitizenManager().getCitizens()).thenReturn(List.of(citizen));
        when(colony.getCitizenManager().getCivilian(1)).thenReturn(citizen);
    }

    private void carries(int slot, Item item, int count) {
        inventory.setStackInSlot(slot, new ItemStack(item, count));
    }

    /** What the guard_gear look-up says the guard lacks, armour left out: "sword, shield", or "" for nothing. */
    private String lacks(Class<? extends IJob<?>> guard, int maxLevel) {
        IJob<?> job = mock(guard);
        when(job.isGuard()).thenReturn(true);
        doAnswer(invocation -> job).when(citizen).getJob();
        IBuilding hut = mock(IBuilding.class);
        when(hut.getMaxEquipmentLevel()).thenReturn(maxLevel);
        when(citizen.getWorkBuilding()).thenReturn(hut);
        Errand check = GuardGear.all().stream().filter(errand -> errand.name().equals("guard_gear")).findFirst().orElseThrow();
        var answer = (Errand.Result.Answer) check.run(new Errand.Context(citizen, colony, null, List.of()), new JsonObject());
        String line = answer.reply().getAsJsonArray("missing_gear").get(0).getAsString();
        String armour = "lacks head, chest, legs, feet";
        assertTrue(line.contains(armour), line);
        return line.substring(line.indexOf(armour) + armour.length()).replaceFirst("^, ", "");
    }

    @Test
    void aKnightWithASwordAndAShieldLacksNeither() {
        carries(3, Items.IRON_SWORD, 1);
        carries(20, Items.SHIELD, 1);
        assertEquals("", lacks(JobKnight.class, IRON));
    }

    @Test
    void aKnightWithEmptyPocketsLacksBoth() {
        assertEquals(2, lacks(JobKnight.class, IRON).split(", ").length, "a weapon and a shield");
        assertTrue(lacks(JobKnight.class, IRON).endsWith("shield"));
    }

    @Test
    void aShieldAloneIsNoWeapon() {
        carries(0, Items.SHIELD, 1);
        String lacking = lacks(JobKnight.class, IRON);
        assertTrue(!lacking.isEmpty() && !lacking.contains("shield"), lacking);
    }

    @Test
    void aSwordAboveTheHutsLevelDoesNotCount() {
        carries(0, Items.NETHERITE_SWORD, 1);
        carries(1, Items.SHIELD, 1);
        assertTrue(!lacks(JobKnight.class, IRON).isEmpty(), "a netherite sword in a hut that takes iron");
        assertEquals("", lacks(JobKnight.class, 5));
    }

    @Test
    void theWrongWeaponDoesNotCount() {
        carries(0, Items.IRON_SWORD, 1);
        assertTrue(!lacks(JobRanger.class, 5).isEmpty(), "an archer with a sword");
        carries(1, Items.BOW, 1);
        assertEquals("", lacks(JobRanger.class, 5));
    }

    @Test
    void aWatchCountsOnlyWhatTheColonistGainsAcrossAllStacks() {
        MinecraftServer server = mock(MinecraftServer.class, RETURNS_DEEP_STUBS);
        ServerPlayer player = player(server);
        List<String> told = new ArrayList<>();
        doAnswer(invocation -> told.add(((Component) invocation.getArgument(0)).getString()))
                .when(player).sendSystemMessage(any(Component.class));
        carries(0, Items.DIAMOND, 5);
        IColonyManager colonies = mock(IColonyManager.class);
        when(colonies.getColonyByDimension(1, Level.OVERWORLD)).thenReturn(colony);
        try (MockedStatic<IColonyManager> manager = mockStatic(IColonyManager.class)) {
            manager.when(IColonyManager::getInstance).thenReturn(colonies);
            NotifyWhen notify = new NotifyWhen(new ItemIndex());
            JsonObject arguments = new JsonObject();
            arguments.addProperty("item", "diamond");
            arguments.addProperty("count", "3");
            var answer = (Errand.Result.Answer) notify.run(new Errand.Context(citizen, colony, player, List.of()), arguments);
            assertTrue(answer.reply().get("success").getAsBoolean(), answer.reply().toString());

            carries(1, Items.EMERALD, 10);
            notify.tick(server);
            assertEquals(0, notify.of(player.getUUID()).get(0).found(), "what they had before, or another item, isn't a find");
            carries(26, Items.DIAMOND, 2);
            notify.tick(server);
            assertEquals(2, notify.of(player.getUUID()).get(0).found());
            assertTrue(told.isEmpty(), "told too early: " + told);
            carries(0, Items.DIAMOND, 6);
            notify.tick(server);
        }
        assertEquals(1, told.size(), "not told about the third diamond");
    }

    private static ServerPlayer player(MinecraftServer server) {
        ServerPlayer player = mock(ServerPlayer.class, RETURNS_DEEP_STUBS);
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        when(player.getUUID()).thenReturn(id);
        when(player.clientInformation()).thenReturn(new ClientInformation("en_us", 8, ChatVisiblity.FULL, true, 0,
                HumanoidArm.RIGHT, false, true));
        try {
            var field = ServerPlayer.class.getDeclaredField("server");
            field.setAccessible(true);
            field.set(player, server);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        when(server.getPlayerList().getPlayer(id)).thenReturn(player);
        return player;
    }
}
