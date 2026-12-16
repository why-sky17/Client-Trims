package com.corne.trims;

import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import static com.corne.trims.Catalog.*;

final class ForgeScreen extends Screen {
    private static final int W=258, H=204, INK=0xff343434;
    private final List<ItemStack> gear=new ArrayList<>();
    private final List<ItemStack> stamps=new ArrayList<>(), dyes=new ArrayList<>();
    private int selected, page, pattern, color=3, age=-1;
    private String message="";
    private List<Choices.Style> recovered=List.of();
    private int recoveryIndex;
    private ItemStack preview;
    private int left,top;
    private static final String[] HAMMER={
        "    ##       ","   #WW#      ","  #WSSG#     "," #WSSSGG#    ",
        "  #SGSGGG#   ","   ##GGSSG#  ","    #B#SSSG# ","   #BT##SG#  ",
        "  #BT#  ##   "," #BT#        ","#BT#         ","#T#          "," #           "};

    ForgeScreen(LocalPlayer player){
        super(Component.literal("Upgrade Gear"));
        var inv=player.getInventory();
        int hand=inv.getSelectedSlot();
        collect(inv.getItem(hand),hand);
        for(int i=0;i<inv.getContainerSize();i++)if(i!=hand)collect(inv.getItem(i),i);
        for(String p:patterns) stamps.add(icon(p+"_armor_trim_smithing_template"));
        for(String m:metals) dyes.add(icon(m));
        if(!gear.isEmpty()) choose(0);
    }
    private final List<String> locations=new ArrayList<>();
    private void collect(ItemStack item,int slot){
        if(Trims.key(item)==null)return;
        gear.add(item.copy());
        locations.add(slot<9?"Hotbar "+(slot+1):slot<36?"Bag "+((slot-9)/9+1)+","+((slot-9)%9+1):
            slot==40?"Offhand":"Chest");
    }
    private UUID selectedId(){return Trims.id(gear.get(selected));}
    private static ItemStack icon(String id){
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id)));
    }
    protected void init(){left=(width-W)/2;top=(height-H)/2;}
    public boolean isPauseScreen(){return false;}
    private String key(){return Trims.key(gear.get(selected));}
    private Choices.Style style(){return new Choices.Style(pattern,color);}
    private void choose(int i){
        selected=i;
        recovered=Trims.recoverable(key());
        recoveryIndex=0;
        var s=Trims.style(selectedId());
        if(s!=null){pattern=s.pattern();color=s.color();}
        refresh();
    }
    private void refresh(){
        message="";age=-1;
        if(!gear.isEmpty()) preview=Trims.preview(gear.get(selected),key(),style());
    }
    private static String label(String s){
        s=s.replace("_ingot","").replace("_shard","").replace("_brick","").replace('_',' ');
        return Character.toUpperCase(s.charAt(0))+s.substring(1);
    }
    private void sound(net.minecraft.sounds.SoundEvent sound,float pitch,float volume){
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound,pitch,volume));
    }
    public void tick(){
        if(age<0) return;
        age++;
        if(age==4 || age==10) sound(SoundEvents.ANVIL_LAND,age==4?1.55f:1.75f,.19f);
        if(age==16){
            boolean ok=Trims.save(selectedId(),style());
            message=ok?"Trim applied":"Could not save trim";
            if(ok) sound(SoundEvents.SMITHING_TABLE_USE,1f,.85f);
        }
        if(age>=36) age=-1;
    }
    private static boolean hit(int x,int y,int a,int b,int w,int h){
        return x>=a && y>=b && x<a+w && y<b+h;
    }
    static int colourAt(int x,int y){
        if(!hit(x,y,86,90,162,36))return -1;
        int cell=(y-90)/18*9+(x-86)/18;
        return cell<metals.length?cell:-1;
    }
    public boolean mouseClicked(MouseButtonEvent e,boolean twice){
        int x=(int)e.x()-left,y=(int)e.y()-top;
        if(e.button()==InputConstants.MOUSE_BUTTON_RIGHT && hit(x,y,21,151,216,36)){
            if(age>=0 && age<16)return true;
            int i=page*24+(y-151)/18*12+(x-21)/18;
            if(i>=gear.size())return true;
            if(i!=selected)choose(i);
            if(recovered.isEmpty()){message="No other saves";return true;}
            var s=recovered.get(recoveryIndex);
            pattern=s.pattern();color=s.color();
            refresh();
            message="Saved "+(recoveryIndex+1)+"/"+recovered.size();
            recoveryIndex=(recoveryIndex+1)%recovered.size();
            return true;
        }
        if(e.button()!=InputConstants.MOUSE_BUTTON_LEFT) return false;
        if(hit(x,y,235,5,16,14)){onClose();return true;}
        if(age>=0 && age<16 || gear.isEmpty())return true;
        if(hit(x,y,86,36,162,36)){
            pattern=(y-36)/18*9+(x-86)/18;
        }else if(hit(x,y,184,109,64,16)){
            age=-1;
            if(Trims.save(selectedId(),null)){
                preview=gear.get(selected);
                message="Trim removed";
                sound(SoundEvents.UI_BUTTON_CLICK.value(),.9f,.35f);
            }else message="Could not save trim";
            return true;
        }else if(colourAt(x,y)>=0){
            color=colourAt(x,y);
        }else if(hit(x,y,21,151,216,36)){
            int i=page*24+(y-151)/18*12+(x-21)/18;
            if(i<gear.size())choose(i);
            return true;
        }else if(gear.size()>24 && hit(x,y,6,151,246,36)){
            page=1-page;return true;
        }else if(hit(x,y,9,92,68,34)){
            refresh();
            age=0;message="Smithing...";return true;
        }else return super.mouseClicked(e,twice);
        refresh();
        sound(SoundEvents.UI_BUTTON_CLICK.value(),1.1f,.35f);
        return true;
    }
    private static void bevel(GuiGraphicsExtractor g,int x,int y,int w,int h,int fill,boolean raised){
        g.fill(x,y,x+w,y+h,raised?0xffffffff:0xff373737);
        g.fill(x+1,y+1,x+w,y+h,raised?0xff555555:0xffffffff);
        g.fill(x+1,y+1,x+w-1,y+h-1,fill);
    }
    private void text(GuiGraphicsExtractor g,String s,int x,int y){g.text(font,s,x,y,INK,false);}
    private void hammer(GuiGraphicsExtractor g,int x,int y,int scale,float angle){
        var pose=g.pose();
        pose.pushMatrix();pose.translate(x,y);pose.rotate(angle);pose.scale(scale,scale);
        for(int i=0;i<HAMMER.length;i++)for(int k=0;k<HAMMER[i].length();k++){
            int c=switch(HAMMER[i].charAt(k)){
                case '#'->0xff251d1d;case 'W'->0xffffffff;case 'S'->0xffc7cfce;
                case 'G'->0xff777785;case 'B'->0xffb77d42;case 'T'->0xff704127;default->0;};
            if(c!=0)g.fill(k-2,i-10,k-1,i-9,c);
        }
        pose.popMatrix();
    }
    private void slot(GuiGraphicsExtractor g,int x,int y,ItemStack item,boolean active,boolean hover){
        bevel(g,x,y,18,18,hover?0xffbababa:0xff8b8b8b,false);
        if(active){
            g.fill(x,y,x+18,y+18,0xff603e10);
            g.fill(x+1,y+1,x+17,y+17,0xffffda68);
            g.fill(x+2,y+2,x+16,y+16,0xff746849);
        }
        if(item!=null)g.item(item,x+1,y+1);
    }
    public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        super.extractRenderState(g,mx,my,delta);
        int x=mx-left,y=my-top;
        String tip=null;
        ItemStack hovered=null;
        String gearInfo=null;
        var pose=g.pose();pose.pushMatrix();pose.translate(left,top);
        g.fill(0,1,W,H-1,0xff141414);g.fill(1,0,W-1,H,0xff141414);
        bevel(g,1,1,W-2,H-2,0xffc6c6c6,true);
        bevel(g,2,2,W-4,H-4,0xffc6c6c6,true);
        hammer(g,10,16,1,0);
        text(g,"Upgrade Gear",26,8);
        text(g,"Client only",169,8);
        bevel(g,235,5,16,14,hit(x,y,235,5,16,14)?0xffffaaaa:0xffb6b6b6,true);
        text(g,"x",240,7);
        text(g,"Preview",10,24);
        bevel(g,9,36,68,53,0xff393939,false);
        float time=age<0?-1:age+delta;
        boolean striking=time>=0 && time<16;
        float impact=0;
        for(int t:Strike.HITS)if(time>=t && time<t+2)impact=1-(time-t)/2;
        if(impact>0)g.fill(10,37,76,88,((int)(impact*100)<<24)|0xffbe53);
        if(preview!=null){
            pose.pushMatrix();pose.translate(23,42+impact*2);pose.scale(2.5f,2.5f);
            g.item(striking?gear.get(selected):preview,0,0);
            pose.popMatrix();
            if(hit(x,y,9,36,68,53))hovered=gear.get(selected);
        }
        boolean hot=hit(x,y,9,92,68,34);
        bevel(g,9,92,68,34,gear.isEmpty()?0xff888888:hot?0xffadb8de:0xffaaaab0,!striking);
        hammer(g,33,116,2,0);
        if(hot && preview!=null)tip="Trim only this item ("+locations.get(selected)+")";
        for(int row=0;row<2;row++){
            var items=row==0?stamps:dyes;
            int sy=36+row*54;
            text(g,row==0?"Pattern: "+label(patterns[pattern]):"Colour: "+label(metals[color]),86,sy-12);
            for(int i=0;i<items.size();i++){
                int sx=86+i%9*18, py=sy+i/9*18;
                boolean hover=hit(x,y,sx,py,18,18);
                slot(g,sx,py,items.get(i),i==(row==0?pattern:color),hover);
                if(hover)tip=label(row==0?patterns[i]:metals[i]);
            }
        }
        g.fill(128,113,177,121,0xff444444);g.fill(129,114,176,120,0xff000000|colors[color]);
        bevel(g,184,109,64,16,hit(x,y,184,109,64,16)?0xffeeaf9b:0xffb4b4b4,true);
        text(g,"Remove",198,113);
        text(g,gear.isEmpty()?"Your gear":"Gear / "+locations.get(selected),10,138);
        if(!message.isEmpty())text(g,message,246-font.width(message),138);
        if(gear.size()>24){text(g,"<",10,165);text(g,">",242,165);}
        for(int i=0;i<24;i++){
            int sx=21+i%12*18,sy=151+i/12*18,k=page*24+i;
            ItemStack stack=k<gear.size()?gear.get(k):null;
            boolean hover=stack!=null && hit(x,y,sx,sy,18,18);
            slot(g,sx,sy,stack,stack!=null && selected==k,hover);
            if(hover){
                var saved=Trims.style(Trims.id(stack));
                hovered=stack;
                gearInfo=locations.get(k)+(saved==null?" / No trim":" / "+label(patterns[saved.pattern()])+" / "+label(metals[saved.color()]));
            }
        }
        String info=gear.isEmpty()?"Carry a tool, weapon or elytra to begin":"Select gear, then click the hammer";
        if(!recovered.isEmpty())info=message.startsWith("Saved ")?"Click the hammer to apply this save":"Right-click gear for saved trims";
        if(gearInfo!=null)info=gearInfo;
        text(g,info,(W-font.width(info))/2,190);
        g.nextStratum();
        if(time>=0 && time<19){
            float lift=time>16?(time-16)*4:0;
            hammer(g,25,66-(int)lift,2,Strike.angle(time));
        }
        for(int t:Strike.HITS)if(time>=t && time<t+19)
            Strike.sparks((px,py,size,rgb)->g.fill(px,py,px+size,py+size,rgb),t,time-t);
        pose.popMatrix();
        // Use the real gear copy so advanced tooltips never show preview-only components.
        if(hovered!=null)g.setTooltipForNextFrame(font,hovered,mx,my);
        else if(tip!=null)g.setTooltipForNextFrame(Component.literal(tip),mx,my);
    }
}
