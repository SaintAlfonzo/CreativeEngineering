// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphCompat;
import com.SaintAlfonzo.creativecompat.compat.EdFurnacePolymorphCompat;
import com.illusivesoulworks.polymorph.api.common.capability.IBlockEntityRecipeData;
import com.illusivesoulworks.polymorph.common.PolymorphForgeCapabilities;
import com.illusivesoulworks.polymorph.api.PolymorphApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import wile.engineersdecor.blocks.EdElectricalFurnace;
import wile.engineersdecor.blocks.EdFurnace;
import wile.engineersdecor.libmc.Inventories;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static dyeing.Game.check;
import static dyeing.Game.eq;

/**
 * Polymorph in Engineer's Decor's two furnaces and in Create's Crafting Blueprint (storage-and-item-loss #5), with the
 * real jars and our mixins put in: a picked smelting recipe is the one a furnace works on, for its time too, and a
 * blueprint crafts the recipe its icon shows.
 */
public final class PolymorphTest {

	private static final ResourceLocation A = new ResourceLocation("test:a_cracked"), B = new ResourceLocation("test:b_mossy"),
			ONLY = new ResourceLocation("test:only");

	private PolymorphTest() {}

	public static void main(String[] args) throws Throwable {
		Game.boot(Path.of(args[0]), "minecraft", "polymorph", "engineersdecor", "create");
		RecipeManager manager = new RecipeManager(net.minecraftforge.common.crafting.conditions.ICondition.IContext.EMPTY);
		List<Recipe<?>> recipes = new ArrayList<>();
		recipes.add(smelt(A, Items.BRICKS, Items.CRACKED_STONE_BRICKS, 200));
		recipes.add(smelt(B, Items.BRICKS, Items.MOSSY_STONE_BRICKS, 90));
		recipes.add(smelt(ONLY, Items.SAND, Items.GLASS, 150));
		recipes.add(craft("test:one_plank", new ItemStack(Items.OAK_PLANKS, 1), Items.STICK, Items.STICK));
		recipes.add(craft("test:four_planks", new ItemStack(Items.OAK_PLANKS, 4), Items.STICK, Items.STICK));
		recipes.add(craft("test:ladder", new ItemStack(Items.LADDER, 1), Items.STICK, Items.STICK));
		manager.replaceRecipes(recipes);
		Game.World world = Game.world(false);
		world.recipes = manager;

		// the mod's list of its block entity types, here the vanilla furnace's for the vanilla furnace block
		@SuppressWarnings("unchecked")
		var types = (java.util.Map<String, Object>) Game.get(null, wile.engineersdecor.libmc.Registries.class, "registered_block_entity_types");
		types.put("tet_furnace", net.minecraftforge.registries.RegistryObject.create(new ResourceLocation("furnace"), net.minecraftforge.registries.ForgeRegistries.BLOCK_ENTITY_TYPES));
		Game.set(types.get("tet_furnace"), net.minecraftforge.registries.RegistryObject.class, "value", net.minecraft.world.level.block.entity.BlockEntityType.FURNACE);
		EdFurnacePolymorphCompat.register();
		furnace(world, new Lab());
		furnace(world, new Electrical());
		blueprint(world, manager);
		// weaving stops the run when a call our mixins replace is not there
		Game.class.getClassLoader().loadClass("com.simibubi.create.content.equipment.blueprint.BlueprintEntity");
		Game.class.getClassLoader().loadClass("com.simibubi.create.content.equipment.blueprint.BlueprintMenu");
		Game.class.getClassLoader().loadClass("com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer");
		Game.class.getClassLoader().loadClass("wile.engineersdecor.blocks.EdFurnace$FurnaceContainer");
		Game.class.getClassLoader().loadClass("wile.engineersdecor.blocks.EdElectricalFurnace$ElectricalFurnaceContainer");
		System.out.println(Game.fails == 0 ? "ALL " + Game.checks + " OK" : Game.fails + " FAILED of " + Game.checks);
		System.exit(Game.fails == 0 ? 0 : 1);
	}

	private static SmeltingRecipe smelt(ResourceLocation id, Item in, Item out, int time) {
		return new SmeltingRecipe(id, "", Ingredient.of(in), new ItemStack(out), 0.1F, time);
	}

	private static CraftingRecipe craft(String id, ItemStack out, Item... in) {
		NonNullList<Ingredient> ingredients = NonNullList.create();
		for (Item i : in) ingredients.add(Ingredient.of(i));
		return new ShapelessRecipe(new ResourceLocation(id), "", out, ingredients);
	}

	// ── the furnaces; Polymorph hangs its data on the block as a Forge capability, here handed out directly ──

	private interface Oven {
		void look();

		Recipe<?> now();

		BlockEntity block();
	}

	private static IBlockEntityRecipeData data(BlockEntity be) {
		return PolymorphApi.common().tryCreateRecipeData(be).orElse(null);
	}

	private static final class Lab extends EdFurnace.FurnaceTileEntity implements Oven {
		private IBlockEntityRecipeData data;

		Lab() {
			super(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
		}

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			if (cap != PolymorphForgeCapabilities.BLOCK_ENTITY_RECIPE_DATA) return LazyOptional.empty();
			if (data == null) data = data(this);
			return LazyOptional.of(() -> data).cast();
		}

		@Override
		public net.minecraft.network.chat.Component getDisplayName() {
			return net.minecraft.network.chat.Component.empty();
		}

		@Override
		public void look() {
			updateCurrentRecipe();
		}

		@Override
		public Recipe<?> now() {
			return currentRecipe();
		}

		@Override
		public BlockEntity block() {
			return this;
		}
	}

	private static final class Electrical extends EdElectricalFurnace.ElectricalFurnaceTileEntity implements Oven {
		private IBlockEntityRecipeData data;

		Electrical() {
			super(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
		}

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			if (cap != PolymorphForgeCapabilities.BLOCK_ENTITY_RECIPE_DATA) return LazyOptional.empty();
			if (data == null) data = data(this);
			return LazyOptional.of(() -> data).cast();
		}

		@Override
		public net.minecraft.network.chat.Component getDisplayName() {
			return net.minecraft.network.chat.Component.empty();
		}

		@Override
		public void look() {
			updateCurrentRecipe();
		}

		@Override
		public Recipe<?> now() {
			return currentRecipe();
		}

		@Override
		public BlockEntity block() {
			return this;
		}
	}

	private static void furnace(Game.World world, Oven oven) {
		BlockEntity be = oven.block();
		String name = oven.getClass().getSimpleName();
		be.setLevel(world);
		Class<?> type = be.getClass().getSuperclass();
		var slots = (Inventories.StorageInventory) Game.get(be, type, "inventory_");
		IBlockEntityRecipeData data = PolymorphApi.common().getRecipeData(be).orElseThrow();
		check(data.getOwner() == be, name + ": Polymorph keeps data on the block");

		oven.look();
		eq(oven.now(), null, name + ": empty, no recipe");
		slots.setItem(0, new ItemStack(Items.BRICKS, 8));
		// the lab furnace asks as soon as the item is in, the electrical one on its next working tick (it needs power)
		if (oven instanceof Electrical) oven.look();
		eq(data.getRecipesList().size(), 2, name + ": both recipes are offered");
		oven.look();
		eq(oven.now().getId(), A, name + ": the first recipe unless picked");
		eq(time(be, world, slots), 200, name + ": its smelting time");

		data.selectRecipe(world.getRecipeManager().byKey(B).orElseThrow());
		oven.look();
		eq(oven.now().getId(), B, name + ": the picked recipe");
		eq(time(be, world, slots), 90, name + ": the picked recipe's smelting time");
		oven.look();
		eq(oven.now().getId(), B, name + ": still picked at the next look");

		// saved and read with the block
		CompoundTag saved = data.writeNBT();
		IBlockEntityRecipeData again = data(be);
		again.readNBT(saved);
		eq(again.getRecipe(net.minecraft.world.item.crafting.RecipeType.SMELTING, one(Items.BRICKS), world, new ArrayList<>()).map(Recipe::getId).orElse(null), B,
				name + ": picked after a reload");

		slots.setItem(0, new ItemStack(Items.SAND));
		oven.look();
		eq(oven.now().getId(), ONLY, name + ": another item smelts its own recipe");
		eq(time(be, world, slots), 150, name + ": and takes its time");
		slots.setItem(0, new ItemStack(Items.DIAMOND));
		oven.look();
		eq(oven.now(), null, name + ": an item with no recipe");
		eq(time(be, world, slots), 0, name + ": and no time");
	}

	private static net.minecraft.world.SimpleContainer one(Item item) {
		return new net.minecraft.world.SimpleContainer(new ItemStack(item), ItemStack.EMPTY, ItemStack.EMPTY);
	}

	private static int time(BlockEntity be, Game.World world, Inventories.StorageInventory slots) {
		return be instanceof Lab lab ? lab.getSmeltingTimeNeeded(world, slots.getItem(0)) : ((Electrical) be).getSmeltingTimeNeeded(world, slots.getItem(0));
	}

	// ── the blueprint ──

	private static void blueprint(Game.World world, RecipeManager manager) {
		CraftingContainer grid = grid(Items.STICK, Items.STICK);
		String first = manager.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, world).orElseThrow().getId().getPath();
		eq(shown(manager, grid, world, new ItemStack(Items.LADDER)), "ladder", "blueprint: the icon's item");
		eq(shown(manager, grid, world, new ItemStack(Items.OAK_PLANKS, 4)), "four_planks", "blueprint: the icon's count");
		eq(shown(manager, grid, world, new ItemStack(Items.OAK_PLANKS, 1)), "one_plank", "blueprint: the icon's count, 1");
		CompoundTag tag = new CompoundTag();
		tag.putString("x", "y");
		ItemStack tagged = new ItemStack(Items.LADDER);
		tagged.setTag(tag);
		eq(shown(manager, grid, world, tagged), "ladder", "blueprint: the item counts before its data");
		eq(shown(manager, grid, world, new ItemStack(Items.DIAMOND)), first, "blueprint: an icon set by hand crafts the first match");
		eq(shown(manager, grid, world, ItemStack.EMPTY), first, "blueprint: no icon, the first match");
		eq(shown(manager, grid(Items.DIAMOND, Items.DIAMOND), world, new ItemStack(Items.LADDER)), null, "blueprint: a grid with no recipe");
	}

	private static String shown(RecipeManager manager, CraftingContainer grid, Game.World world, ItemStack icon) {
		Optional<CraftingRecipe> found = BlueprintPolymorphCompat.recipeFor(manager, grid, world, icon);
		return found.map(r -> r.getId().getPath()).orElse(null);
	}

	private static CraftingContainer grid(Item... items) {
		CraftingContainer grid = new CraftingContainer(new AbstractContainerMenu(null, 0) {
			@Override
			public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean stillValid(net.minecraft.world.entity.player.Player player) {
				return true;
			}
		}, 3, 3);
		for (int i = 0; i < items.length; i++) grid.setItem(i, new ItemStack(items[i]));
		return grid;
	}
}
