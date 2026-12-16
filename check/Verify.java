import java.nio.file.*;
import java.util.zip.*;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import com.corne.trims.Catalog;
import javax.imageio.ImageIO;

class Verify {
    public static void main(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ItemModels.bootstrap();
        ItemTintSources.bootstrap();
        ConditionalItemModelProperties.bootstrap();
        SelectItemModelProperties.bootstrap();
        try(var z=new ZipFile(args[0])){
            int items=0,wings=0;
            for(var e:z.stream().filter(e->e.getName().endsWith(".json")).toList()){
                String n=e.getName();
                var obj=JsonParser.parseString(new String(z.getInputStream(e).readAllBytes()));
                if(n.contains("/items/")){
                    ClientItem.CODEC.parse(JsonOps.INSTANCE,obj).getOrThrow();
                    items++;
                } else if(n.contains("/equipment/")){
                    EquipmentClientInfo.CODEC.parse(JsonOps.INSTANCE,obj).getOrThrow();
                    wings++;
                }
            }
            if(items!=792 || wings!=198) throw new AssertionError();
            for(String item:Catalog.supported){
                var seen=new java.util.HashSet<Integer>();
                for(String p:Catalog.patterns){
                    var img=ImageIO.read(z.getInputStream(z.getEntry("assets/clienttrims/textures/item/"+p+"/"+item+".png")));
                    int hash=java.util.Arrays.hashCode(img.getRGB(0,0,16,16,null,0,16));
                    if(!seen.add(hash)) throw new AssertionError("Duplicate "+item+" "+p);
                }
            }
            System.out.println("Verified "+items+" items and "+wings+" wings");
        }
    }
}
