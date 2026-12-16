package com.corne.trims.mixin;

import java.util.UUID;
import com.corne.trims.StackId;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class StackMixin implements StackId {
    @Unique private UUID clienttrims$identity;
    public UUID clienttrims$id(){return clienttrims$identity;}
    public void clienttrims$id(UUID id){clienttrims$identity=id;}

    @Inject(method="copy",at=@At("RETURN"))
    private void clienttrims$copy(CallbackInfoReturnable<ItemStack> result){
        if(clienttrims$identity!=null && !result.getReturnValue().isEmpty())
            ((StackId)(Object)result.getReturnValue()).clienttrims$id(clienttrims$identity);
    }
}
