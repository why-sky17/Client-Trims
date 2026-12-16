package com.corne.trims;

import static com.corne.trims.Catalog.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

public final class Trims implements ClientModInitializer {
    private static Choices choices;
    private static int ticks;
    private record Fingerprint(net.minecraft.core.component.DataComponentPatch patch,String signature){}
    private static final Map<ItemStack,Fingerprint> cache=new WeakHashMap<>();
    static UUID id(ItemStack stack){return ((StackId)(Object)stack).clienttrims$id();}
    static Choices.Style style(UUID id){return choices.style(id);}
    static boolean save(UUID id,Choices.Style style){return choices.save(id,style);}

    private static void track(Map<StackId,Choices.Mark> items,ItemStack stack,int slot,
                              net.minecraft.core.RegistryAccess registries){
        String type=key(stack);
        if(type==null)return;
        var patch=stack.getComponentsPatch();
        var fp=cache.get(stack);
        if(fp==null || !fp.patch.equals(patch)){
            var stable=patch.forget(c->c==DataComponents.DAMAGE);
            var ops=registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
            String data=net.minecraft.core.component.DataComponentPatch.CODEC.encodeStart(ops,stable)
                .result().map(Object::toString).orElse(type);
            fp=new Fingerprint(patch,UUID.nameUUIDFromBytes(data.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString());
            cache.put(stack,fp);
        }
        items.put((StackId)(Object)stack,new Choices.Mark(type,fp.signature,stack.getDamageValue(),slot));
    }
    private static void scan(net.minecraft.client.player.LocalPlayer player){
        Map<StackId,Choices.Mark> items=new LinkedHashMap<>();
        var inv=player.getInventory();
        int hand=inv.getSelectedSlot();
        track(items,inv.getItem(hand),hand,player.registryAccess());
        for(int i=0;i<inv.getContainerSize();i++)if(i!=hand)
            track(items,inv.getItem(i),i,player.registryAccess());
        track(items,player.containerMenu.getCarried(),-1,player.registryAccess());
        choices.reconcile(items);
    }
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath("clienttrims",path); }
    static String key(ItemStack stack) {
        if(stack.isEmpty()) return null;
        var name = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!name.equals(stack.get(DataComponents.ITEM_MODEL)) || !name.getNamespace().equals("minecraft")) return null;
        String k = name.getPath();
        return supported.contains(k) ? k : null;
    }
    public static Identifier wings() {
        var chest=net.minecraft.client.Minecraft.getInstance().player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        var s=style(id(chest));
        return s == null ? null : id(s.path());
    }
    public static ItemStack render(ItemStack original) {
        if(choices==null || choices.saved.isEmpty()) return original;
        return render(original,style(id(original)));
    }
    static ItemStack render(ItemStack original,Choices.Style saved){
        // A preview copy carries the source UUID but already has its own model.
        if(saved==null)return original;
        String k=key(original);
        return k==null ? original : preview(original,k,saved);
    }
    static ItemStack preview(ItemStack original,String k,Choices.Style s) {
        ItemStack copy = original.copy();
        copy.set(DataComponents.ITEM_MODEL,id(patterns[s.pattern()]+"/"+k));
        copy.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(List.of(),List.of(),List.of(),List.of(colors[s.color()])));
        return copy;
    }
    public void onInitializeClient() {
        choices=new Choices(FabricLoader.getInstance().getConfigDir().resolve("clienttrims.properties"));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(mc->{
            if(choices.dirty)choices.flush();
        });
        var open=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.clienttrims.smith",InputConstants.KEY_U,KeyMapping.Category.INVENTORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc->{
            if(mc.player!=null)scan(mc.player);
            else choices.live.clear();
            if(choices.dirty && (mc.player==null || ++ticks%40==0))choices.flush();
            while(open.consumeClick()) if(mc.player!=null && mc.gui.screen()==null)
                mc.gui.setScreen(new ForgeScreen(mc.player));
        });
    }
}
