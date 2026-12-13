package ru.obabok.simplemasscraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

public class RecipeAutoClick {
    private static boolean altReleasedAfterStart;
    private static AbstractContainerMenu craftingMenu;
    private static RecipeDisplayId autoClickRecipeId = null;
    private static int timer;
    private static int currentTime = 0;
    private static ItemStack expectedInput = ItemStack.EMPTY;
    private static int recipeIndex;


    public static void tick(Minecraft client){
        if (craftingMenu != null) {
            SimpleMassCraftConfig config = SimpleMassCraftConfig.get();
            boolean altDown = client.hasAltDown();
            boolean stopForAlt = config.craftToggle ? altDown && altReleasedAfterStart : !altDown;
            if (stopForAlt || client.player == null || client.gameMode == null) {
                craftingMenu = null;
                return;
            }
            altReleasedAfterStart = !altDown;

            AbstractContainerMenu handler = client.player.containerMenu;
            boolean craftingScreenOpen = client.gui.screen() instanceof AbstractContainerScreen<?> screen
                    && screen.getMenu() == handler;
            if (!craftingScreenOpen || handler != craftingMenu) {
                if (config.stopOnCloseMenu) {
                    craftingMenu = null;
                    return;
                }
                if (!craftingScreenOpen || handler.getClass() != craftingMenu.getClass()) {
                    return;
                }
                boolean stonecutter = handler instanceof StonecutterMenu;
                int slotId = stonecutter ? StonecutterMenu.INPUT_SLOT : findResultSlot(handler);
                if (slotId == -1) return;
                ItemStack stack = handler.getSlot(slotId).getItem();
                if (!stack.isEmpty() && (!stonecutter || !ItemStack.isSameItem(stack, expectedInput))) return;
                craftingMenu = handler;
            }

            int currentHandlerSyncId = handler.containerId;
            if (handler instanceof StonecutterMenu stonecutter) {
                ItemStack inputSlot = handler.getSlot(0).getItem();
                if (config.craftToggle && !inputSlot.isEmpty() && !ItemStack.isSameItem(inputSlot, expectedInput)) return;
                if (inputSlot.isEmpty() && !expectedInput.isEmpty()) {

                    int totalSlots = handler.slots.size();
                    int inventoryStart = Math.max(0, totalSlots - 36);

                    for (int guiSlot = inventoryStart; guiSlot < totalSlots; guiSlot++) {
                        ItemStack stack = handler.getSlot(guiSlot).getItem();
                        if (!stack.isEmpty() && ItemStack.isSameItem(stack, expectedInput)) {
                            client.gameMode.handleContainerInput(currentHandlerSyncId, guiSlot, 0, ContainerInput.PICKUP, client.player);
                            client.gameMode.handleContainerInput(currentHandlerSyncId, 0, 0, ContainerInput.PICKUP, client.player);

                            if (!handler.getCarried().isEmpty()) { //check!
                                client.gameMode.handleContainerInput(currentHandlerSyncId, -999, 0, ContainerInput.PICKUP, client.player);
                            }
                            break;
                        }
                    }
                }


                recipeIndex = stonecutter.getSelectedRecipeIndex() == -1 ? recipeIndex : stonecutter.getSelectedRecipeIndex();
                //if (recipeIndex < 0) return;
                client.gameMode.handleInventoryButtonClick(currentHandlerSyncId, recipeIndex);

                ItemStack result = handler.getSlot(1).getItem();
                if (result.isEmpty()) return;
                client.gameMode.handleContainerInput(currentHandlerSyncId, 1, 1, ContainerInput.THROW, client.player);
                return;
            }
            if(currentTime >= timer){
                int resultSlotId = findResultSlot(handler);
                if (resultSlotId == -1) return;
                client.gameMode.handlePlaceRecipe(currentHandlerSyncId, autoClickRecipeId, true);
                client.gameMode.handleContainerInput(currentHandlerSyncId, resultSlotId, 1, ContainerInput.THROW, client.player);
                currentTime = 0;
            }
            currentTime++;
        }
    }

    private static int findResultSlot(AbstractContainerMenu handler){
        for (int i = 0; i < handler.slots.size(); i++) {
            if (handler.slots.get(i) instanceof ResultSlot) {
                return i;
            }
        }
        return -1;
    }
    public static void startAutoClickForStonecutter(StonecutterMenu menu) {
        craftingMenu = menu;
        altReleasedAfterStart = false;
        expectedInput = menu.getSlot(0).getItem().copy();
        recipeIndex = menu.getSelectedRecipeIndex();
    }

    public static void startAutoClick(RecipeDisplayId recipeId, AbstractContainerMenu menu) {
        craftingMenu = menu;
        altReleasedAfterStart = false;
        autoClickRecipeId = recipeId;
        timer = SimpleMassCraftConfig.get().massCraftDelay;
    }
}
