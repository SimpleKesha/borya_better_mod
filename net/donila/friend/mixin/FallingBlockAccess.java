package net.donila.friend.mixin;

import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({FallingBlockEntity.class})
public interface FallingBlockAccess {
    @Accessor("block")
    @Mutable
    void mcfriend$блок(BlockState var1);
}
