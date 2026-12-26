package me.bytefox.livingcolonists.dev;

import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.interactionhandling.IInteractionResponseHandler;
import com.minecolonies.api.colony.requestsystem.request.IRequest;
import com.minecolonies.api.colony.requestsystem.token.StandardToken;
import me.bytefox.livingcolonists.ModLog;
import me.bytefox.livingcolonists.client.NotebookScreen;
import me.bytefox.livingcolonists.client.TalkMenuScreen;
import me.bytefox.livingcolonists.items.ModItems;
import me.bytefox.livingcolonists.network.ConversationAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** The player's hands in the live run {@code everyday}: does what {@link Everyday} asks for, through the game's own windows. */
@EventBusSubscriber(modid = "livingcolonists", value = Dist.CLIENT)
public final class EverydayClient {
    private static String[] task = {};
    private static int ticks;
    private static int stage;

    private EverydayClient() {
    }

    @SubscribeEvent
    public static void chat(ClientChatReceivedEvent event) {
        if (!LiveRuns.run().equals("everyday")) {
            return;
        }
        String text = event.getMessage().getString();
        if (text.startsWith(Everyday.DO)) {
            task = text.substring(Everyday.DO.length()).split(" ");
            ticks = 0;
            stage = 0;
        } else if (event.getMessage().getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("livingcolonists.notify.found")) {
            ModLog.info("Live run everyday client: the chat says '{}'", text);
            shot("live-everyday-notify");
            tell("told");
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (task.length == 0 || minecraft.player == null || minecraft.gameMode == null) {
            return;
        }
        ticks++;
        try {
            switch (task[0]) {
                case "menu" -> menu(minecraft);
                case "gift" -> gift(minecraft);
                case "notebook" -> notebook(minecraft);
                case "dialog" -> dialog(minecraft);
                case "close" -> {
                    minecraft.options.keyShift.setDown(false);
                    minecraft.setScreen(null);
                    end();
                }
                default -> end();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            ModLog.warn("Live run everyday client: {} threw at stage {}", String.join(" ", task), stage, e);
            end();
        }
    }

    private static void end() {
        task = new String[0];
    }

    /** Goes on to the next stage once {@code ready}, and not before {@code after} ticks in this one. */
    private static boolean next(int after, BooleanSupplier ready) {
        if (ticks < after || !ready.getAsBoolean()) {
            return false;
        }
        stage++;
        ticks = 0;
        return true;
    }

    private static void again(String why) {
        ModLog.info("Live run everyday client: {}, once more", why);
        Minecraft.getInstance().setScreen(null);
        stage = 0;
        ticks = 0;
    }

    private static void tell(String what) {
        Minecraft.getInstance().getConnection().sendChat(LiveRuns.TOLD + what);
    }

    private static void shot(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(minecraft.gameDirectory, name + ".png", minecraft.getMainRenderTarget(), message -> {
        });
    }

    /** U at the colonist, then two things to say. */
    private static void menu(Minecraft minecraft) {
        BooleanSupplier open = () -> minecraft.screen instanceof TalkMenuScreen;
        switch (stage) {
            case 0 -> {
                if (next(20, () -> true)) {
                    PacketDistributor.sendToServer(new ConversationAction(ConversationAction.Action.TALK));
                }
            }
            case 1 -> {
                if (next(10, open)) {
                    minecraft.getConnection().sendCommand("lc menu " + task[1] + " " + task[2] + " how");
                }
            }
            case 2 -> {
                if (next(20, open)) {
                    shot("live-everyday-menu");
                    minecraft.getConnection().sendCommand("lc menu " + task[1] + " " + task[2] + " compliment");
                    end();
                }
            }
            default -> end();
        }
    }

    /** Shift and a right click open the colonist's inventory; the gift goes in with a shift click. */
    private static void gift(Minecraft minecraft) {
        Entity colonist = minecraft.level.getEntity(Integer.parseInt(task[1]));
        switch (stage) {
            case 0 -> {
                minecraft.options.keyShift.setDown(true);
                if (next(10, () -> colonist != null && minecraft.player.isShiftKeyDown())) {
                    minecraft.gameMode.interact(minecraft.player, colonist, InteractionHand.MAIN_HAND);
                    minecraft.options.keyShift.setDown(false);
                }
            }
            case 1 -> {
                if (next(20, () -> minecraft.screen instanceof AbstractContainerScreen<?>)) {
                    var menu = minecraft.player.containerMenu;
                    for (var slot : menu.slots) {
                        if (slot.container == minecraft.player.getInventory()
                                && BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString().equals(task[2])) {
                            minecraft.gameMode.handleInventoryMouseClick(menu.containerId, slot.index, 0, ClickType.QUICK_MOVE, minecraft.player);
                            break;
                        }
                    }
                } else if (ticks > 80) {
                    again("no inventory window");
                }
            }
            case 2 -> {
                if (next(20, () -> true)) {
                    shot("live-everyday-gift");
                    minecraft.player.closeContainer();
                    end();
                }
            }
            default -> end();
        }
    }

    /** The notebook from the hand, the letter's gift taken with a mouse click, then every section. */
    private static void notebook(Minecraft minecraft) {
        switch (stage) {
            case 0 -> {
                if (next(20, () -> true)) {
                    int slot = minecraft.player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.PROMISE_BOOK.get()));
                    if (slot >= 0 && slot < 9) {
                        minecraft.player.getInventory().selected = slot;
                    } else if (slot >= 9) {
                        minecraft.gameMode.handlePickItem(slot);
                    }
                }
            }
            case 1 -> {
                if (next(10, () -> true)) {
                    minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
                }
            }
            case 2 -> {
                if (next(20, () -> minecraft.screen instanceof NotebookScreen)) {
                    ((NotebookScreen) minecraft.screen).open(1);
                }
            }
            case 3 -> {
                if (next(10, () -> minecraft.screen instanceof NotebookScreen)) {
                    NotebookScreen book = (NotebookScreen) minecraft.screen;
                    for (int y = 0; y < book.height; y += 2) {
                        for (int x = 0; x < book.width; x += 2) {
                            Style style = book.styleAt(x, y);
                            if (style != null && style.getClickEvent() != null
                                    && style.getClickEvent().getValue().equals("/lc letter take " + task[1])) {
                                shot("live-everyday-letter");
                                book.mouseClicked(x + 1, y + 1, 0);
                                return;
                            }
                        }
                    }
                    ModLog.info("Live run everyday client: no button to take the letter's gift on '{}'", book.sectionKey());
                }
            }
            default -> {
                // Six sections without a model: promises, letters, relations, colony, settings, help.
                int section = stage - 4;
                if (section >= 6) {
                    tell("notebook");
                    end();
                } else if (ticks == 15) {
                    ((NotebookScreen) minecraft.screen).open(section);
                } else if (ticks == 25) {
                    shot("live-everyday-book-" + ((NotebookScreen) minecraft.screen).sectionKey());
                    next(0, () -> true);
                }
            }
        }
    }

    /**
     * A right click on the colonist opens MineColonies' own window; the button of the dialogue asked for is clicked. For
     * "fulfill" it goes on to the request in the colonist's list: an answered dialogue doesn't come up again for a while.
     */
    private static void dialog(Minecraft minecraft) throws ReflectiveOperationException {
        Entity colonist = minecraft.level.getEntity(Integer.parseInt(task[1]));
        switch (stage) {
            case 0 -> {
                if (next(40, () -> colonist != null)) {
                    minecraft.player.getInventory().selected = emptyHand(minecraft);
                    minecraft.gameMode.interact(minecraft.player, colonist, InteractionHand.MAIN_HAND);
                }
            }
            case 1 -> {
                if (next(20, () -> window(minecraft) != null)) {
                    Object window = window(minecraft);
                    if (task[4].equals("fulfill")) {
                        openRequest(colonist);
                        stage = 3;
                        return;
                    }
                    // Without a dialogue yet on this client MineColonies opens the colonist's main window: once more.
                    if (!window.getClass().getSimpleName().equals("WindowInteraction") || !turnTo(window)) {
                        again("not the dialogue yet but " + window.getClass().getSimpleName());
                    }
                } else if (ticks > 80) {
                    again("no window");
                }
            }
            case 2 -> {
                if (next(10, () -> true)) {
                    shot("live-everyday-dialog-" + task[2] + "-" + task[4]);
                    Object window = window(minecraft);
                    click(window, "response_" + (answer(current(window)) + 1));
                    end();
                }
            }
            case 3 -> {
                if (next(20, () -> true)) {
                    shot("live-everyday-fulfill");
                    ModLog.info("Live run everyday client: handing over in {}", window(minecraft).getClass().getSimpleName());
                    click(window(minecraft), "fulfill");
                    end();
                }
            }
            default -> end();
        }
    }

    private static int emptyHand(Minecraft minecraft) {
        for (int slot = 0; slot < 9; slot++) {
            if (minecraft.player.getInventory().getItem(slot).isEmpty()) {
                return slot;
            }
        }
        return minecraft.player.getInventory().selected;
    }

    // BlockUI is not on the compile classpath, its windows are reached by reflection.

    private static Object window(Minecraft minecraft) {
        Screen screen = minecraft.screen;
        if (screen == null || !screen.getClass().getName().equals("com.ldtteam.blockui.BOScreen")) {
            return null;
        }
        try {
            return screen.getClass().getMethod("getWindow").invoke(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void openRequest(Entity colonist) throws ReflectiveOperationException {
        var view = ((com.minecolonies.api.entity.citizen.AbstractEntityCitizen) colonist).getCitizenDataView();
        IRequest<?> request = view.getColony().getRequestManager().getRequestForToken(new StandardToken(UUID.fromString(task[3])));
        Object window = Class.forName("com.minecolonies.core.client.gui.citizen.RequestWindowCitizen")
                .getConstructor(ICitizenDataView.class, IRequest.class).newInstance(view, request);
        window.getClass().getMethod("open").invoke(window);
    }

    private static List<?> dialogs(Object window) throws ReflectiveOperationException {
        var field = window.getClass().getDeclaredField("interactions");
        field.setAccessible(true);
        return (List<?>) field.get(window);
    }

    private static IInteractionResponseHandler current(Object window) throws ReflectiveOperationException {
        var field = window.getClass().getDeclaredField("currentInteraction");
        field.setAccessible(true);
        return (IInteractionResponseHandler) dialogs(window).get(field.getInt(window));
    }

    /** The window shows one dialogue after another: goes on to the one asked for. */
    private static boolean turnTo(Object window) throws ReflectiveOperationException {
        List<?> dialogs = dialogs(window);
        for (int i = 0; i < dialogs.size(); i++) {
            Object dialog = dialogs.get(i);
            boolean wanted;
            if (task[2].equals("request")) {
                if (!dialog.getClass().getSimpleName().equals("RequestBasedInteraction")) {
                    continue;
                }
                var token = dialog.getClass().getDeclaredField("token");
                token.setAccessible(true);
                wanted = ((com.minecolonies.api.colony.requestsystem.token.IToken<?>) token.get(dialog)).getIdentifier().toString().equals(task[3]);
            } else {
                wanted = ((IInteractionResponseHandler) dialog).getInquiry().getContents() instanceof TranslatableContents inquiry
                        && inquiry.getKey().equals(Everyday.NEED);
            }
            if (wanted) {
                var field = window.getClass().getDeclaredField("currentInteraction");
                field.setAccessible(true);
                field.setInt(window, i);
                var show = window.getClass().getDeclaredMethod("setupInteraction");
                show.setAccessible(true);
                show.invoke(window);
                return true;
            }
        }
        return false;
    }

    private static int answer(IInteractionResponseHandler dialog) {
        for (int i = 0; i < dialog.getPossibleResponses().size(); i++) {
            if (dialog.getPossibleResponses().get(i).getContents() instanceof TranslatableContents button
                    && button.getKey().equals("com.minecolonies.coremod.gui.chat." + task[4])) {
                return i;
            }
        }
        throw new IllegalStateException("no button " + task[4] + " in " + dialog.getPossibleResponses());
    }

    /** The way a mouse click reaches a button in BlockUI. */
    private static void click(Object window, String id) throws ReflectiveOperationException {
        Class<?> button = Class.forName("com.ldtteam.blockui.controls.Button");
        Object pane = window.getClass().getMethod("findPaneOfTypeByID", String.class, Class.class).invoke(window, id, button);
        if (pane == null) {
            throw new IllegalStateException("no button " + id + " in " + window.getClass().getSimpleName());
        }
        button.getMethod("handleClick", double.class, double.class).invoke(pane, 1.0, 1.0);
    }
}
