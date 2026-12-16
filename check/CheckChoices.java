package com.corne.trims;

import java.nio.file.*;
import java.util.*;
import static com.corne.trims.Choices.*;

public class CheckChoices {
    static class Pick implements StackId {
        UUID id;
        public UUID clienttrims$id(){return id;}
        public void clienttrims$id(UUID value){id=value;}
    }
    static Mark mark(int slot,int damage){return new Mark("netherite_pickaxe","identical",damage,slot);}
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static Mark packet(String json,int slot,int wear){
        var data=com.google.gson.JsonParser.parseString(json);
        return new Mark("netherite_pickaxe",Trims.signature(data),wear,slot,Trims.digest(data.toString()));
    }
    static void reconnect(Path file)throws Exception{
        Mark first=packet("{a:{x:1,y:2},b:[1,2]}",6,83);
        Mark reordered=packet("{b:[1,2],a:{y:2,x:1}}",6,83);
        check(!first.original().equals(reordered.original()) && first.signature().equals(reordered.signature()));
        check(!first.signature().equals(packet("{a:{x:1,y:2},b:[2,1]}",6,83).signature()));
        var id=UUID.randomUUID();
        Files.writeString(file,id+"=snout/amethyst_shard/netherite_pickaxe/"+first.original()+"/83/6"+System.lineSeparator());
        var c=new Choices(file);
        var pick=new Pick();
        c.reconcile(Map.of(pick,reordered));
        check(id.equals(pick.id) && c.flush());
        c=new Choices(file);
        pick=new Pick();
        c.reconcile(Map.of(pick,packet("{a:{x:1,y:2},b:[1,2]}",9,90)));
        check(id.equals(pick.id));
        c.reconcile(Map.of(pick,packet("{a:{x:1,y:2},b:[1,2]}",-1,90)));
        check(c.flush() && new Choices(file).saved.get(id).mark().slot()==9);
        c=new Choices(file);
        pick=new Pick();
        c.reconcile(Map.of(pick,packet("{a:0}",9,90)));
        check(c.style(pick.id)==null);
        c.reconcile(Map.of(pick,packet("{a:{x:1,y:2},b:[1,2],'minecraft:lore':['new']}",9,90)));
        check(id.equals(pick.id));
        check(c.save(id,null));
        c=new Choices(file);
        pick=new Pick();
        c.reconcile(Map.of(pick,first));
        check(c.style(pick.id)==null);
        UUID second=UUID.randomUUID();
        Files.writeString(file,id+"=snout/amethyst_shard/netherite_pickaxe/old1/83/6\n"+
            second+"=ward/emerald/netherite_pickaxe/old2/83/6\n");
        c=new Choices(file);
        pick=new Pick();
        c.reconcile(Map.of(pick,first));
        check(c.style(pick.id)==null && c.recoverable(first.type()).size()==2);
        check(c.recoverable("netherite_axe").isEmpty());
        System.out.println("Reordered components, old save, rejoin, cursor, delayed metadata and removal passed");
    }
    public static void main(String[] args)throws Exception{
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        for(int y=109;y<125;y++)for(int x=184;x<248;x++)check(ForgeScreen.colourAt(x,y)==-1);
        for(int i=0;i<Catalog.metals.length;i++)check(ForgeScreen.colourAt(95+i%9*18,99+i/9*18)==i);
        // No world data reload runs in this JVM. Bind the vanilla model for the fixture.
        var holder=net.minecraft.core.registries.BuiltInRegistries.ITEM.wrapAsHolder(net.minecraft.world.item.Items.NETHERITE_SPEAR);
        ((net.minecraft.core.Holder.Reference<?>)holder).bindComponents(net.minecraft.core.component.DataComponentMap.builder()
            .set(net.minecraft.core.component.DataComponents.ITEM_MODEL,net.minecraft.resources.Identifier.withDefaultNamespace("netherite_spear")).build());
        var spear=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SPEAR);
        Style existing=new Style(13,2);
        var preview=Trims.preview(spear,"netherite_spear",new Style(4,6));
        check(Trims.render(preview,existing)==preview);
        check(preview.get(net.minecraft.core.component.DataComponents.ITEM_MODEL).equals(Trims.id("ward/netherite_spear")));
        check(Trims.render(spear,existing).get(net.minecraft.core.component.DataComponents.ITEM_MODEL).equals(Trims.id("silence/netherite_spear")));
        check(Trims.render(spear,null)==spear);
        System.out.println("Spear preview, untrimmed model and Remove hitbox passed");
        for(int hit:Strike.HITS){
            check(Math.abs(Strike.angle(hit)-.19f)<.001f);
            boolean[] arcs=new boolean[4];
            Strike.sparks((x,y,size,rgb)->{
                if(x<=31 && y<56)arcs[0]=true;
                if(x>=53 && y<56)arcs[1]=true;
                if(Math.abs(x-42)<=1 && y<=42)arcs[2]=true;
            },hit,3.5f);
            Strike.sparks((x,y,size,rgb)->{if(y>=70)arcs[3]=true;},hit,15);
            check(arcs[0] && arcs[1] && arcs[2] && arcs[3]);
            for(float t=0;t<19;t+=.125f)
                Strike.sparks((x,y,size,rgb)->check(x>=10 && y>=37 && x+size<=76 && y+size<=88),hit,t);
        }
        Path file=Path.of(args[0]);
        reconnect(file);
        Files.writeString(file,"netherite_pickaxe=snout/amethyst_shard\nnetherite_axe=ward/emerald\n");
        Choices c=new Choices(file);
        Pick a=new Pick(),b=new Pick();
        var items=new LinkedHashMap<StackId,Mark>();
        items.put(a,mark(0,0));items.put(b,mark(1,0));
        c.reconcile(items);
        var purple=new Style(8,8);
        var gold=new Style(4,2);
        check(purple.equals(c.style(a.id)) && c.style(b.id)==null && !a.id.equals(b.id));
        check(c.save(b.id,gold));
        items.put(b,mark(0,0));items.put(a,mark(1,0));
        c.reconcile(items);
        check(c.flush());
        c=new Choices(file);
        a=new Pick();b=new Pick();
        c.reconcile(Map.of(a,mark(1,0),b,mark(0,0)));
        check(purple.equals(c.style(a.id)) && gold.equals(c.style(b.id)));
        c.reconcile(Map.of(a,mark(-1,0),b,mark(0,0)));
        check(!c.save(a.id,null));
        c.reconcile(Map.of(a,mark(4,9),b,mark(0,0)));
        check(c.flush());
        c=new Choices(file);
        a=new Pick();b=new Pick();
        c.reconcile(Map.of(a,mark(0,9),b,mark(4,0)));
        check(purple.equals(c.style(a.id)) && gold.equals(c.style(b.id)));
        check(c.save(a.id,null));
        c=new Choices(file);
        check(c.saved.size()==1 && gold.equals(c.style(b.id)) && c.legacy.containsKey("netherite_axe"));
        System.out.println("Per-item migration, swap, cursor, wear, reload and removal passed");
    }
}
