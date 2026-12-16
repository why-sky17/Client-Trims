package com.corne.trims.mixin;

import com.corne.trims.Trims;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ItemModelResolver.class)
abstract class ItemMixin {
    @ModifyVariable(method="appendItemLayers",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private ItemStack clienttrims$visual(ItemStack stack, ItemStackRenderState state, ItemStack original,
            ItemDisplayContext context, Level level, ItemOwner owner, int seed) {
        if(owner != Minecraft.getInstance().player || owner == null) return stack;
        return Trims.render(stack);
    }
}
