package com.corne.trims;

/** Tick-based trajectories sampled at render time, independent of frame rate. */
final class Strike {
    static final int[] HITS={4,10,16};
    static float angle(float time){
        float until=time<4?4-time:time<10?10-time:16-time;
        if(until<=0)return .19f-.98f*(1-(float)Math.exp(until*1.1));
        if(until>4)return .19f-1.08f*(1-(float)Math.pow((until-4)/2,3));
        float t=1-until/4;
        return -.89f+1.08f*t*t*t;
    }
    interface Paint {void pixel(int x,int y,int size,int rgb);}
    static void sparks(Paint paint,int hit,float elapsed){
        int count=hit==16?33:19;
        for(int i=0;i<count;i++){
            int seed=i*73+hit*19;
            // Stratify the upper semicircle, including one straight-up spark.
            double angle=.12+(Math.PI-.24)*i/(count-1);
            double speed=i==count/2?5.55:3.6+((seed*31)%101)*.019;
            double vx=Math.cos(angle)*speed;
            double vy=-Math.sin(angle)*speed;
            double x=42,y=56;
            // Small fixed steps keep collisions stable, including at low FPS.
            for(double left=elapsed;left>0;left-=.25){
                double dt=Math.min(.25,left);
                x+=vx*dt;
                y+=vy*dt+.45*dt*dt;
                vy+=.9*dt;
                if(y>85){y=170-y;vy=-vy*.46;vx*=.68;}
                if(x<12 || x>73){x=Math.clamp(x,12,73);vx*=-.58;}
            }
            float life=16+seed%4;
            if(elapsed>=life || y<38)continue;
            int rgb=elapsed<2?0xfffffad3:elapsed<life*.52?0xffffcd4a:elapsed<life*.8?0xffff852b:0xffba4921;
            if(elapsed<11 && i%2==0)paint.pixel((int)(x-vx*.36),(int)(y-vy*.36),1,0xffff8928);
            paint.pixel((int)x,(int)y,elapsed<3 && i%3==0?2:1,rgb);
        }
    }
}
