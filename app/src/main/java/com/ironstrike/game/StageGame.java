package com.ironstrike.game;

import java.util.ArrayList;
import java.util.Random;

/** Fixed-step, Android-independent game simulation. Coordinates in virtual pixels. */
final class StageGame {
    static final int W=960,H=540, GROUND=410, LENGTH=4200;
    static final String[] NAMES={"JUNGLE OUTPOST","STEEL FOUNDRY","ALIEN STRONGHOLD"};
    static final String[] BOSSES={"SENTINEL TANK","IRON WALKER","VOID CORE"};
    static final int TITLE=0, PLAY=1, PAUSED=2, DEAD=3, CLEAR=4, WIN=5;
    static final int LEFT=1, RIGHT=2, JUMP=4, FIRE=8, UP=16, DOWN=32;
    static final class Platform {
        final float x,y,w,h;
        Platform(float x,float y,float w,float h){this.x=x;this.y=y;this.w=w;this.h=h;}
    }
    static final class Enemy {
        float x,y,w,h,home,vx,phase; int type,hp,maxHp,cool;
        Enemy(float x,float y,int type,int level){this.x=x;this.y=y;this.home=x;this.type=type;
            w=type==3?126:type==2?42:34; h=type==3?110:type==2?28:48;
            hp=maxHp=type==3?30+level*12:type==1?4:type==2?2:3;cool=45+(int)x%65;}
    }
    static final class Shot {
        float x,y,vx,vy; int life=110; boolean friendly; int damage;
        Shot(float x,float y,float vx,float vy,boolean friendly,int damage){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.friendly=friendly;this.damage=damage;}
    }
    static final class Pickup {
        float x,y; int type; Pickup(float x,float y,int type){this.x=x;this.y=y;this.type=type;}
    }
    static final class Spark {
        float x,y,vx,vy; int life,maxLife; boolean enemy;
        Spark(float x,float y,float vx,float vy,int life,boolean enemy){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.life=maxLife=life;this.enemy=enemy;}
    }
    final ArrayList<Platform> platforms=new ArrayList<>();
    final ArrayList<Enemy> enemies=new ArrayList<>();
    final ArrayList<Shot> shots=new ArrayList<>();
    final ArrayList<Pickup> pickups=new ArrayList<>();
    final ArrayList<Spark> sparks=new ArrayList<>();
    final Random rng=new Random(3341);
    int state=TITLE,stage=0,lives=3,hp=3,score=0,weapon=0,face=1,invuln,cool,tick,previous,shake;
    float x=100,y=GROUND-48,vy,camera,checkpoint=100;
    boolean grounded=true,crouch=false,bossDefeated=false;
    float height(){return crouch?26:48;}
    void start(){stage=0;lives=3;score=0;weapon=0;load();}
    void load(){
        state=PLAY;hp=3;x=100;y=GROUND-48;vy=0;camera=0;checkpoint=100;face=1;grounded=true;crouch=false;bossDefeated=false;invuln=100;cool=0;previous=0;tick=0;shake=0;
        platforms.clear();enemies.clear();shots.clear();pickups.clear();sparks.clear();
        float[][] ground={{0,850},{950,780},{1840,640},{2590,1610}};
        for(float[] p:ground)platforms.add(new Platform(p[0],GROUND,p[1],130));
        for(int i=0;i<7;i++){
            float px=340+i*465+(stage==1?(i%2)*65:stage==2?-(i%2)*60:0);
            float py=stage==0?310-(i%2)*45:stage==1?290+(i%3)*28:280+(i%2)*60;
            platforms.add(new Platform(px,py,stage==1?180:stage==2?125:155,20));
        }
        for(int i=0;i<12;i++){
            float ex=420+i*260; if(ex>850&&ex<950)ex=1000;if(ex>1730&&ex<1840)ex=1900;if(ex>2480&&ex<2590)ex=2650;
            int type=(i+stage)%3;
            enemies.add(new Enemy(ex,type==2?225:GROUND-48,type,stage));
        }
        enemies.add(new Enemy(3900,GROUND-110,3,stage));
        pickups.add(new Pickup(620,GROUND-30,1));pickups.add(new Pickup(1450,GROUND-30,2));pickups.add(new Pickup(2180,GROUND-30,3));pickups.add(new Pickup(3060,GROUND-30,1));
    }
    void action(){if(state==TITLE||state==DEAD||state==WIN)start();else if(state==CLEAR){stage++;load();}else if(state==PAUSED){state=PLAY;previous=0;}}
    void pause(){if(state==PLAY){state=PAUSED;previous=0;}else if(state==PAUSED){state=PLAY;previous=0;}}
    static boolean overlap(float x,float y,float w,float h,float a,float b,float c,float d){return x<a+c&&x+w>a&&y<b+d&&y+h>b;}
    static float clamp(float n,float lo,float hi){return Math.max(lo,Math.min(hi,n));}
    void burst(float a,float b,int count,boolean hostile){for(int i=0;i<count;i++){int life=14+rng.nextInt(20);sparks.add(new Spark(a,b,(rng.nextFloat()-.5f)*9,(rng.nextFloat()-.7f)*8,life,hostile));}}
    void hurt(){if(invuln>0||state!=PLAY)return;hp--;invuln=90;shake=10;burst(x+15,y+20,14,true);if(hp<=0)respawn();}
    void respawn(){lives--;if(lives<=0){state=DEAD;return;}hp=3;x=checkpoint;y=GROUND-48;vy=0;crouch=false;grounded=true;invuln=150;weapon=0;shots.clear();camera=clamp(x-300,0,LENGTH-W);}
    void fire(int keys){
        if(cool>0)return;cool=weapon==2?6:weapon==1?13:10;
        float dx=face,dy=0;if((keys&UP)!=0){dy=-1;dx=(keys&(LEFT|RIGHT))!=0?face*.8f:0;}else if((keys&DOWN)!=0&&!grounded){dy=1;dx=(keys&(LEFT|RIGHT))!=0?face*.8f:0;}
        float a=(float)Math.atan2(dy,dx), px=x+15+dx*19,py=y+height()*.42f+dy*10;
        int n=weapon==1?3:1;for(int i=0;i<n;i++){float angle=a+(i-(n-1)*.5f)*.20f;shots.add(new Shot(px,py,(float)Math.cos(angle)*13,(float)Math.sin(angle)*13,true,1));}burst(px,py,2,false);
    }
    void enemyFire(Enemy e,int spread){float ox=e.x+e.w*.5f,oy=e.y+e.h*.45f;float a=(float)Math.atan2(y+height()*.5f-oy,x+15-ox);for(int i=0;i<spread;i++){float b=a+(i-(spread-1)*.5f)*.22f;float speed=e.type==3?5.2f:4.0f;shots.add(new Shot(ox,oy,(float)Math.cos(b)*speed,(float)Math.sin(b)*speed,false,1));}}
    void step(int keys){
        if(state!=PLAY)return;tick++;if(invuln>0)invuln--;if(cool>0)cool--;if(shake>0)shake--;
        boolean wantCrouch=(keys&DOWN)!=0&&grounded; if(crouch!=wantCrouch){float feet=y+height();crouch=wantCrouch;y=feet-height();}
        int move=((keys&RIGHT)!=0?1:0)-((keys&LEFT)!=0?1:0);if(move!=0){face=move;x+=move*(crouch?2.1f:5.4f);}x=clamp(x,0,LENGTH-30);
        if((keys&JUMP)!=0&&(previous&JUMP)==0&&grounded){if(crouch){y-=22;crouch=false;}vy=-13.6f;grounded=false;}
        float oldFeet=y+height();vy=Math.min(vy+.56f,18);y+=vy;grounded=false;
        if(vy>=0){float landing=Float.MAX_VALUE;for(Platform p:platforms)if(x+27>p.x&&x+3<p.x+p.w&&oldFeet<=p.y+.01f&&y+height()>=p.y)landing=Math.min(landing,p.y);if(landing<Float.MAX_VALUE){y=landing-height();vy=0;grounded=true;}}
        if(y>H+60){respawn();previous=keys;return;}
        if(grounded&&y+height()==GROUND){if(x>1950&&x<2370)checkpoint=1950;if(x>3270&&x<3600)checkpoint=3270;}
        camera=clamp(x-300,0,LENGTH-W);if((keys&FIRE)!=0)fire(keys);previous=keys;
        for(Enemy e:enemies){if(Math.abs(e.x-x)>1000)continue;e.phase+=.055f;
            if(e.type==0){e.x=e.home+(float)Math.sin(e.phase)*24;}
            if(e.type==2){e.x=e.home+(float)Math.sin(e.phase)*75;e.y=225+(float)Math.cos(e.phase)*50;}
            if(e.type==3){e.y=GROUND-e.h-(stage==2?(float)(Math.sin(e.phase)*.5+.5)*65:0);if(stage==1)e.x=e.home+(float)Math.sin(e.phase*.8f)*45;}
            if(--e.cool<=0){enemyFire(e,e.type==3?3+stage:1);e.cool=e.type==3?44-stage*5:100-stage*12;}
            if(overlap(x,y,30,height(),e.x,e.y,e.w,e.h)){hurt();if(state!=PLAY)return;}
        }
        for(int i=shots.size()-1;i>=0;i--){if(i>=shots.size())continue;Shot s=shots.get(i);s.x+=s.vx;s.y+=s.vy;
            if(--s.life<=0||s.x<0||s.x>LENGTH||s.y<0||s.y>GROUND+60){shots.remove(i);continue;}
            boolean hit=false;
            if(s.friendly){for(int j=enemies.size()-1;j>=0;j--){Enemy e=enemies.get(j);if(overlap(s.x-4,s.y-4,8,8,e.x,e.y,e.w,e.h)){e.hp-=s.damage;burst(s.x,s.y,4,true);hit=true;if(e.hp<=0){score+=e.type==3?1500:100;burst(e.x+e.w/2,e.y+e.h/2,e.type==3?65:18,true);if(e.type==3){bossDefeated=true;shake=20;}else if(rng.nextInt(7)==0)pickups.add(new Pickup(e.x,GROUND-30,3));enemies.remove(j);}break;}}}
            else if(overlap(s.x-4,s.y-4,8,8,x,y,30,height())){shots.remove(i);hurt();if(state!=PLAY)return;continue;}
            if(hit)shots.remove(i);
        }
        for(int i=pickups.size()-1;i>=0;i--){Pickup p=pickups.get(i);if(overlap(x,y,30,height(),p.x-13,p.y-13,26,26)){if(p.type==3)hp=Math.min(3,hp+1);else weapon=p.type;score+=50;burst(p.x,p.y,12,false);pickups.remove(i);}}
        for(int i=sparks.size()-1;i>=0;i--){Spark p=sparks.get(i);p.x+=p.vx;p.y+=p.vy;p.vy+=.15f;if(--p.life<=0)sparks.remove(i);}
        if(bossDefeated&&x>4080){state=stage==NAMES.length-1?WIN:CLEAR;score+=500;}
    }
}
