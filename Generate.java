import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import com.google.gson.*;
import java.io.*;

// Generate only original inlay masks. All base layers and display transforms are referenced by id.
class Generate {
    static Path out;
    static ZipFile game;
    static String[] patterns, metals;
    static int[] colors;
    static Path file(String name) throws Exception {
        Path f=out.resolve(name);
        Files.createDirectories(f.getParent());
        return f;
    }
    static BufferedImage silhouette(String path) throws Exception {
        try(var in=game.getInputStream(game.getEntry("assets/minecraft/textures/"+path+".png"))){
            return ImageIO.read(in);
        }
    }
    static boolean solid(BufferedImage b,int x,int y) {
        return x>=0 && y>=0 && x<b.getWidth() && y<b.getHeight() && (b.getRGB(x,y)>>>24)>128;
    }
    // Local coordinates run along a blade or down the feather, from spine to rim.
    static boolean motif(int p,int u,int v,int edge,boolean wing){
        int a=Math.abs(v), h=wing?16:12;
        int eye=Math.abs(u-h/2)+a;
        return switch(p){
            case 0 -> a==0 || (u==4 && a<=2);
            case 1 -> (u+a)%6==2 || (u==h-1 && a<=1);
            case 2 -> edge==0 && u%7<5;
            case 3 -> (u+2*a)%7==1 || (a==1 && u%5==3);
            case 4 -> (u-a)%7==2 || (u+a)%7==5;
            case 5 -> eye==3 || eye==0 || (a==0 && eye>3);
            case 6 -> (a==1 && u%6<4) || (a==0 && u%6==4);
            case 7 -> (u+(int)Math.round(1.5*Math.sin(v*1.3))+2)%6==1;
            case 8 -> (u%7==3 || u%7==4) && a!=1 || eye==2;
            case 9 -> (u-a+5)%4==0;
            case 10 -> a==0 && u<h-2 || u+a==h-3 || u-a==2;
            case 11 -> eye==2 || eye==5 || (u%8==0 && a==0);
            case 12 -> Math.max(a,Math.abs(u-h/2))==2 || u==1 || u==h-1;
            case 13 -> (edge==0 && u%5!=0) || (u+2*a)%5==0;
            case 14 -> (u+a)%8==3 || (u+a)%8==5;
            case 15 -> (a==2 && u%8<6) || (u%8==5 && a<2) || (u%8==1 && a==0);
            case 16 -> (v+12+(int)Math.round(1.6*Math.sin(u*.75)))%4==0;
            default -> v==((u/2)%3)-1 || (u%6==2 && a<2);
        };
    }
    static BufferedImage mask(BufferedImage b,int p,int rgb,boolean wing,boolean icon){
        int w=b.getWidth(),h=b.getHeight();
        var img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        int count=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            if(!solid(b,x,y)) continue;
            boolean rim=!solid(b,x-1,y)||!solid(b,x+1,y)||!solid(b,x,y-1)||!solid(b,x,y+1);
            int u=(x+h-1-y)*8/w, v=(x+y-h+1)*16/w;
            if(wing){
                if(x<34 || y<2) continue;
                u=y-2; v=x-39-(y-2)/6;
            }else if(icon){ u=(y-2)*3/2; v=Math.abs(x*2-15)/2-3; }
            if(!motif(p,u,v,rim?0:1,wing||icon)) continue;
            int shade=(x*3+y*5+p)%9;
            double m=shade==0?1.0:rim?.66:shade<4?.96:.81;
            int c=0xff000000;
            for(int shift=0;shift<=16;shift+=8)c|=((int)(((rgb>>shift)&255)*m))<<shift;
            img.setRGB(x,y,c);count++;
        }
        if(count<2) throw new IllegalStateException("Sparse mask "+p+" ("+count+")");
        return img;
    }
    static void png(String path,BufferedImage b)throws Exception{
        ImageIO.write(b,"png",file("textures/"+path+".png").toFile());
    }
    static JsonObject model(String item,int p)throws Exception{
        String path=patterns[p]+"/"+item;
        String id="clienttrims:item/"+path;
        String base="minecraft:item/"+item;
        png("item/"+path,mask(silhouette("item/"+item),p,0xffffff,false,item.startsWith("elytra")));
        String parent=item.endsWith("_in_hand")?"spear_in_hand":item.equals("mace")?"handheld_mace":
            item.startsWith("elytra")||item.endsWith("_spear")?"generated":"handheld";
        Files.writeString(file("models/item/"+path+".json"),"""
            {"parent":"minecraft:item/%s","textures":{"layer0":"%s","layer1":"%s"}}
            """.formatted(parent,base,id));
        return JsonParser.parseString("""
            {"type":"minecraft:model","model":"%s","tints":[{"type":"minecraft:constant","value":-1},{"type":"minecraft:custom_model_data","index":0,"default":16777215}]}
            """.formatted(id)).getAsJsonObject();
    }
    public static void main(String[] args)throws Exception{
        game=new ZipFile(args[0]);
        out=Path.of(args[1],"assets","clienttrims");
        // Keep the generator and runtime catalog identical.
        var catalog=Class.forName("com.corne.trims.Catalog");
        patterns=(String[])catalog.getField("patterns").get(null);
        metals=(String[])catalog.getField("metals").get(null);
        colors=(int[])catalog.getField("colors").get(null);
        var wings=silhouette("entity/equipment/wings/elytra");
        Set<?> items=(Set<?>)catalog.getField("supported").get(null);
        for(int p=0;p<patterns.length;p++){
            for(Object entry:items){
                String k=(String)entry;
                JsonObject m=model(k,p);
                if(k.endsWith("_spear")){
                    JsonObject select=JsonParser.parseString("""
                        {"type":"minecraft:select","property":"minecraft:display_context","cases":[{"when":["gui","ground","fixed","on_shelf"]}]}
                        """).getAsJsonObject();
                    select.getAsJsonArray("cases").get(0).getAsJsonObject().add("model",m);
                    select.add("fallback",model(k+"_in_hand",p));m=select;
                }else if(k.equals("elytra")){
                    JsonObject cond=JsonParser.parseString("""
                        {"type":"minecraft:condition","property":"minecraft:broken"}
                        """).getAsJsonObject();
                    cond.add("on_false",m);cond.add("on_true",model("elytra_broken",p));m=cond;
                }
                JsonObject root=new JsonObject();root.add("model",m);
                Files.writeString(file("items/"+patterns[p]+"/"+k+".json"),root.toString());
            }
            for(int c=0;c<metals.length;c++){
                String name=patterns[p]+"/"+metals[c];
                png("entity/equipment/wings/"+name,mask(wings,p,colors[c],true,false));
                Files.writeString(file("equipment/"+name+".json"),"""
                    {"layers":{"wings":[{"texture":"minecraft:elytra","use_player_texture":true},{"texture":"clienttrims:%s"}]}}
                    """.formatted(name));
            }
        }
        System.out.println("Generated "+items.size()*patterns.length+" item definitions and "+patterns.length*metals.length+" wing layers");
    }
}
