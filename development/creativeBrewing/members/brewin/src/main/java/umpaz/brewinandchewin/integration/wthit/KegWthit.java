package umpaz.brewinandchewin.integration.wthit;

import java.util.Optional;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import mcp.mobius.waila.api.component.PairComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import umpaz.brewinandchewin.common.BnCConfiguration;
import umpaz.brewinandchewin.common.block.entity.KegBlockEntity;
import umpaz.brewinandchewin.common.crafting.KegFermentingRecipe;
import umpaz.brewinandchewin.common.utility.BnCTextUtils;
import umpaz.brewinandchewin.common.utility.KegBrew;

/**
 * Port addition, WTHIT plugin (feature_writeup/wthit_lines.md 2.8): the keg's temperature and fermentation, which the
 * keg only syncs to clients when its inventory changes. WTHIT's own Forge lines already list the keg's items and tank.
 * Lines: "Temperature: Warm"; then, while a recipe matches, "Fermenting: Beer 45%" with "Time left: 2.2 days" (at the current speed) or, when the keg is the wrong
 * temperature for it, "Beer: Must Be Cold" (the recipe book's words). With the pack's heat scale on (plan_cold_sweat.md
 * 2.11) the temperature line adds the heat, "Temperature: Warm (64)", and "Keg speed: 110%" follows it. Declared in {@code waila_plugins.json}; off with
 * {@code wthitKeg} in brewinandchewin-client.toml.
 */
public final class KegWthit implements IWailaCommonPlugin, IWailaClientPlugin, IBlockComponentProvider,
        IDataProvider<KegBlockEntity> {

    private static final String KEY = "brewinandchewin";
    private static final ResourceLocation TEMPERATURE = new ResourceLocation("brewinandchewin", "keg_temperature");
    private static final ResourceLocation SPEED = new ResourceLocation("brewinandchewin", "keg_speed");
    private static final ResourceLocation TIME_LEFT = new ResourceLocation("brewinandchewin", "keg_time_left");
    private static final ResourceLocation FERMENTING = new ResourceLocation("brewinandchewin", "keg_fermenting");

    @Override
    public void register(ICommonRegistrar registrar) {
        registrar.blockData(this, KegBlockEntity.class);
    }

    @Override
    public void register(IClientRegistrar registrar) {
        registrar.body(this, KegBlockEntity.class);
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<KegBlockEntity> accessor, IPluginConfig config) {
        KegBlockEntity keg = accessor.getTarget();
        CompoundTag out = new CompoundTag();
        int temperature = keg.getTemperature();
        out.putInt("Temp", temperature);
        double heat = keg.getPackHeat();
        if (!Double.isNaN(heat)) {
            out.putInt("Heat", (int) Math.round(heat));
            out.putInt("Speed", (int) Math.round(keg.getPackSpeed() * 100.0));
        }
        Optional<KegFermentingRecipe> recipe = keg.getRecipeWithoutTemperature();
        if (recipe.isPresent()) {
            KegFermentingRecipe r = recipe.get();
            out.put("Making", r.getResultItem().save(new CompoundTag()));
            out.putInt("Want", r.getTemperature());
            out.putBoolean("Valid", KegBlockEntity.isValidTemp(temperature, r.getTemperature()));
            int total = r.getFermentTime();
            int time = keg.getFermentTime();
            out.putInt("Percent", total <= 0 ? 0 : (int) Math.min(99L, time * 100L / total));
            out.putDouble("Left", Math.max(0, total - time) / Math.max(0.001, keg.getPackSpeed()));
        }
        data.raw().put(KEY, out);
    }

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getData().raw().getCompound(KEY);
        if (!data.contains("Temp") || !BnCConfiguration.wthitKeg.get()) {
            return;
        }
        Component step = temperatureName(data.getInt("Temp"));
        if (data.contains("Heat")) {
            step = Component.translatable("brewinandchewin.wthit.keg.heat", step, data.getInt("Heat"));
        }
        tooltip.setLine(TEMPERATURE, new PairComponent(BnCTextUtils.getTranslation("wthit.keg.temperature"), step));
        if (data.contains("Speed")) {
            tooltip.setLine(SPEED, new PairComponent(BnCTextUtils.getTranslation("wthit.keg.speed"),
                    Component.translatable("brewinandchewin.wthit.keg.speed_value", data.getInt("Speed"))));
        }
        if (!data.contains("Making")) {
            return;
        }
        Component making = ItemStack.of(data.getCompound("Making")).getHoverName();
        if (data.getBoolean("Valid")) {
            String days = KegBrew.days(Math.max(KegBrew.DAY / 10.0, data.getDouble("Left")));
            tooltip.setLine(FERMENTING, new PairComponent(BnCTextUtils.getTranslation("wthit.keg.fermenting"),
                    Component.translatable("brewinandchewin.wthit.keg.progress", making, data.getInt("Percent"))));
            tooltip.setLine(TIME_LEFT, new PairComponent(BnCTextUtils.getTranslation("wthit.keg.time_left"),
                    BnCTextUtils.getTranslation(days.equals("1") ? "jei.fermenting.day" : "jei.fermenting.days", days)));
        } else {
            tooltip.setLine(FERMENTING, new PairComponent(making.copy(),
                    Component.translatable("brewinandchewin.container.keg.temperature_requirement",
                            temperatureName(data.getInt("Want"))).withStyle(ChatFormatting.RED)));
        }
    }

    /** The keg GUI's names: 1 cold, 2 chilly, 3 normal, 4 warm, 5 hot. */
    private static MutableComponent temperatureName(int temperature) {
        return switch (temperature) {
            case 1 -> BnCTextUtils.getTranslation("container.keg.cold");
            case 2 -> BnCTextUtils.getTranslation("container.keg.chilly");
            case 4 -> BnCTextUtils.getTranslation("container.keg.warm");
            case 5 -> BnCTextUtils.getTranslation("container.keg.hot");
            default -> BnCTextUtils.getTranslation("container.keg.normal");
        };
    }
}
