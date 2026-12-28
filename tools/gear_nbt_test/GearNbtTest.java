// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativecommon.util.GearNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

/** Headless checks of what gear keeps through an upgrade recipe (gear/tuning #4, Creative Common util/GearNbt). */
public class GearNbtTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	/** As fresh from the crafting table (a new tool or armor piece carries Damage 0). */
	static boolean plain(ItemStack stack) {
		return ItemStack.matches(stack, new ItemStack(stack.getItem()));
	}

	public static void main(String[] args) {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		ItemStack from = new ItemStack(Items.IRON_CHESTPLATE);
		from.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
		from.setHoverName(Component.literal("Old Faithful"));
		from.setDamageValue(50);
		from.setRepairCost(7);
		CompoundTag trim = new CompoundTag();
		trim.putString("material", "minecraft:gold");
		from.getOrCreateTag().put("trim", trim);
		ItemStack to = GearNbt.keep(from, new ItemStack(Items.DIAMOND_CHESTPLATE));
		check(to.getEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION) == 3, "enchantment kept");
		check(to.getHoverName().getString().equals("Old Faithful"), "name kept");
		check(to.getBaseRepairCost() == 7, "repair cost kept");
		check(to.getTag().getCompound("trim").equals(trim), "armor trim kept");
		check(to.getDamageValue() == 0, "damage not kept");
		to.getTag().getCompound("trim").putString("material", "x");
		check(from.getTag().getCompound("trim").getString("material").equals("minecraft:gold"), "the old piece's tag is copied");

		ItemStack leather = new ItemStack(Items.LEATHER_CHESTPLATE);
		((DyeableLeatherItem) leather.getItem()).setColor(leather, 0x112233);
		check(plain(GearNbt.keep(leather, new ItemStack(Items.IRON_CHESTPLATE))), "leather color not put on iron");
		ItemStack dyed = GearNbt.keep(leather, new ItemStack(Items.LEATHER_CHESTPLATE));
		check(((DyeableLeatherItem) dyed.getItem()).getColor(dyed) == 0x112233, "leather color kept on leather");

		ItemStack shield = new ItemStack(Items.SHIELD);
		shield.getOrCreateTag().put("BlockEntityTag", new CompoundTag());
		check(GearNbt.keep(shield, new ItemStack(Items.SHIELD)).getTag().contains("BlockEntityTag"), "a shield's banner kept");
		ItemStack box = new ItemStack(Items.SHULKER_BOX);
		box.getOrCreateTag().put("BlockEntityTag", new CompoundTag());
		check(GearNbt.take(box) == null, "a block's contents never taken");
		check(plain(GearNbt.keep(new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.DIAMOND_CHESTPLATE))), "plain gear gives a plain result");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}
}
