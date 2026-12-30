// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.SaintAlfonzo.creativecommon.swap.SwapLists;
import com.SaintAlfonzo.creativecommon.swap.SwapRemapper;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.money.MoneyAPI;
import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import io.github.lightman314.lightmanscurrency.api.traders.blockentity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.common.blocks.traderblocks.BookTraderBlock;
import io.github.lightman314.lightmanscurrency.common.blocks.traderblocks.ShelfBlock;
import io.github.lightman314.lightmanscurrency.common.blocks.traderblocks.reference.AuctionStandBlock;
import io.github.lightman314.lightmanscurrency.common.traders.item.ItemTraderData;
import io.github.lightman314.lightmanscurrency.integration.IntegrationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static dyeing.Game.block;
import static dyeing.Game.check;
import static dyeing.Game.eq;

/**
 * Lightman's Currency in the vanilla woods only (plan_1.4.0_build.md B160): a chunk section, items and traders are saved with
 * the Quark and driftwood blocks registered ({@code before}) and read in a second game without them ({@code after}), through
 * the real blocks, block entities, trader data and swap lists. Run by tools/test_lightmans_woods.sh.
 */
public final class LightmansWoodsTest {

	private static final String LC = "lightmanscurrency:";

	private static final java.util.UUID ALLY = new java.util.UUID(6, 1);

	private LightmansWoodsTest() {}

	/** before|after, an empty game folder, the save file, the folder of the swap lists, the pack's coin list. */
	public static void main(String[] args) throws Throwable {
		boolean before = args[0].equals("before");
		Game.boot(Path.of(args[1]), "minecraft", "lightmanscurrency", "quark", "biomesoplenty", "everycomp");
		Map<ResourceLocation, ResourceLocation> swaps = swaps(Path.of(args[3]));
		Map<ResourceLocation, ResourceLocation> cut = new TreeMap<>();
		swaps.forEach((old, now) -> {
			if (old.getPath().contains("_quark_") && old.getNamespace().equals("lightmanscurrency") || old.toString().matches("everycomp:lc/upgrade_aquatic/.*_driftwood")) cut.put(old, now);
		});
		eq(cut.size(), 84, "Quark and driftwood ids in the swap lists");

		// as in the mod's constructor; the mixin (after only) keeps the call from running
		boolean[] ran = new boolean[1];
		Game.load("lightmanscurrency", () -> {
			IntegrationUtil.SafeRunIfLoaded("quark", () -> {
				ran[0] = true;
				try {
					Class.forName("io.github.lightman314.lightmanscurrency.integration.quark.QuarkCustomWoodTypes", true, LightmansWoodsTest.class.getClassLoader());
				} catch (ClassNotFoundException e) {
					throw new IllegalStateException(e);
				}
			}, null);
			io.github.lightman314.lightmanscurrency.common.core.ModRegistries.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
		});
		eq(ran[0], before, "the Quark woods are set up");
		boolean[] other = new boolean[1];
		IntegrationUtil.SafeRunIfLoaded("everycomp", () -> other[0] = true, null);
		check(other[0], "calls for other mods still run");
		Game.fill();
		MoneyAPI.API.RegisterCurrencyType(io.github.lightman314.lightmanscurrency.api.money.types.builtin.CoinCurrencyType.INSTANCE);

		numberStates();
		// the server's list of names, which the mod asks
		@SuppressWarnings("unchecked")
		var players = (Map<java.util.UUID, String>) Game.get(null, net.minecraftforge.common.UsernameCache.class, "map");
		players.put(ALLY, "Ally");
		for (long id = 100; id < 1000; id++) players.put(new java.util.UUID(5, id), "Owner" + id);

		coins(Path.of(args[4]));

		if (before) save(cut, Path.of(args[2]));
		else load(cut, swaps, Path.of(args[2]));
		System.out.println(Game.fails == 0 ? "ALL " + Game.checks + " OK" : Game.fails + " FAILED of " + Game.checks);
		System.exit(Game.fails == 0 ? 0 : 1);
	}

	private static Map<ResourceLocation, ResourceLocation> swaps(Path dir) throws Exception {
		Map<ResourceLocation, ResourceLocation> out = new HashMap<>();
		for (String file : List.of("block_cuts.json", "mod_block_cuts.json")) {
			JsonObject lists = JsonParser.parseString(Files.readString(dir.resolve(file))).getAsJsonObject().getAsJsonObject("replaces");
			for (Map.Entry<String, JsonElement> e : lists.entrySet()) {
				for (JsonElement old : (JsonArray) e.getValue()) out.put(new ResourceLocation(old.getAsString()), new ResourceLocation(e.getKey()));
			}
		}
		return out;
	}

	/** The pack's coins: money is saved in them. */
	private static void coins(Path list) throws Exception {
		// a loader that sends no events: the mod asks other mods for more display types
		Game.set(null, net.minecraftforge.fml.ModLoader.class, "INSTANCE", Game.bare(net.minecraftforge.fml.ModLoader.class));
		io.github.lightman314.lightmanscurrency.api.money.coins.display.ValueDisplayAPI.Setup();
		io.github.lightman314.lightmanscurrency.api.money.coins.atm.ATMAPI.Setup();
		Object coins = io.github.lightman314.lightmanscurrency.api.money.coins.CoinAPI.API; // before the class that fills it
		var load = io.github.lightman314.lightmanscurrency.common.impl.CoinAPIImpl.class.getDeclaredMethod("loadMoneyDataFromJson", JsonObject.class);
		load.setAccessible(true);
		load.invoke(coins, JsonParser.parseString(Files.readString(list)).getAsJsonObject());
	}

	/** State numbers, as Forge deals them out when the registries close; a section of many blocks needs them. */
	private static void numberStates() {
		for (Block b : ForgeRegistries.BLOCKS) {
			for (BlockState s : b.getStateDefinition().getPossibleStates()) if (Block.BLOCK_STATE_REGISTRY.getId(s) < 0) Block.BLOCK_STATE_REGISTRY.add(s);
		}
	}

	/** As the game's chunk reader has it. */
	private static Codec<PalettedContainer<BlockState>> section() {
		return PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState());
	}

	private static Game.World world() {
		Game.World w = Game.world(false);
		w.serve(Game.dir);
		return w;
	}

	// ── the old game ──

	private static void save(Map<ResourceLocation, ResourceLocation> cut, Path file) throws Exception {
		// Every Compat's four, as its module makes them
		BlockBehaviour.Properties wood = BlockBehaviour.Properties.of(Material.WOOD).strength(2.0F);
		String ec = "everycomp:lc/upgrade_aquatic/";
		put(ec + "auction_stand_driftwood", new AuctionStandBlock(wood));
		put(ec + "shelf_driftwood", new ShelfBlock(wood, 1));
		put(ec + "shelf_2x2_driftwood", new ShelfBlock(wood, 4));
		put(ec + "bookshelf_trader_driftwood", new BookTraderBlock(wood));
		numberStates();

		CompoundTag root = new CompoundTag();
		PalettedContainer<BlockState> section = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES);
		ListTag blocks = new ListTag(), entities = new ListTag(), traders = new ListTag(), items = new ListTag();
		Game.World w = world();
		int at = 0;
		long id = 100;
		for (Map.Entry<ResourceLocation, ResourceLocation> e : cut.entrySet()) {
			Block old = block(e.getKey().toString()), now = block(e.getValue().toString());
			eq(old.getClass(), now.getClass(), e.getKey() + ": the class of its oak block");
			eq(new HashSet<>(names(old)), new HashSet<>(names(now)), e.getKey() + ": the states of its oak block");
			for (BlockState state : old.getStateDefinition().getPossibleStates()) {
				BlockPos pos = new BlockPos(at & 15, at >> 8, at >> 4 & 15);
				at++;
				section.set(pos.getX(), pos.getY(), pos.getZ(), state);
				CompoundTag b = new CompoundTag();
				b.putLong("pos", pos.asLong());
				b.putString("new", e.getValue().toString());
				if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) b.putString("facing", state.getValue(BlockStateProperties.HORIZONTAL_FACING).getName());
				blocks.add(b);
				BlockEntity be = ((net.minecraft.world.level.block.EntityBlock) old).newBlockEntity(pos, state);
				if (be == null) continue;
				if (be instanceof TraderBlockEntity<?>) {
					CompoundTag t = new CompoundTag();
					t.putLong("TraderID", ++id);
					be.load(t);
					w.lay(pos, state);
					traders.add(trader(w, pos, id));
				}
				entities.add(be.saveWithFullMetadata());
			}
			// an item in a chest, one of them inside a box with a name on it
			ItemStack stack = new ItemStack(ForgeRegistries.ITEMS.getValue(e.getKey()), 7);
			stack.setHoverName(Component.literal("Mine " + e.getKey()));
			items.add(stack.save(new CompoundTag()));
		}
		eq(traders.size() > 300, true, "traders saved: " + traders.size());
		root.put("states", section().encodeStart(NbtOps.INSTANCE, section).getOrThrow(false, m -> { }));
		root.put("blocks", blocks);
		root.put("entities", entities);
		root.put("traders", traders);
		root.put("items", items);
		check(root.getCompound("states").toString().contains("quark_azalea"), "the save names the old blocks");
		NbtIo.writeCompressed(root, file.toFile());
	}

	private static void put(String id, Block block) {
		ForgeRegistries.BLOCKS.register(new ResourceLocation(id), block);
		ForgeRegistries.ITEMS.register(new ResourceLocation(id), new BlockItem(block, new Item.Properties()));
	}

	private static List<String> names(Block block) {
		return block.getStateDefinition().getProperties().stream().map(p -> p.getName() + p.getPossibleValues()).toList();
	}

	/** A trader with stock, money, an owner, a name and settings, as the mod's own world data saves it. */
	private static CompoundTag trader(Game.World w, BlockPos pos, long id) {
		TraderData trader = new ItemTraderData(4, w, pos);
		trader.setID(id);
		((ItemTraderData) trader).getStorage().forceAddItem(new ItemStack(Items.DIAMOND, 640));
		CompoundTag tag = trader.save();
		CompoundTag coins = new CompoundTag(), coin = new CompoundTag();
		coin.putString("Coin", "lightmanscurrency:coin_gold");
		coin.putInt("Amount", 32);
		ListTag value = new ListTag();
		value.add(coin);
		coins.put("Value", value);
		coins.putString("Chain", "main");
		coins.putString("type", "lightmanscurrency:coins");
		ListTag money = new ListTag();
		money.add(coins);
		tag.put("StoredMoney", money);
		tag.putString("Name", "Shop " + id);
		tag.putBoolean("AlwaysShowOnTerminal", true);
		tag.putBoolean("NotificationsEnabled", true);
		tag.putInt("AcceptableTaxRate", 17);
		CompoundTag owner = new CompoundTag(), member = new CompoundTag();
		member.putUUID("id", new java.util.UUID(5, id));
		member.putString("name", "Owner" + id);
		owner.put("Player", member);
		CompoundTag typed = new CompoundTag();
		typed.putString("Type", "lightmanscurrency:player");
		typed.put("Player", member);
		tag.put("OwnerData", typed);
		ListTag allies = new ListTag();
		CompoundTag ally = new CompoundTag();
		ally.putUUID("id", ALLY);
		ally.putString("name", "Ally");
		allies.add(ally);
		tag.put("Allies", allies);
		// what this version of the mod makes of it, so that only the block can differ later
		TraderData own = new ItemTraderData(4, w, pos);
		own.load(tag);
		return own.save();
	}

	// ── the new game ──

	private static void load(Map<ResourceLocation, ResourceLocation> cut, Map<ResourceLocation, ResourceLocation> swaps, Path file) throws Exception {
		for (ResourceLocation id : cut.keySet()) check(!ForgeRegistries.BLOCKS.containsKey(id) && !ForgeRegistries.ITEMS.containsKey(id), id + " is not registered");
		Set<String> woods = new HashSet<>();
		for (ResourceLocation id : ForgeRegistries.BLOCKS.getKeys()) {
			var m = java.util.regex.Pattern.compile("shelf_2x2_(.+)").matcher(id.getPath());
			if (m.matches()) woods.add(m.group(1));
		}
		eq(woods, Set.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "crimson", "warped"), "the woods left");

		SwapLists lists = Game.bare(SwapLists.class);
		Game.set(lists, SwapLists.class, "replaces", swaps);
		Game.set(null, SwapLists.class, "loaded", lists);
		SwapRemapper.onIdMapping(null);

		CompoundTag root = NbtIo.readCompressed(file.toFile());
		String asked = root.getCompound("states").toString();
		check(asked.contains("quark_azalea") && asked.contains("driftwood"), "the save holds old blocks");
		PalettedContainer<BlockState> section = section().parse(NbtOps.INSTANCE, root.getCompound("states")).getOrThrow(false, m -> check(false, m));
		Game.World w = world();
		for (Tag t : root.getList("blocks", Tag.TAG_COMPOUND)) {
			CompoundTag b = (CompoundTag) t;
			BlockPos pos = BlockPos.of(b.getLong("pos"));
			BlockState state = section.get(pos.getX(), pos.getY(), pos.getZ());
			eq(ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString(), b.getString("new"), "block at " + pos);
			if (b.contains("facing")) eq(state.getValue(BlockStateProperties.HORIZONTAL_FACING), Direction.byName(b.getString("facing")), b.getString("new") + ": facing");
			w.lay(pos, state);
		}
		int kept = 0;
		for (Tag t : root.getList("entities", Tag.TAG_COMPOUND)) {
			CompoundTag tag = (CompoundTag) t;
			BlockPos pos = BlockEntity.getPosFromTag(tag);
			BlockEntity be = BlockEntity.loadStatic(pos, w.getBlockState(pos), tag);
			check(be != null && be.getType().isValid(w.getBlockState(pos)), "block entity at " + pos + " fits its new block");
			if (be == null) continue;
			eq(be.saveWithFullMetadata(), tag, "block entity at " + pos);
			kept++;
		}
		Map<Long, CompoundTag> saved = new HashMap<>();
		for (Tag t : root.getList("traders", Tag.TAG_COMPOUND)) {
			CompoundTag tag = (CompoundTag) t;
			String old = tag.getString("TraderBlock");
			TraderData trader = new ItemTraderData(4, w, BlockPos.ZERO);
			trader.load(tag);
			CompoundTag now = trader.save();
			eq(now.getString("TraderBlock"), cut.get(new ResourceLocation(old)).toString(), old + ": the trader's block");
			String text = now.toString();
			check(text.contains("minecraft:diamond") && text.contains("coin_gold") && now.getString("Name").startsWith("Shop ") && now.getInt("AcceptableTaxRate") == 17
					&& text.contains("Owner" + now.getLong("ID")) && text.contains("Ally"), old + ": stock, money, name, tax, owner and ally are there");
			now.remove("TraderBlock");
			tag.remove("TraderBlock");
			eq(now, tag, old + ": everything else the trader saves");
			saved.put(now.getLong("ID"), now);
		}
		for (Tag t : root.getList("entities", Tag.TAG_COMPOUND)) {
			if (((CompoundTag) t).contains("TraderID")) check(saved.containsKey(((CompoundTag) t).getLong("TraderID")), "the block's trader is in the list");
		}
		for (Tag t : root.getList("items", Tag.TAG_COMPOUND)) {
			CompoundTag tag = (CompoundTag) t;
			ItemStack stack = ItemStack.of(tag);
			ResourceLocation now = cut.get(new ResourceLocation(tag.getString("id")));
			eq(ForgeRegistries.ITEMS.getKey(stack.getItem()), now, tag.getString("id") + " as an item");
			eq(stack.getCount(), 7, tag.getString("id") + ": count");
			eq(stack.getTag(), tag.getCompound("tag"), tag.getString("id") + ": name");
		}
		System.out.println("read " + root.getList("blocks", Tag.TAG_COMPOUND).size() + " blocks, " + kept + " block entities, " + saved.size() + " traders, "
				+ root.getList("items", Tag.TAG_COMPOUND).size() + " items");
	}
}
