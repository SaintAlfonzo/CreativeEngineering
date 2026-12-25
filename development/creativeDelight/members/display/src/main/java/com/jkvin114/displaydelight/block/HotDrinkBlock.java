package com.jkvin114.displaydelight.block;

import com.mojang.math.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class HotDrinkBlock extends DrinkBlock {
   /** Near-white; upstream's smoke is black against a glass. */
   private static final DustParticleOptions STEAM = new DustParticleOptions(new Vector3f(0.92F, 0.94F, 0.96F), 0.5F);

   public HotDrinkBlock(Properties props) {
      super(props);
   }

   public void animateTick(BlockState stateIn, Level level, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, level, pos, rand);
      RandomSource random = level.random;
      if (random.nextFloat() < 0.25F) {
         // from the drink's surface: 9 px up, 4 px wide in every glass model
         double x = (double)pos.getX() + 0.5 + (random.nextDouble() * 0.2 - 0.1);
         double y = (double)pos.getY() + 0.5625;
         double z = (double)pos.getZ() + 0.5 + (random.nextDouble() * 0.2 - 0.1);
         level.addParticle(STEAM, x, y, z, 0.0, 0.25, 0.0);
      }
   }
}
