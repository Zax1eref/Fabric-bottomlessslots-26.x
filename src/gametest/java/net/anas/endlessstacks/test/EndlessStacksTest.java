package net.anas.endlessstacks.test;

import net.anas.endlessstacks.EndlessStacks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public class EndlessStacksTest {
    private static final int MAX = EndlessStacks.MAX;

    @GameTest
    public void slotsHoldABillion(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        for (var item : List.of(Items.DIRT, Items.ENDER_PEARL, Items.MILK_BUCKET, Items.TOTEM_OF_UNDYING, Items.SHULKER_BOX)) {
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(item, MAX - 5));
            player.getInventory().add(new ItemStack(item, 9));
            equal(helper, player.getInventory().getItem(0).getCount(), MAX);
            equal(helper, player.getInventory().getItem(1).getCount(), 4);
        }
        // these stay alone
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIRT, 5000))));
        for (ItemStack stack : List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BUNDLE), new ItemStack(Items.WRITABLE_BOOK), new ItemStack(Items.LAVA_BUCKET), box)) {
            equal(helper, stack.getMaxStackSize(), 1);
        }
        // written to the disk and read again, also inside of a box
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        ItemStack dirt = new ItemStack(Items.DIRT, MAX);
        equal(helper, ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, dirt).getOrThrow()).getOrThrow().getCount(), MAX);
        // piled up by an older version of the mod
        equal(helper, ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, new ItemStack(Items.LAVA_BUCKET, 500)).getOrThrow()).getOrThrow().getCount(), 500);
        ItemStack read = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, box).getOrThrow()).getOrThrow();
        equal(helper, ItemStack.matches(read, box), true);
        equal(helper, ItemStack.validateStrict(box).isSuccess(), true);
        done(helper, player);
    }

    @GameTest(maxTicks = 60)
    public void nothingGetsLostOnTheGround(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(pos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.DIRT, MAX));
        chest.setItem(1, new ItemStack(Items.STONE, 70_000));
        chest.setItem(2, new ItemStack(Items.STONE, 80_000));
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
        helper.spawnItem(Items.SAND, 3.5F, 2, 3.5F).setItem(new ItemStack(Items.SAND, 4000));
        helper.spawnItem(Items.SAND, 3.5F, 2, 3.5F).setItem(new ItemStack(Items.SAND, 5000));
        helper.succeedWhen(() -> {
            List<ItemEntity> items = helper.getEntities(EntityTypes.ITEM);
            // one for each slot, and the two at the end are one by now
            equal(helper, items.size(), 4);
            equal(helper, items.stream().filter(i -> i.getItem().is(Items.SAND)).toList().getFirst().getItem().getCount(), 9000);
            equal(helper, items.stream().filter(i -> i.getItem().is(Items.STONE)).mapToInt(i -> i.getItem().getCount()).sum(), 150_000);
            equal(helper, items.stream().filter(i -> i.getItem().is(Items.DIRT)).mapToInt(i -> i.getItem().getCount()).sum(), MAX);
        });
    }

    @GameTest
    public void comparatorsMeasureAsBefore(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.CHEST);
        ChestBlockEntity chest = helper.getBlockEntity(pos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.DIRT, 64));
        equal(helper, AbstractContainerMenu.getRedstoneSignalFromContainer(chest), 1);
        chest.setItem(0, new ItemStack(Items.DIRT, MAX));
        equal(helper, AbstractContainerMenu.getRedstoneSignalFromContainer(chest), 1);
        for (int i = 0; i < 14; i++) {
            chest.setItem(i, new ItemStack(Items.ENDER_PEARL, 16));
        }
        equal(helper, AbstractContainerMenu.getRedstoneSignalFromContainer(chest), 8);
        for (int i = 0; i < 27; i++) {
            chest.setItem(i, new ItemStack(Items.DIRT, i % 2 == 0 ? 64 : MAX));
        }
        equal(helper, AbstractContainerMenu.getRedstoneSignalFromContainer(chest), 15);
        helper.succeed();
    }

    @GameTest
    public void craftingAMillionTimesDoesNotStopTheGame(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), pos));
        menu.getSlot(1).set(new ItemStack(Items.OAK_LOG, 1_000_000));
        long before = System.nanoTime();
        menu.clicked(0, 0, ContainerInput.QUICK_MOVE, player);
        System.out.println("1000 crafts: " + (System.nanoTime() - before) / 1_000_000F + " ms");
        equal(helper, menu.getSlot(1).getItem().getCount(), 999_000);
        equal(helper, player.getInventory().countItem(Items.OAK_PLANKS), 4000);
        menu.clicked(0, 1, ContainerInput.THROW, player);
        equal(helper, menu.getSlot(1).getItem().getCount(), 998_936);

        // a billion over three slots, by dragging
        menu.getSlot(1).set(ItemStack.EMPTY);
        menu.setCarried(new ItemStack(Items.DIRT, MAX));
        menu.clicked(-999, AbstractContainerMenu.getQuickcraftMask(0, 0), ContainerInput.QUICK_CRAFT, player);
        for (int i = 1; i <= 3; i++) {
            menu.clicked(i, AbstractContainerMenu.getQuickcraftMask(1, 0), ContainerInput.QUICK_CRAFT, player);
        }
        menu.clicked(-999, AbstractContainerMenu.getQuickcraftMask(2, 0), ContainerInput.QUICK_CRAFT, player);
        equal(helper, menu.getSlot(1).getItem().getCount(), 333_333_333);
        equal(helper, menu.getCarried().getCount(), 1);
        // two full slots do not become one with a wrong number
        menu.getSlot(10).set(new ItemStack(Items.DIRT, MAX));
        menu.getSlot(1).set(new ItemStack(Items.DIRT, MAX));
        menu.clicked(1, 0, ContainerInput.QUICK_MOVE, player);
        equal(helper, menu.slots.stream().mapToLong(s -> s.getItem().is(Items.DIRT) ? s.getItem().getCount() : 0).sum(), 2L * MAX + 2 * 333_333_333L);
        menu.setCarried(ItemStack.EMPTY);
        helper.getEntities(EntityTypes.ITEM).forEach(ItemEntity::discard);
        done(helper, player);
    }

    @GameTest
    public void whatWasAloneBeforeIsTakenOneByOne(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().clearContent();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());

        // the anvil takes one enchanted book
        var sharpness = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
        AnvilMenu anvil = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), pos));
        player.giveExperienceLevels(100);
        anvil.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        anvil.getSlot(1).set(EnchantmentHelper.createBook(new EnchantmentInstance(sharpness, 3)).copyWithCount(20));
        anvil.clicked(2, 0, ContainerInput.PICKUP, player);
        equal(helper, EnchantmentHelper.getItemEnchantmentLevel(sharpness, anvil.getCarried()), 3);
        equal(helper, anvil.getSlot(1).getItem().getCount(), 19);
        anvil.setCarried(ItemStack.EMPTY);
        anvil.getSlot(1).set(ItemStack.EMPTY);

        // one bucket of powder snow becomes one empty bucket
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POWDER_SNOW_BUCKET, 3));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
            new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false)));
        equal(helper, player.getInventory().countItem(Items.POWDER_SNOW_BUCKET), 2);
        equal(helper, player.getInventory().countItem(Items.BUCKET), 1);

        // prices end at 64 as before
        MerchantOffer offer = new MerchantOffer(new ItemCost(Items.EMERALD, 60), new ItemStack(Items.DIRT), 10, 1, 1);
        offer.addToSpecialPriceDiff(500);
        equal(helper, offer.getCostA().getCount(), 64);
        done(helper, player);
    }

    /** Uses everything that is alone in the normal game and stacks now, in the air and on the ground. Two of three have to be left. */
    @GameTest
    public void usingOneLeavesTheOthers(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
        player.snapTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() - 1.5, 0, 45);
        List<String> wrong = new ArrayList<>();
        int tried = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item, 3);
            if (stack.isEmpty() || EndlessStacks.usual(stack) != 1 || EndlessStacks.limit(stack) != MAX) {
                continue;
            }
            tried++;
            for (boolean ground : new boolean[]{false, true}) {
                BlockPos.betweenClosed(pos.offset(-1, 1, -1), pos.offset(1, 3, 1)).forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), 2));
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
                player.getInventory().clearContent();
                player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(stack));
                player.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
                if (ground) {
                    player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
                        new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), net.minecraft.core.Direction.UP, pos, false));
                } else {
                    player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
                    if (player.isUsingItem()) {
                        player.setItemInHand(InteractionHand.MAIN_HAND, player.getMainHandItem().finishUsingItem(level, player));
                        player.stopUsingItem();
                    }
                }
                int left = player.getInventory().countItem(item);
                if (left < 2 || left > 3) {
                    wrong.add(item + (ground ? " on the ground: " : " in the air: ") + left);
                }
            }
        }
        System.out.println("used " + tried + " kinds of items: " + wrong);
        level.getEntities(player, new net.minecraft.world.phys.AABB(pos).inflate(8)).forEach(net.minecraft.world.entity.Entity::discard);
        equal(helper, wrong, List.of());
        helper.assertTrue(tried > 80, Component.literal("only " + tried));
        done(helper, player);
    }

    @GameTest
    public void numbersAreShort(GameTestHelper helper) {
        equal(helper, List.of(999, 1000, 1999, 12_345, 999_999, 1_000_000, 7_950_000, 999_999_999, MAX).stream().map(EndlessStacks::shorten).toList(),
            List.of("999", "1K", "1.9K", "12K", "999K", "1M", "7.9M", "999M", "1B"));
        helper.succeed();
    }

    private static void done(GameTestHelper helper, ServerPlayer player) {
        player.getInventory().clearContent();
        player.discard();
        helper.succeed();
    }

    private static void equal(GameTestHelper helper, Object is, Object should) {
        helper.assertTrue(is.equals(should), Component.literal("is " + is + ", should be " + should));
    }
}
