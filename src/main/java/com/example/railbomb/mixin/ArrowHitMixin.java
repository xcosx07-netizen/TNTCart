package com.example.railbomb.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PersistentProjectileEntity.class)
public abstract class ArrowHitMixin {

    @Inject(method = "onBlockHit", at = @At("HEAD"))
    private void railbomb$onBlockHit(BlockHitResult hit, CallbackInfo ci) {
        PersistentProjectileEntity arrow = (PersistentProjectileEntity) (Object) this;
        if (!(arrow.getEntityWorld() instanceof ServerWorld world)) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!state.isIn(BlockTags.RAILS)) return;

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.0625;
        double z = pos.getZ() + 0.5;

        TntMinecartEntity cart = new TntMinecartEntity(EntityType.TNT_MINECART, world);
        cart.setPosition(x, y, z);
        world.spawnEntity(cart);

        world.createExplosion(cart, x, y, z, 4.0f, World.ExplosionSourceType.TNT);
        cart.discard();
        arrow.discard();
    }
}
