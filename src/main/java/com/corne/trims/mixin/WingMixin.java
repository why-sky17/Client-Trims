package com.corne.trims.mixin;

import com.corne.trims.Trims;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(WingsLayer.class)
abstract class WingMixin {
    @ModifyArgs(method="submit",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V"))
    private void clienttrims$wings(Args args) {
        var player=Minecraft.getInstance().player;
        if(player==null || !(args.get(3) instanceof AvatarRenderState state) || state.id!=player.getId()) return;
        ItemStack chest=args.get(4);
        var id=Trims.wings();
        if(id!=null && chest.is(Items.ELYTRA)) args.set(1, ResourceKey.create(EquipmentAssets.ROOT_ID,id));
    }
}
