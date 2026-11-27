package com.irtimaled.bbor.mixin.client.world.extras;

import com.irtimaled.bbor.client.providers.BeaconProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconBlockEntity.class)
public class MixinBeaconBlockEntity {

    @Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;levels:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private static void onLevelChange(Level world, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity, CallbackInfo ci) {
        if (world.isClientSide) {
            BeaconProvider.updateOrCreateBeacon(blockEntity);
        }
    }

}
