package umpaz.brewinandchewin.common.block.entity;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import umpaz.brewinandchewin.BrewinAndChewin;
import umpaz.brewinandchewin.common.BnCConfiguration;
import umpaz.brewinandchewin.common.block.KegBlock;
import umpaz.brewinandchewin.common.block.entity.container.KegMenu;
import umpaz.brewinandchewin.common.block.entity.container.SidedKegWrapper;
import umpaz.brewinandchewin.common.container.AbstractedFluidTank;
import umpaz.brewinandchewin.common.container.AbstractedItemHandler;
import umpaz.brewinandchewin.common.crafting.KegFermentingRecipe;
import umpaz.brewinandchewin.common.crafting.KegPouringRecipe;
import umpaz.brewinandchewin.common.registry.BnCBlockEntityTypes;
import umpaz.brewinandchewin.common.registry.BnCItems;
import umpaz.brewinandchewin.common.registry.BnCRecipeTypes;
import umpaz.brewinandchewin.common.tag.BnCTags;
import umpaz.brewinandchewin.common.utility.AbstractedFluidStack;
import umpaz.brewinandchewin.common.utility.BnCHeatSources;
import umpaz.brewinandchewin.common.utility.BnCItemUtils;
import umpaz.brewinandchewin.common.utility.BnCPackHeat;
import umpaz.brewinandchewin.common.utility.BnCTextUtils;
import umpaz.brewinandchewin.common.utility.FluidUnit;
import umpaz.brewinandchewin.common.utility.KegBrew;
import umpaz.brewinandchewin.common.utility.KegClock;
import umpaz.brewinandchewin.common.utility.KegRecipeWrapper;
import umpaz.brewinandchewin.forge.container.KegFluidTankForge;
import umpaz.brewinandchewin.forge.container.KegPipeFluidHandlerForge;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;
import vectorwing.farmersdelight.common.utility.ItemUtils;

public class KegBlockEntity extends SyncedBlockEntity implements MenuProvider, Nameable, RecipeHolder, KegBrew.Keg {
   public static final int CONTAINER_SLOT = 4;
   public static final int OUTPUT_SLOT = 5;
   /** Port (alcohol.md 8.4): 2.0's fluid slot pair, filled containers in and the emptied ones out. */
   public static final int FLUID_IN_SLOT = 6;
   public static final int FLUID_OUT_SLOT = 7;
   /**
    * Port (remainder_buffer.md 3.6): ingredient leftovers (glass bottles, bowls, buckets) wait here, then in
    * FLUID_OUT_SLOT, instead of being thrown out of the keg. Take-only, like the output.
    */
   public static final int REMAINDER_SLOT = 8;
   public static final int INVENTORY_SIZE = 9;
   public static final int RANGE = 2;
   private final AbstractedItemHandler inventory;
   private final SidedKegWrapper inputHandler;
   private final SidedKegWrapper outputHandler;
   private final AbstractedFluidTank fluidTank;
   private final KegRecipeWrapper recipeWrapper;
   private final LazyOptional<IItemHandler> inputCap;
   private final LazyOptional<IItemHandler> outputCap;
   private final LazyOptional<?> fluidCap;
   /** Port (creative-brewing #5): the ferment's progress, in units of 24000 a day (KegBrew, KegClock). */
   private final KegBrew brew = new KegBrew();
   private int fermentTimeTotal;
   /** The clock at the last tick, saved, so an unloaded keg catches up; -1 = not known (a new keg, an older save). */
   private long lastClock = -1L;
   /** The recipe that can ferment now, set by batch() for finish(). */
   @Nullable
   private KegFermentingRecipe batchRecipe;
   private Component customName;
   private boolean deferFluidExtraction = false;
   private boolean currentlyOperating = false;
   public int kegTemperature;
   private boolean initialisedTemperature = false;
   /** The pack's heat (Creative Atmosphere BlockHeat, 0 to 100) at the keg, or NaN: then the count above rules. Synced, not saved. */
   private double packHeat = Double.NaN;
   /** The keg step and fermenting speed from packHeat, refreshed with it (updatePackHeat). */
   private int packStep = 3;
   private double packSpeed = 1.0;
   /**
    * Ruling CS-73 (row temperature #75): the step and speed a ferment runs on, read from packHeat at the start and at
    * each checkpoint of progress (BnCConfiguration.kegHeatReads: 1, 2, 4, 8 or 16 reads per ferment; default 4), so a
    * change around the keg takes time to reach the brew. NaN = not read yet (follows packHeat). Not saved.
    */
   private double brewHeat = Double.NaN;
   private int brewStep = 3;
   private double brewSpeed = 1.0;
   protected final ContainerData kegData;
   private final Object2IntOpenHashMap<ResourceLocation> usedRecipeTracker;
   private ResourceLocation lastRecipeID;
   private boolean checkNewRecipe;
   private boolean checkFluidSlot = true;

   public KegBlockEntity(BlockPos pos, BlockState state) {
      super(BnCBlockEntityTypes.KEG, pos, state);
      this.inventory = this.createHandler();
      this.inputHandler = BrewinAndChewin.getHelper().createSidedKegWrapper(this.inventory, Direction.UP);
      this.outputHandler = BrewinAndChewin.getHelper().createSidedKegWrapper(this.inventory, Direction.DOWN);
      this.fluidTank = this.createFluidTank();
      this.kegData = this.createIntArray();
      this.usedRecipeTracker = new Object2IntOpenHashMap<>();
      this.checkNewRecipe = true;
      this.recipeWrapper = BrewinAndChewin.getHelper().createRecipeWrapper(this.inventory, this.fluidTank);
      this.inputCap = LazyOptional.of(() -> (IItemHandler)this.inputHandler);
      this.outputCap = LazyOptional.of(() -> (IItemHandler)this.outputHandler);
      this.fluidCap = LazyOptional.of(() -> new KegPipeFluidHandlerForge((KegFluidTankForge)this.fluidTank, this));
   }

   @Override
   public void load(CompoundTag compound) {
      super.load(compound);
      this.inventory.readFromNbt(compound.getCompound("Inventory"));
      this.fluidTank.readFromNbt(compound.getCompound("FluidTank"));
      this.brew.load((double)compound.getInt("FermentTime") + compound.getDouble("FermentCarry"));
      this.fermentTimeTotal = compound.getInt("FermentTimeTotal");
      this.lastClock = compound.contains("FermentClock", 4) ? compound.getLong("FermentClock") : -1L;
      if (compound.contains("FermentRecipe", 8)) {
         this.lastRecipeID = ResourceLocation.tryParse(compound.getString("FermentRecipe"));
      }
      if (compound.contains("CustomName", 8)) {
         this.customName = Serializer.fromJson(compound.getString("CustomName"));
      }

      CompoundTag compoundRecipes = compound.getCompound("RecipesUsed");

      for (String key : compoundRecipes.getAllKeys()) {
         ResourceLocation id = ResourceLocation.tryParse(key);
         if (id != null) {
            this.usedRecipeTracker.put(id, compoundRecipes.getInt(key));
         }
      }

      if (compound.contains("Temperature", 3)) {
         this.kegTemperature = compound.getInt("Temperature");
      }

      // client copy from the update tag; absent (pack scale off, or a save) -> NaN until the next updateTemperature
      this.setPackHeat(compound.contains("PackHeat", 6) ? compound.getDouble("PackHeat") : Double.NaN);

      this.checkNewRecipe = true;
      this.checkFluidSlot = true;
   }

   public static AbstractedFluidStack getMealFromItem(ItemStack kegStack) {
      if (!kegStack.is(BnCItems.KEG)) {
         return AbstractedFluidStack.EMPTY;
      } else {
         CompoundTag tag = BlockItem.getBlockEntityData(kegStack);
         if (tag == null || tag.isEmpty()) {
            return AbstractedFluidStack.EMPTY;
         }
         return tag.contains("FluidTank", 10)
            ? BrewinAndChewin.getHelper().deserializeTankFluidStack(tag.getCompound("FluidTank"))
            : AbstractedFluidStack.EMPTY;
      }
   }

   public AbstractedFluidStack getOutput() {
      return this.fluidTank.getAbstractedFluid();
   }

   public SidedKegWrapper getSidedHandler(Direction direction) {
      return direction == Direction.UP ? this.inputHandler : this.outputHandler;
   }

   public CompoundTag writeMeal(CompoundTag tag) {
      return this.writeDrink(tag);
   }

   @Override
   public void saveAdditional(CompoundTag compound) {
      super.saveAdditional(compound);
      compound.put("Inventory", this.inventory.writeToNbt());
      compound.put("FluidTank", this.fluidTank.writeToNbt());
      compound.putInt("FermentTime", this.getFermentTime());
      compound.putDouble("FermentCarry", this.brew.progress() - (double)this.getFermentTime());
      compound.putInt("FermentTimeTotal", this.fermentTimeTotal);
      if (this.lastClock >= 0L) {
         compound.putLong("FermentClock", this.lastClock);
      }
      if (this.lastRecipeID != null) {
         compound.putString("FermentRecipe", this.lastRecipeID.toString());
      }
      if (this.customName != null) {
         compound.putString("CustomName", Serializer.toJson(this.customName));
      }

      CompoundTag compoundRecipes = new CompoundTag();
      this.usedRecipeTracker.forEach((recipeId, craftedAmount) -> compoundRecipes.putInt(recipeId.toString(), craftedAmount));
      compound.put("RecipesUsed", compoundRecipes);
   }

   private CompoundTag writeUpdateTag(CompoundTag compound) {
      super.saveAdditional(compound);
      compound.put("Inventory", this.inventory.writeToNbt());
      compound.put("FluidTank", this.fluidTank.writeToNbt());
      compound.putInt("FermentTime", this.getFermentTime());
      compound.putInt("FermentTimeTotal", this.fermentTimeTotal);
      compound.putInt("Temperature", this.kegTemperature);
      if (!Double.isNaN(this.packHeat)) {
         compound.putDouble("PackHeat", this.packHeat);
      }
      return compound;
   }

   /** The keg item's BlockEntityTag: the tank (when not empty) and the custom name. */
   public CompoundTag writeDrink(CompoundTag compound) {
      compound.putString("id", ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(BnCBlockEntityTypes.KEG).toString());
      if (this.customName != null) {
         compound.putString("CustomName", Serializer.toJson(this.customName));
      }

      if (!this.fluidTank.isEmpty()) {
         compound.put("FluidTank", this.fluidTank.writeToNbt());
      }

      return compound;
   }

   public static boolean isValidTemp(int kegTemp, int want) {
      return switch (want) {
         case 1 -> kegTemp <= 1;
         case 2 -> kegTemp <= 2;
         case 3 -> kegTemp < 5 && kegTemp > 1;
         case 4 -> kegTemp >= 4;
         case 5 -> kegTemp >= 5;
         default -> false;
      };
   }

   protected boolean canFerment(KegFermentingRecipe recipe, KegBlockEntity keg) {
      if (!this.hasInput()) {
         return false;
      } else if (this.level == null) {
         return false;
      } else if (!isValidTemp(keg.getTemperature(), recipe.getTemperature())) {
         return false;
      } else if (!this.remaindersFit()) {
         return false;
      } else if (recipe.getResult().right().isPresent()
         && !this.inventory.insertItem(OUTPUT_SLOT, recipe.getResult().right().get().copy(), true).isEmpty()) {
         return false; // Port: a full output slot would swallow the result
      } else if (recipe.getFluidIngredient().isEmpty()) {
         return keg.fluidTank.isEmpty();
      } else {
         return !recipe.getFluidIngredient().get().ingredient().matches(keg.fluidTank.getAbstractedFluid())
            ? false
            : keg.fluidTank.getAbstractedFluid().amount() % recipe.getFluidIngredient().get().amount() == 0L;
      }
   }

   /**
    * Port (creative-brewing #5): ferments for the time since the last tick, one clock step or all the time the keg was
    * unloaded (KegBrew). The temperature is read first, so a keg that just loaded knows it before it catches up.
    */
   public static void fermentingTick(Level level, BlockPos pos, BlockState state, KegBlockEntity keg) {
      if (!(level instanceof ServerLevel server)) {
         return;
      }
      boolean heartbeat = level.getGameTime() % 80L == 0L;
      if (heartbeat || !keg.initialisedTemperature) {
         keg.updateTemperature();
      }

      long now = KegClock.now(server);
      long passed = keg.lastClock < 0L ? 0L : now - keg.lastClock;
      keg.lastClock = now;
      keg.settle();
      if (passed > 0L) {
         double before = keg.brew.progress();
         boolean finished = keg.brew.advance(KegClock.units(server, passed), BnCConfiguration.kegHeatReads(), keg);
         keg.batchRecipe = null;
         if (finished) {
            keg.inventoryChanged();
         } else if (keg.brew.progress() != before) {
            keg.setChanged();
         }
      }
      if (heartbeat && (keg.brew.progress() > 0.0 || keg.hasInput())) {
         keg.setChanged(); // saves the clock of a paused keg too, or it would catch up on the pause
      }
   }

   /** Moves fluids between the tank and the container slots: after a batch, and when a slot changed. */
   private void settle() {
      if (this.deferFluidExtraction) {
         this.deferFluidExtraction = false;
         List<ItemStack> out = this.extractInGui(this.inventory.getStackInSlot(4), this.inventory.getSlotLimit(5));
         if (!out.isEmpty()) {
            this.inventory.insertItem(5, out.get(0), false);
         }
      }

      if (this.checkFluidSlot) {
         this.checkFluidSlot = false;
         while (this.fillOneFromFluidSlot()) {
         }
      }
   }

   /**
    * Port (creative-brewing #5): the time of the batch that can ferment now, or 0. A keg that can't (missing or other
    * ingredients, wrong temperature, no room for the leftovers) pauses and keeps its progress; only another recipe starts
    * it over (getMatchingRecipe). A changed recipe time keeps the share done, so kegs from older versions finish in step.
    */
   @Override
   public int batch() {
      this.settle();
      KegFermentingRecipe recipe = this.hasInput() ? this.getMatchingRecipe(this.recipeWrapper).orElse(null) : null;
      if (recipe == null || !this.canFerment(recipe, this)) {
         this.batchRecipe = null;
         this.brewHeat = Double.NaN; // paused: follow the heat around the keg until it goes on
         return 0;
      }
      this.batchRecipe = recipe;
      this.brew.rescale(this.fermentTimeTotal, recipe.getFermentTime());
      this.fermentTimeTotal = recipe.getFermentTime();
      return Math.max(1, this.fermentTimeTotal);
   }

   @Override
   public double readHeat(int checkpoint) {
      this.readBrewHeat();
      return Double.isNaN(this.packHeat) ? 1.0 : this.brewSpeed;
   }

   public Optional<KegFermentingRecipe> getRecipeWithoutTemperature() {
      if (!this.hasInput()) {
         return Optional.empty();
      } else {
         Optional<KegFermentingRecipe> recipe = this.getMatchingRecipe(this.recipeWrapper);
         if (recipe.isEmpty()) {
            return Optional.empty();
         } else {
            if (recipe.get().getFluidIngredient().isEmpty()) {
               if (!this.fluidTank.isEmpty()) {
                  return Optional.empty();
               }
            } else {
               if (!recipe.get().getFluidIngredient().get().ingredient().matches(this.fluidTank.getAbstractedFluid())) {
                  return Optional.empty();
               }

               if (this.fluidTank.getAbstractedFluid().amount() % recipe.get().getFluidIngredient().get().amount() != 0L) {
                  return Optional.empty();
               }
            }

            return recipe;
         }
      }
   }

   private Optional<KegFermentingRecipe> getMatchingRecipe(KegRecipeWrapper inventoryWrapper) {
      if (this.level == null) {
         return Optional.empty();
      } else {
         if (this.checkNewRecipe) {
            Optional<KegFermentingRecipe> recipe = this.level
               .getRecipeManager()
               .getAllRecipesFor(BnCRecipeTypes.FERMENTING)
               .stream()
               .filter(a -> a.matches(inventoryWrapper, this.level))
               .findFirst();
            if (recipe.isPresent()) {
               ResourceLocation newRecipeID = recipe.get().getId();
               if (this.lastRecipeID != null && !this.lastRecipeID.equals(newRecipeID)) {
                  this.brew.reset();
               }

               this.lastRecipeID = newRecipeID;
               return recipe;
            }
         }

         this.checkNewRecipe = false;
         if (this.lastRecipeID != null) {
            Optional<KegFermentingRecipe> recipe = this.level
               .getRecipeManager()
               .getRecipeFor(BnCRecipeTypes.FERMENTING, inventoryWrapper, this.level, this.lastRecipeID)
               .map(com.mojang.datafixers.util.Pair::getSecond);
            if (recipe.isPresent() && recipe.get().matches(inventoryWrapper, this.level)) {
               return recipe;
            }
         }

         return Optional.empty();
      }
   }

   private boolean hasInput() {
      for (int i = 0; i < 5; i++) {
         if (!this.inventory.getStackInSlot(i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   /** The batch is done: the result, the leftovers and one of each ingredient. */
   @Override
   public void finish() {
      KegFermentingRecipe recipe = this.batchRecipe;
      KegBlockEntity keg = this;
      if (this.level == null || recipe == null) {
         return;
      }
      if (recipe.getResult().left().isPresent()) {
         this.deferFluidExtraction = true;
         keg.fluidTank.setAbstractedFluid(recipe.getResult().left().get());
         if (!keg.level.isClientSide()) {
            Vec3 center = Vec3.atCenterOf(keg.getBlockPos());
            keg.level.playSound(null, center.x(), center.y(), center.z(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6F, 0.8F);
         }
      }

      if (recipe.getResult().right().isPresent()) {
         if (recipe.getFluidIngredient().isPresent()) {
            keg.fluidTank.drain(recipe.getFluidIngredient().get().amount(), recipe.getUnit(), false);
         }

         keg.inventory.insertItem(5, recipe.getResult().right().get().copy(), false);
      }

      for (int i = 0; i < 4; i++) {
         ItemStack slotStack = this.inventory.getStackInSlot(i);
         ItemStack remainder = BnCItemUtils.getIngredientRemainder(slotStack);
         if (!remainder.isEmpty()) {
            this.ejectIngredientRemainder(remainder);
         }

         this.inventory.extractItem(i, 1, false);
      }

      this.setRecipeUsed(recipe);
   }

   public List<ItemStack> extractInGui(ItemStack slotIn, int maxTakeAmount) {
      return this.fluidExtract(slotIn, maxTakeAmount, true, false);
   }

   public List<ItemStack> extractInWorld(ItemStack slotIn, int maxTakeAmount, boolean isCreative) {
      return this.fluidExtract(slotIn, maxTakeAmount, false, isCreative);
   }

   private List<ItemStack> fluidExtract(ItemStack slotIn, int maxTakeAmount, boolean inGui, boolean isCreative) {
      if (!slotIn.isEmpty()
         && !this.deferFluidExtraction
         && this.inventory.getStackInSlot(5).getCount() < Math.min(this.inventory.getSlotLimit(5), this.inventory.getStackInSlot(5).getMaxStackSize())) {
         Optional<KegPouringRecipe> recipe = this.getPouringRecipe(slotIn);
         boolean changed = false;
         List<ItemStack> outputs = new ArrayList<>();
         this.currentlyOperating = true;
         if (recipe.isPresent() && (this.fluidTank.isEmpty() || this.fluidTank.getAbstractedFluid().fluid() == recipe.get().getRawFluid().fluid())) {
            ItemStack resultItem = recipe.get().assemble(this.recipeWrapper);
            if (!BnCItemUtils.isSameItem(slotIn, recipe.get().getContainer(resultItem))
               || recipe.get().getRawFluid().amount() > this.fluidTank.getAbstractedFluid().amount()
               || inGui && !this.inventory.getStackInSlot(5).isEmpty() && !ItemStack.isSameItemSameTags(resultItem, this.inventory.getStackInSlot(5))) {
               if (recipe.filter(KegPouringRecipe::canFill).isPresent()
                  && (
                     recipe.get().isStrict() && ItemStack.isSameItemSameTags(resultItem, slotIn)
                        || !recipe.get().isStrict() && BnCItemUtils.isSameItem(slotIn, resultItem)
                  )
                  && (
                     this.fluidTank.isEmpty()
                        || this.fluidTank.getAbstractedFluid().matches(recipe.get().getFluid(slotIn))
                           && this.fluidTank.getAbstractedFluid().amount() < this.fluidTank.getFluidCapacity()
                  )
                  && (
                     !inGui
                        || this.inventory.getStackInSlot(5).isEmpty()
                        || ItemStack.isSameItemSameTags(recipe.get().getContainer(slotIn), this.inventory.getStackInSlot(5))
                  )) {
                  // Port fix: upstream clamps to capacity / per-item amount, so a part-full keg could overfill (the
                  // extra fluid was voided by the tank). Clamp to the space that's left instead.
                  long space = this.fluidTank.getFluidCapacity() - this.fluidTank.getAbstractedFluid().amount();
                  int containerAmount = (int)Mth.clamp(
                     Math.min((long)Math.min(slotIn.getCount(), recipe.get().getContainer(slotIn).getMaxStackSize()), space / recipe.get().getLoaderAmount()),
                     1L,
                     (long)maxTakeAmount
                  );
                  if (space >= recipe.get().getLoaderAmount()) {
                     this.fluidTank
                        .fill(
                           new AbstractedFluidStack(
                              recipe.get().getFluid(slotIn).fluid(),
                              recipe.get().getRawFluid().amount() * (long)containerAmount,
                              recipe.get().getFluid(slotIn).tag(),
                              recipe.get().getUnit(),
                              null
                           ),
                           false
                        );
                     if (!isCreative) {
                        ItemStack recipeItem = recipe.get().getContainer(slotIn);
                        int overflow = containerAmount;

                        while (overflow > 0 && !slotIn.isEmpty()) {
                           ItemStack newResult = BnCItemUtils.copyWithCount(recipeItem, Math.min(Math.min(slotIn.getCount(), maxTakeAmount), overflow));
                           outputs.add(newResult);
                           overflow -= newResult.getCount();
                           slotIn.shrink(newResult.getCount());
                        }

                        if (!slotIn.isEmpty()) {
                           outputs.add(slotIn);
                        }
                     } else {
                        outputs.add(slotIn);
                     }

                     changed = true;
                  }
               }
            } else {
               int containerAmount = (int)Mth.clamp(
                  (long)Math.min(Math.min(slotIn.getCount(), resultItem.getMaxStackSize()), maxTakeAmount),
                  1L,
                  this.fluidTank.getAbstractedFluid().amount() / recipe.get().getLoaderAmount()
               );
               this.fluidTank.drain(recipe.get().getRawFluid().amount() * (long)containerAmount, recipe.get().getUnit(), false);
               if (!isCreative) {
                  long overflow = containerAmount;

                  while (overflow > 0L && (!inGui || outputs.isEmpty()) && !slotIn.isEmpty()) {
                     ItemStack newResult = BnCItemUtils.copyWithCount(resultItem, (int)Math.min((long)Math.min(slotIn.getCount(), maxTakeAmount), overflow));
                     outputs.add(newResult);
                     overflow -= newResult.getCount();
                     slotIn.shrink(newResult.getCount());
                  }

                  if (!slotIn.isEmpty()) {
                     outputs.add(slotIn);
                  }
               } else {
                  outputs.add(slotIn);
               }

               changed = true;
            }

            if (changed) {
               this.inventoryChanged();
            }
         }

         if (outputs.isEmpty() && recipe.isEmpty()) {
            outputs.addAll(this.fluidExtractFromContainer(slotIn, maxTakeAmount, inGui, isCreative));
         }

         this.currentlyOperating = false;
         return outputs;
      } else {
         return List.of();
      }
   }

   /**
    * Fluid containers without a pouring recipe (Create's honey bucket, other modded tanks): pour them into the keg, or
    * fill them from it. Port: upstream's version leans on 1.21 transfer-API return values (it could not start an empty
    * keg from such a container); this is the same idea written against Forge's IFluidHandlerItem, one item at a time.
    * As upstream, only fluids that some pouring recipe knows can go in.
    */
   private List<ItemStack> fluidExtractFromContainer(ItemStack slotIn, int maxTakeAmount, boolean inGui, boolean isCreative) {
      List<ItemStack> outputs = new ArrayList<>();
      ItemStack single = BnCItemUtils.copyWithCount(slotIn, 1);
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(single);
      if (item == null || slotIn.isEmpty() || maxTakeAmount < 1) {
         return outputs;
      }

      AbstractedFluidStack tankFluid = this.fluidTank.getAbstractedFluid();
      AbstractedFluidStack itemFluid = item.getAbstractedFluid();
      boolean outputFree = !inGui || this.inventory.getStackInSlot(5).isEmpty();
      if (!itemFluid.isEmpty() && (tankFluid.isEmpty() || tankFluid.matches(itemFluid))) {
         AbstractedFluidStack known = tankFluid.isEmpty() ? itemFluid : tankFluid;
         boolean pourable = this.level != null
            && this.level.getRecipeManager().getAllRecipesFor(BnCRecipeTypes.KEG_POURING).stream().anyMatch(r -> r.getFluid(slotIn).matches(known));
         long space = this.fluidTank.getFluidCapacity() - tankFluid.amount();
         if (pourable && space > 0L) {
            AbstractedFluidStack drained = item.drain(space, FluidUnit.getLoaderUnit(), true);
            long accepted = this.fluidTank.fillAmount(drained, true);
            if (accepted > 0L) {
               AbstractedFluidStack moved = item.drain(accepted, FluidUnit.getLoaderUnit(), false);
               this.fluidTank.fillAmount(moved, false);
               ItemStack emptied = item.getContainer();
               if (outputFree || ItemStack.isSameItemSameTags(emptied, this.inventory.getStackInSlot(5))) {
                  if (!isCreative) {
                     slotIn.shrink(1);
                     outputs.add(emptied);
                  }
                  if (!slotIn.isEmpty() || isCreative) {
                     outputs.add(slotIn);
                  }
                  this.inventoryChanged();
               }
            }
         }
      } else if (!tankFluid.isEmpty() && item.isFluidValid(tankFluid)) {
         AbstractedFluidStack offered = this.fluidTank.drain(item.getFluidCapacity(), FluidUnit.getLoaderUnit(), true);
         long accepted = item.fillAmount(offered, true);
         if (accepted > 0L && (outputFree || this.inventory.getStackInSlot(5).is(single.getItem()))) {
            AbstractedFluidStack moved = this.fluidTank.drain(accepted, FluidUnit.getLoaderUnit(), false);
            item.fillAmount(moved, false);
            if (!isCreative) {
               slotIn.shrink(1);
               outputs.add(item.getContainer());
            }
            if (!slotIn.isEmpty() || isCreative) {
               outputs.add(slotIn);
            }
            this.inventoryChanged();
         }
      }

      return outputs;
   }

   /**
    * Port (alcohol.md 8.4): empties one item from the fluid slot (6) into the tank and puts the empty container in slot 7.
    * Filling pouring recipes come first (a beer pours back, a water bottle pours water), then any Forge fluid container
    * holding a fluid the keg uses. Nothing moves unless the tank takes it and slot 7 has room for the container.
    */
   private boolean fillOneFromFluidSlot() {
      ItemStack in = this.inventory.getStackInSlot(FLUID_IN_SLOT);
      if (in.isEmpty() || this.level == null) {
         return false;
      }

      AbstractedFluidStack tank = this.fluidTank.getAbstractedFluid();
      long space = this.fluidTank.getFluidCapacity() - tank.amount();
      Optional<KegPouringRecipe> recipe = this.getFillingRecipe(in);
      if (recipe.isPresent()) {
         AbstractedFluidStack fluid = recipe.get().getFluid(in);
         ItemStack container = BnCItemUtils.copyWithCount(recipe.get().getContainer(in), 1);
         if (!tank.isEmpty() && !tank.matches(fluid) || space < recipe.get().getLoaderAmount() || !this.fluidOutAccepts(container)) {
            return false;
         }
         this.fluidTank.fill(new AbstractedFluidStack(fluid.fluid(), recipe.get().getRawFluid().amount(), fluid.tag(), recipe.get().getUnit(), null), false);
         this.inventory.extractItem(FLUID_IN_SLOT, 1, false);
         this.inventory.insertItem(FLUID_OUT_SLOT, container, false);
         return true;
      }

      ItemStack single = BnCItemUtils.copyWithCount(in, 1);
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(single);
      if (item == null || item.isEmpty() || space <= 0L) {
         return false;
      }
      AbstractedFluidStack itemFluid = item.getAbstractedFluid();
      if (!tank.isEmpty() && !tank.matches(itemFluid) || !this.isKegFluid(itemFluid)) {
         return false;
      }
      long accepted = this.fluidTank.fillAmount(item.drain(space, FluidUnit.getLoaderUnit(), true), true);
      if (accepted <= 0L) {
         return false;
      }
      // `single` is a copy, so draining it commits nothing until the container is known to fit in slot 7.
      AbstractedFluidStack moved = item.drain(accepted, FluidUnit.getLoaderUnit(), false);
      ItemStack emptied = item.getContainer();
      if (!this.fluidOutAccepts(emptied)) {
         return false;
      }
      this.fluidTank.fillAmount(moved, false);
      this.inventory.extractItem(FLUID_IN_SLOT, 1, false);
      this.inventory.insertItem(FLUID_OUT_SLOT, emptied, false);
      return true;
   }

   private boolean fluidOutAccepts(ItemStack container) {
      return container.isEmpty() || this.inventory.insertItem(FLUID_OUT_SLOT, container, true).isEmpty();
   }

   // ---------------------------------------------------------------- JEI transfer steps (alcohol.md 10, KegTransfer)

   /** The fluid one of this item pours into the keg (amount in loader units), or EMPTY: filling recipes, then Forge containers. */
   public AbstractedFluidStack sourceFluid(ItemStack stack) {
      ItemStack one = BnCItemUtils.copyWithCount(stack, 1);
      Optional<KegPouringRecipe> recipe = this.getFillingRecipe(one);
      if (recipe.isPresent()) {
         AbstractedFluidStack fluid = recipe.get().getFluid(one);
         return new AbstractedFluidStack(fluid.fluid(), recipe.get().getLoaderAmount(), fluid.tag());
      }
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(one);
      if (item == null || item.isEmpty() || !this.isKegFluid(item.getAbstractedFluid())) {
         return AbstractedFluidStack.EMPTY;
      }
      return item.getAbstractedFluid();
   }

   /**
    * Pours one of this item into `tank` (the keg's or a scratch copy); returns the container left over (EMPTY when the
    * item is used up), or null when it can't. Same rules as the fluid slot (fillOneFromFluidSlot), minus slot 7.
    */
   @Nullable
   public ItemStack pourInto(AbstractedFluidTank tank, ItemStack stack) {
      ItemStack one = BnCItemUtils.copyWithCount(stack, 1);
      AbstractedFluidStack held = tank.getAbstractedFluid();
      long space = tank.getFluidCapacity() - held.amount();
      Optional<KegPouringRecipe> recipe = this.getFillingRecipe(one);
      if (recipe.isPresent()) {
         AbstractedFluidStack fluid = recipe.get().getFluid(one);
         if (!held.isEmpty() && !held.matches(fluid) || space < recipe.get().getLoaderAmount()) {
            return null;
         }
         tank.fill(new AbstractedFluidStack(fluid.fluid(), recipe.get().getRawFluid().amount(), fluid.tag(), recipe.get().getUnit(), null), false);
         return BnCItemUtils.copyWithCount(recipe.get().getContainer(one), 1);
      }
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(one);
      if (item == null || item.isEmpty() || space <= 0L) {
         return null;
      }
      AbstractedFluidStack itemFluid = item.getAbstractedFluid();
      if (!held.isEmpty() && !held.matches(itemFluid) || !this.isKegFluid(itemFluid)) {
         return null;
      }
      long accepted = tank.fillAmount(item.drain(space, FluidUnit.getLoaderUnit(), true), true);
      if (accepted <= 0L) {
         return null;
      }
      tank.fillAmount(item.drain(accepted, FluidUnit.getLoaderUnit(), false), false);
      return item.getContainer();
   }

   /**
    * Fills one of this empty container from `tank`; returns the filled item, or null. Pouring recipes first (the drink is
    * built from the keg's own fluid, so call this only while `tank` still holds the keg's fluid), then Forge containers.
    */
   @Nullable
   public ItemStack fillFrom(AbstractedFluidTank tank, ItemStack stack) {
      ItemStack one = BnCItemUtils.copyWithCount(stack, 1);
      AbstractedFluidStack held = tank.getAbstractedFluid();
      if (held.isEmpty() || this.level == null) {
         return null;
      }
      Optional<KegPouringRecipe> recipe = this.level
         .getRecipeManager()
         .getAllRecipesFor(BnCRecipeTypes.KEG_POURING)
         .stream()
         .sorted(Comparator.comparingInt(value -> value.isStrict() ? 0 : 1))
         .filter(r -> (r.isStrict() ? ItemStack.isSameItemSameTags(r.getContainer(), one) : r.getContainer().getItem() == one.getItem())
            && r.getRawFluid().fluid() == held.fluid())
         .findFirst();
      if (recipe.isPresent()) {
         if (held.amount() < recipe.get().getLoaderAmount()) {
            return null;
         }
         ItemStack result = recipe.get().assemble(this.recipeWrapper);
         tank.drain(recipe.get().getRawFluid().amount(), recipe.get().getUnit(), false);
         return result;
      }
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(one);
      if (item == null || !item.isFluidValid(held)) {
         return null;
      }
      long accepted = item.fillAmount(tank.drain(item.getFluidCapacity(), FluidUnit.getLoaderUnit(), true), true);
      if (accepted <= 0L) {
         return null;
      }
      item.fillAmount(tank.drain(accepted, FluidUnit.getLoaderUnit(), false), false);
      return item.getContainer();
   }

   /** A pouring recipe that fills the keg from this item (the item is the recipe's filled result). */
   private Optional<KegPouringRecipe> getFillingRecipe(ItemStack stack) {
      return this.level == null
         ? Optional.empty()
         : this.level
            .getRecipeManager()
            .getAllRecipesFor(BnCRecipeTypes.KEG_POURING)
            .stream()
            .sorted(Comparator.comparingInt(value -> value.isStrict() ? 0 : 1))
            .filter(r -> r.canFill() && (r.isStrict() ? ItemStack.isSameItemSameTags(r.getOutput(), stack) : r.getOutput().getItem() == stack.getItem()))
            .findFirst();
   }

   /**
    * Port (alcohol.md 8.4): what the fluid slot takes, and what the container slot (4) and side hoppers send there
    * instead: an item that pours a fluid into the keg. Empty containers go to slot 4 to pour drinks out.
    */
   public boolean isFluidSource(ItemStack stack) {
      if (stack.isEmpty() || this.level == null) {
         return false;
      }
      if (this.getFillingRecipe(stack).isPresent()) {
         return true;
      }
      AbstractedFluidTank item = BrewinAndChewin.getHelper().getFluidContainerFromItem(BnCItemUtils.copyWithCount(stack, 1));
      return item != null && !item.isEmpty() && this.isKegFluid(item.getAbstractedFluid());
   }

   /** Port (alcohol.md 8.7): a fluid some pouring recipe pours or some fermenting recipe uses as its base. */
   public boolean isKegFluid(AbstractedFluidStack stack) {
      if (stack.isEmpty() || this.level == null) {
         return false;
      }
      return this.level.getRecipeManager().getAllRecipesFor(BnCRecipeTypes.KEG_POURING).stream().anyMatch(r -> r.getRawFluid().fluid().isSame(stack.fluid()))
         || this.level
            .getRecipeManager()
            .getAllRecipesFor(BnCRecipeTypes.FERMENTING)
            .stream()
            .anyMatch(r -> r.getFluidIngredient().map(i -> i.ingredient().matches(stack)).orElse(false));
   }

   /** Port (wthit_lines.md 2.8): ticks the current batch has fermented, for the WTHIT keg line. */
   public int getFermentTime() {
      return (int)this.brew.progress();
   }

   /**
    * Port (alcohol.md 8.7): fermenting, about to (the last recipe still matches and can run) or paused mid-batch at the
    * wrong temperature, so pipes leave the base fluid alone. No recipe lookup by ingredients here, so calling it changes
    * nothing.
    */
   public boolean isFermenting() {
      if (this.level == null || this.lastRecipeID == null || !this.hasInput()) {
         return false;
      }
      return this.level
         .getRecipeManager()
         .byKey(this.lastRecipeID)
         .filter(r -> r instanceof KegFermentingRecipe fermenting && fermenting.matches(this.recipeWrapper, this.level)
            && (this.brew.progress() > 0.0 || this.canFerment(fermenting, this)))
         .isPresent();
   }

   public Optional<KegPouringRecipe> getPouringRecipe(ItemStack slot) {
      return this.level == null
         ? Optional.empty()
         : this.level
            .getRecipeManager()
            .getAllRecipesFor(BnCRecipeTypes.KEG_POURING)
            .stream()
            .sorted(Comparator.comparingInt(value -> value.isStrict() ? 0 : 1))
            .filter(
               r -> {
                  boolean containerCheck = false;
                  boolean resultCheck = false;
                  boolean fluidCheck = false;
                  if (r.isStrict() && ItemStack.isSameItemSameTags(r.getContainer(), slot) || !r.isStrict() && r.getContainer().getItem() == slot.getItem()) {
                     containerCheck = true;
                  }

                  if (!containerCheck
                     && r.canFill()
                     && (
                        r.isStrict() && ItemStack.isSameItemSameTags(r.assemble(this.recipeWrapper), slot)
                           || !r.isStrict() && r.assemble(this.recipeWrapper).getItem() == slot.getItem()
                     )) {
                     resultCheck = true;
                  }

                  if (this.recipeWrapper.getFluid().isEmpty()
                     || containerCheck && r.getRawFluid().fluid() == this.recipeWrapper.getFluid().fluid()
                     || r.getFluid(slot).matches(this.recipeWrapper.getFluid())) {
                     fluidCheck = true;
                  }

                  return (containerCheck || resultCheck) && fluidCheck;
               }
            )
            .findFirst();
   }

   /**
    * Counts heat and freeze sources in the 5x5x5 area around the keg, plus the biome and dimension. Port: one plain
    * loop over the port's own heat tag (FD's heat_sources plus the pack's extras), not upstream's streams, and the
    * Blaze Burner rule (alcohol.md 2.6/2.7) built in. BnCHeatSources.environmentTemperature is the same count for
    * other blocks (Vinery's cold storage); keep the two in step. The shape matters: Create Central Kitchen 1.3.11.c ships a required mixin into this method (written for 2.0) with
    * defaultRequire 1, so it needs a direct Level.getBlockState call and a second BlockState.is(TagKey) call with a
    * second BlockState local in scope, or the game crashes at boot. Here both its injectors land harmlessly: the first
    * swaps idle burners for air (as withoutIdleBurner does), the second only touches the freeze-source check. The pack's
    * heat scale (plan_cold_sweat.md 2.11) is read in updatePackHeat, called after the count with no new locals here.
    */
   public void updateTemperature() {
      int heat = 0;
      int cold = 0;

      for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.offset(-RANGE, -RANGE, -RANGE), this.worldPosition.offset(RANGE, RANGE, RANGE))) {
         BlockState state = this.level.getBlockState(pos);
         BlockState source = BnCHeatSources.withoutIdleBurner(state);
         if (source.is(BnCTags.Blocks.HEAT_SOURCES) && BnCHeatSources.isActive(source)) {
            heat++;
         }

         if (source.is(BnCTags.Blocks.FREEZE_SOURCES) && BnCHeatSources.isActive(source)) {
            cold++;
         }
      }

      if (BnCConfiguration.COMMON_CONFIG.get().keg().biomeTemp()) {
         Holder<Biome> biome = this.level.getBiome(this.worldPosition);
         if (biome.isBound()) {
            float biomeTemperature = biome.value().getBaseTemperature();
            if (biomeTemperature <= 0.0F) {
               cold++;
            } else if (biomeTemperature == 2.0F) {
               heat++;
            }
         }
      }

      int temp = heat - cold;
      if (BnCConfiguration.COMMON_CONFIG.get().keg().dimTemp() && this.level.dimensionType().ultraWarm()) {
         temp += 2;
      }

      this.updatePackHeat();
      if (!this.initialisedTemperature || temp != this.kegTemperature) {
         this.kegTemperature = temp;
         this.initialisedTemperature = true;
         this.inventoryChanged();
      }
   }

   /**
    * Port addition (plan_cold_sweat.md 2.11): reads the pack's heat scale at the keg (BnCPackHeat, Creative Atmosphere by
    * reflection). Kept out of updateTemperature so that method's calls stay as Create Central Kitchen's mixin needs
    * them; it only calls this. Syncs to clients when the shown value (whole number) or the step changes.
    */
   private void updatePackHeat() {
      double heat = BnCPackHeat.at(this.level, this.worldPosition);
      boolean changed = Double.isNaN(heat) != Double.isNaN(this.packHeat)
         || !Double.isNaN(heat) && (Math.round(heat) != Math.round(this.packHeat) || BnCPackHeat.kegStep(heat) != this.packStep);
      this.setPackHeat(heat);
      if (this.brew.progress() <= 0.0) {
         this.readBrewHeat();
      }
      if (changed) {
         this.inventoryChanged();
      }
   }

   private void setPackHeat(double heat) {
      this.packHeat = heat;
      this.packStep = Double.isNaN(heat) ? 3 : BnCPackHeat.kegStep(heat);
      this.packSpeed = Double.isNaN(heat) ? 1.0 : BnCPackHeat.kegSpeed(heat);
   }

   /** Takes the live pack heat as the brew's heat (CS-73): before a ferment and at its checkpoints (KegBrew). */
   private void readBrewHeat() {
      this.brewHeat = this.packHeat;
      this.brewStep = this.packStep;
      this.brewSpeed = this.packSpeed;
   }

   /** The pack's heat at the keg (0 to 100), or NaN when the keg uses its own heat count. */
   public double getPackHeat() {
      return this.packHeat;
   }

   /** The fermenting speed multiplier the brew runs on (1 on the old count; the last read, CS-73). */
   public double getPackSpeed() {
      if (Double.isNaN(this.packHeat)) {
         return 1.0;
      }
      return Double.isNaN(this.brewHeat) ? this.packSpeed : this.brewSpeed;
   }

   /** The keg's step, 1 cold to 5 hot: from the pack's heat scale when present, else the heat-tag count. */
   public int getTemperature() {
      if (!Double.isNaN(this.packHeat)) {
         return Double.isNaN(this.brewHeat) ? this.packStep : this.brewStep;
      }
      BnCConfiguration.Common.Keg keg = BnCConfiguration.COMMON_CONFIG.get().keg();
      if (this.kegTemperature <= -keg.cold()) {
         return 1;
      } else if (this.kegTemperature <= -keg.chilly()) {
         return 2;
      } else if (this.kegTemperature < keg.warm()) {
         return 3;
      } else {
         return this.kegTemperature < keg.hot() ? 4 : 5;
      }
   }

   /** Whether one batch's ingredient leftovers fit the leftover slots (always, unless the keg should wait for room). */
   private boolean remaindersFit() {
      BnCConfiguration.Common.Keg config = BnCConfiguration.COMMON_CONFIG.get().keg();
      if (!config.remainderBuffer() || !config.stallWhenFull()) {
         return true;
      }
      ItemStack[] slots = this.remainderSlots();
      for (int i = 0; i < 4; i++) {
         ItemStack remainder = BnCItemUtils.getIngredientRemainder(this.inventory.getStackInSlot(i));
         if (!remainder.isEmpty() && !storeRemainder(slots, remainder).isEmpty()) {
            return false;
         }
      }
      return true;
   }

   /** Copies of the leftover slots, in fill order: REMAINDER_SLOT, then FLUID_OUT_SLOT. */
   private ItemStack[] remainderSlots() {
      return new ItemStack[]{this.inventory.getStackInSlot(REMAINDER_SLOT).copy(), this.inventory.getStackInSlot(FLUID_OUT_SLOT).copy()};
   }

   /**
    * Moves {@code remainder} into {@code slots} (see remainderSlots): onto a matching stack first, then into an empty
    * slot, REMAINDER_SLOT before FLUID_OUT_SLOT so the fluid slot's empties keep their room. Returns what didn't fit.
    */
   private ItemStack storeRemainder(ItemStack[] slots, ItemStack remainder) {
      ItemStack rest = remainder.copy();
      int[] slotIds = {REMAINDER_SLOT, FLUID_OUT_SLOT};
      for (boolean empty : new boolean[]{false, true}) {
         for (int i = 0; i < slots.length && !rest.isEmpty(); i++) {
            if (slots[i].isEmpty() != empty) {
               continue;
            }
            int limit = Math.min(this.inventory.getSlotLimit(slotIds[i]), rest.getMaxStackSize());
            if (empty) {
               int moved = Math.min(limit, rest.getCount());
               slots[i] = BnCItemUtils.copyWithCount(rest, moved);
               rest.shrink(moved);
            } else if (ItemStack.isSameItemSameTags(slots[i], rest)) {
               int moved = Math.min(limit - slots[i].getCount(), rest.getCount());
               if (moved > 0) {
                  slots[i].grow(moved);
                  rest.shrink(moved);
               }
            }
         }
      }
      return rest;
   }

   protected void ejectIngredientRemainder(ItemStack remainderStack) {
      if (BnCConfiguration.COMMON_CONFIG.get().keg().remainderBuffer()) {
         ItemStack[] slots = this.remainderSlots();
         remainderStack = this.storeRemainder(slots, remainderStack);
         int[] slotIds = {REMAINDER_SLOT, FLUID_OUT_SLOT};
         for (int i = 0; i < slots.length; i++) {
            if (!ItemStack.matches(slots[i], this.inventory.getStackInSlot(slotIds[i]))) {
               this.inventory.setStackInSlot(slotIds[i], slots[i]);
            }
         }
         if (remainderStack.isEmpty()) {
            return;
         }
      }
      Direction direction = this.getBlockState().getValue(KegBlock.FACING).getCounterClockWise();
      double x = (double)this.worldPosition.getX() + 0.5 + (double)direction.getStepX() * 0.25;
      double y = (double)this.worldPosition.getY() + 0.7;
      double z = (double)this.worldPosition.getZ() + 0.5 + (double)direction.getStepZ() * 0.25;
      ItemUtils.spawnItemEntity(
         this.level, remainderStack, x, y, z, (double)((float)direction.getStepX() * 0.08F), 0.25, (double)((float)direction.getStepZ() * 0.08F)
      );
   }

   @Override
   public void setRecipeUsed(@Nullable Recipe<?> recipe) {
      if (recipe != null) {
         ResourceLocation recipeID = recipe.getId();
         this.usedRecipeTracker.addTo(recipeID, 1);
      }
   }

   @Nullable
   @Override
   public Recipe<?> getRecipeUsed() {
      return null;
   }

   /**
    * Pops the experience of the drinks since the last take, at the player, when a drink is taken. No recipe is unlocked
    * (design rule DR-C14, plan_rules_fixes.md 12e): RecipeHolder's own awardUsedRecipes stays a no-op, since
    * getRecipeUsed is null.
    */
   public void popExperience(Player player) {
      this.popUsedExperience(player.level, player.position());
      this.usedRecipeTracker.clear();
   }

   /** Pops the experience of the drinks since the last take at {@code pos} (also when the keg breaks). */
   public void popUsedExperience(Level level, Vec3 pos) {
      for (Entry<ResourceLocation> entry : this.usedRecipeTracker.object2IntEntrySet()) {
         level.getRecipeManager().byKey(entry.getKey()).ifPresent(recipe -> {
            if (recipe instanceof KegFermentingRecipe fermenting && level instanceof ServerLevel serverLevel) {
               splitAndSpawnExperience(serverLevel, pos, entry.getIntValue(), fermenting.getExperience());
            }
         });
      }
   }

   private static void splitAndSpawnExperience(ServerLevel level, Vec3 pos, int craftedAmount, float experience) {
      int expTotal = Mth.floor((float)craftedAmount * experience);
      float expFraction = Mth.frac((float)craftedAmount * experience);
      if (expFraction > 0.0F && Math.random() < (double)expFraction) {
         expTotal++;
      }

      ExperienceOrb.award(level, pos, expTotal);
   }

   public AbstractedItemHandler getInventory() {
      return this.inventory;
   }

   public AbstractedFluidTank getFluidTank() {
      return this.fluidTank;
   }

   public NonNullList<ItemStack> getDroppableInventory() {
      NonNullList<ItemStack> drops = NonNullList.create();

      for (int i = 0; i < INVENTORY_SIZE; i++) {
         drops.add(this.inventory.getStackInSlot(i));
      }

      return drops;
   }

   @Override
   public Component getName() {
      return this.customName != null ? this.customName : BnCTextUtils.getTranslation("container.keg");
   }

   @Override
   public Component getDisplayName() {
      return this.getName();
   }

   @Nullable
   @Override
   public Component getCustomName() {
      return this.customName;
   }

   public void setCustomName(Component name) {
      this.customName = name;
   }

   @Override
   public AbstractContainerMenu createMenu(int id, Inventory player, Player entity) {
      return new KegMenu(id, player, this, this.kegData);
   }

   @Override
   public CompoundTag getUpdateTag() {
      return this.writeUpdateTag(new CompoundTag());
   }

   @NotNull
   @Override
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
      if (cap == ForgeCapabilities.ITEM_HANDLER) {
         return side == Direction.UP ? this.inputCap.cast() : this.outputCap.cast();
      }
      if (cap == ForgeCapabilities.FLUID_HANDLER) {
         return this.fluidCap.cast();
      }
      return super.getCapability(cap, side);
   }

   @Override
   public void invalidateCaps() {
      super.invalidateCaps();
      this.inputCap.invalidate();
      this.outputCap.invalidate();
      this.fluidCap.invalidate();
   }

   private AbstractedItemHandler createHandler() {
      return BrewinAndChewin.getHelper().createKegInventory(INVENTORY_SIZE, (handler, slot) -> {
         if (this.level != null && !this.level.isClientSide() && (slot == 4 || slot == 5) && !this.currentlyOperating) {
            this.deferFluidExtraction = true;
         }

         if (slot >= 0 && slot < 5) {
            this.checkNewRecipe = true;
         }

         if (slot == FLUID_IN_SLOT || slot == FLUID_OUT_SLOT) {
            this.checkFluidSlot = true;
         }

         this.inventoryChanged();
      }, this::isItemValidForSlot);
   }

   /**
    * Port (alcohol.md 8.4, TODO alcohol/brewinport #7): the ingredient slots take only what some fermenting recipe uses,
    * the container slot only what some pouring recipe pours into, and the fluid slot only filled containers. The output
    * and leftover slots are filled by the keg itself (the GUI and the sided wrapper keep players and hoppers out).
    */
   private boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (this.level == null) {
         return true;
      }
      return switch (slot) {
         case 0, 1, 2, 3 -> this.isFermentingIngredient(stack);
         case CONTAINER_SLOT -> !this.isFluidSource(stack) && this.isPouringContainer(stack);
         case FLUID_IN_SLOT -> this.isFluidSource(stack);
         default -> true;
      };
   }

   /** Whether some fermenting recipe takes this item as an ingredient. */
   public boolean isFermentingIngredient(ItemStack stack) {
      if (stack.isEmpty() || this.level == null) {
         return false;
      }
      return this.level.getRecipeManager().getAllRecipesFor(BnCRecipeTypes.FERMENTING).stream()
         .anyMatch(recipe -> recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(stack)));
   }

   /** Whether some pouring recipe pours a drink into this item (it goes in the container slot). */
   public boolean isPouringContainer(ItemStack stack) {
      if (stack.isEmpty() || this.level == null) {
         return false;
      }
      return this.level.getRecipeManager().getAllRecipesFor(BnCRecipeTypes.KEG_POURING).stream()
         .anyMatch(recipe -> recipe.getContainer().getItem() == stack.getItem());
   }

   private AbstractedFluidTank createFluidTank() {
      return BrewinAndChewin.getHelper().createKegTank(BnCConfiguration.COMMON_CONFIG.get().keg().localizedCapacity(), () -> {
         AbstractedItemHandler handler = this.inventory;
         if (this.level != null && !this.level.isClientSide() && !this.currentlyOperating && !this.deferFluidExtraction) {
            List<ItemStack> out = this.extractInGui(handler.getStackInSlot(4), handler.getSlotLimit(5));
            if (!out.isEmpty()) {
               handler.insertItem(5, out.get(0), false);
            }
         }

         this.inventoryChanged();
         this.checkNewRecipe = true;
         this.checkFluidSlot = true;
      });
   }

   @Override
   protected void inventoryChanged() {
      if (this.level == null) {
         return;
      }
      super.inventoryChanged();
   }

   private ContainerData createIntArray() {
      return new ContainerData() {
         @Override
         public int get(int index) {
            // Port: 16 bits each, so the progress goes over as a share, not in ticks
            return switch (index) {
               case 0 -> KegBrew.bar(KegBlockEntity.this.brew.progress(), KegBlockEntity.this.fermentTimeTotal);
               case 1 -> KegBrew.BAR;
               default -> 0;
            };
         }

         @Override
         public void set(int index, int value) {
            // the client's screen has its own copy
         }

         @Override
         public int getCount() {
            return 3;
         }
      };
   }
}
