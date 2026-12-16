package com.corne.trims;

import java.util.*;
import java.nio.file.*;
import java.io.*;
import static com.corne.trims.Catalog.*;

final class Choices {
    record Style(int pattern,int color) {
        String path(){return patterns[pattern]+"/"+metals[color];}
    }
    record Mark(String type,String signature,int damage,int slot) {}
    record Entry(Mark mark,Style style) {}
    final Map<UUID,Entry> saved=new LinkedHashMap<>();
    final Map<String,Style> legacy=new HashMap<>();
    final Map<UUID,Mark> live=new LinkedHashMap<>();
    private final Path file;
    boolean dirty;

    Choices(Path file) {
        this.file=file;
        if(!Files.exists(file))return;
        Properties p=new Properties();
        try(var in=Files.newInputStream(file)){p.load(in);}
        catch(IOException | IllegalArgumentException e){throw new IllegalStateException("Cannot read "+file,e);}
        for(String key:p.stringPropertyNames())try{
            String[] v=p.getProperty(key).split("/");
            if(v.length!=2 && v.length!=6)continue;
            int a=List.of(patterns).indexOf(v[0]),b=List.of(metals).indexOf(v[1]);
            if(a<0 || b<0)continue;
            Style style=new Style(a,b);
            if(v.length==2 && supported.contains(key))legacy.put(key,style);
            if(v.length==6 && supported.contains(v[2]))
                saved.put(UUID.fromString(key),new Entry(new Mark(v[2],v[3],Integer.parseInt(v[4]),Integer.parseInt(v[5])),style));
        }catch(IllegalArgumentException ignored){}
    }
    Style style(UUID id){
        Entry e=saved.get(id);
        return e==null?null:e.style;
    }
    // Reserve surviving stack identities first. After a server refresh, match all
    // exact positions before allowing a moved item to claim a remaining record.
    void reconcile(Map<StackId,Mark> items){
        live.clear();
        List<StackId> fresh=new ArrayList<>();
        for(var item:items.keySet()){
            UUID id=item.clienttrims$id();
            if(id==null || live.containsKey(id))fresh.add(item);
            else bind(item,items.get(item),id);
        }
        for(int pass=0;pass<4 && !fresh.isEmpty();pass++){
            for(var it=fresh.iterator();it.hasNext();){
                var item=it.next();
                Mark m=items.get(item);
                UUID match=null;
                for(var row:saved.entrySet()){
                    if(live.containsKey(row.getKey()))continue;
                    Mark old=row.getValue().mark;
                    if(!m.type.equals(old.type) || !m.signature.equals(old.signature))continue;
                    boolean slot=m.slot==old.slot,damage=m.damage==old.damage;
                    if((slot && damage?0:damage?1:slot?2:3)!=pass)continue;
                    if(match!=null){match=null;break;}
                    match=row.getKey();
                }
                if(match!=null){bind(item,m,match);it.remove();}
            }
        }
        for(var item:fresh)bind(item,items.get(item),UUID.randomUUID());
    }
    private void bind(StackId item,Mark m,UUID id){
        item.clienttrims$id(id);
        live.put(id,m);
        Style s=style(id);
        if(s==null && m.slot>=0)s=legacy.remove(m.type);
        if(s!=null){
            Entry e=new Entry(m,s);
            if(!e.equals(saved.put(id,e)))dirty=true;
        }
    }
    boolean save(UUID id,Style style){
        Mark m=live.get(id);
        if(m==null || m.slot<0)return false;
        Entry old=saved.get(id);
        if(style==null)saved.remove(id);else saved.put(id,new Entry(m,style));
        if(flush())return true;
        if(old==null)saved.remove(id);else saved.put(id,old);
        return false;
    }
    boolean flush(){
        Properties p=new Properties();
        legacy.forEach((k,s)->p.setProperty(k,s.path()));
        saved.forEach((id,e)->{
            Mark m=e.mark;
            p.setProperty(id.toString(),e.style.path()+"/"+m.type+"/"+m.signature+"/"+m.damage+"/"+m.slot);
        });
        try{
            Path tmp=file.resolveSibling(file.getFileName()+".tmp");
            try(var out=Files.newOutputStream(tmp)){p.store(out,"Client Trims per stack");}
            Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
            dirty=false;
            return true;
        }catch(IOException e){return false;}
    }
}
