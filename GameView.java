package com.ironstrike.game;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import android.view.KeyEvent;
import android.util.SparseIntArray;


final class GameView extends View {
    final StageGame g=new StageGame();
    final Typeface font=Typeface.create("sans-serif-condensed",Typeface.BOLD);
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final RectF r=new RectF(); final Path path=new Path();
    final SparseIntArray fingers=new SparseIntArray();
    final int[] skyTop={0xff102a39,0xff17172d,0xff160d2b},skyBottom={0xff507969,0xff6e4244,0xff514274};
    final int[] terrain={0xff293c35,0xff3e3e4d,0xff34304e},edge={0xff74a86e,0xffba9868,0xffa28ade};
    float scale=1,offX,offY;long last=0;double acc=0;int keyboard=0; int best;
    Shader sky; int skyStage=-1;
    GameView(Context c){super(c);setFocusable(true);setFocusableInTouchMode(true);requestFocus();best=c.getSharedPreferences("iron",0).getInt("best",0);g.load();g.state=StageGame.TITLE;}
    void suspend(){if(g.state==StageGame.PLAY)g.pause();fingers.clear();keyboard=0;last=0;acc=0;invalidate();}
    boolean handleBack(){if(g.state==StageGame.PLAY||g.state==StageGame.PAUSED){g.pause();fingers.clear();keyboard=0;invalidate();return true;}return false;}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){scale=Math.min(w/960f,h/540f);offX=(w-960*scale)/2;offY=(h-540*scale)/2;}
    void rect(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,p);}
    void round(Canvas c,float x,float y,float w,float h,float rad,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);r.set(x,y,x+w,y+h);c.drawRoundRect(r,rad,rad,p);}
    void circle(Canvas c,float x,float y,float rad,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,rad,p);}
    void line(Canvas c,float x,float y,float xx,float yy,float w,int color){p.setColor(color);p.setStrokeWidth(w);c.drawLine(x,y,xx,yy,p);}
    void poly(Canvas c,int color,float... v){path.reset();path.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)path.lineTo(v[i],v[i+1]);path.close();p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);}
    void text(Canvas c,String s,float x,float y,float size,int color,boolean center){p.setColor(color);p.setTypeface(font);p.setTextSize(size);p.setTextAlign(center?Paint.Align.CENTER:Paint.Align.LEFT);c.drawText(s,x,y,p);}
    int keys(){int v=keyboard;for(int i=0;i<fingers.size();i++)v|=fingers.valueAt(i);return v;}
    @Override protected void onDraw(Canvas c){super.onDraw(c);long now=System.nanoTime();if(last==0)last=now;acc+=Math.min((now-last)/1e9,.10);last=now;
        while(acc>=1.0/60){g.step(keys());acc-=1.0/60;}
        if(g.score>best){best=g.score;getContext().getSharedPreferences("iron",0).edit().putInt("best",best).apply();}
        c.drawColor(Color.BLACK);c.save();c.translate(offX,offY);c.scale(scale,scale);c.clipRect(0,0,960,540);
        background(c);c.save();if(g.shake>0)c.translate((float)Math.sin(g.tick*2)*g.shake*.4f,0);c.translate(-g.camera,0);
        for(StageGame.Platform a:g.platforms)if(a.x+a.w>=g.camera&&a.x<=g.camera+960)platform(c,a);
        for(StageGame.Pickup a:g.pickups)if(visible(a.x,40))pickup(c,a);
        for(StageGame.Enemy e:g.enemies)if(visible(e.x,e.w))enemy(c,e);
        for(StageGame.Shot s:g.shots)if(visible(s.x,20)){line(c,s.x-s.vx*.85f,s.y-s.vy*.85f,s.x,s.y,s.friendly?4:5,s.friendly?0xffffdc83:0xffff5d78);circle(c,s.x,s.y,2.5f,0xffffffff);}
        for(StageGame.Spark s:g.sparks)if(visible(s.x,10))circle(c,s.x,s.y,1+s.life*.06f,s.enemy?0xffff9a47:0xfff8e3aa);
        if(g.state!=StageGame.TITLE&&g.state!=StageGame.DEAD)hero(c);
        if(g.bossDefeated){rect(c,4115,330,8,80,0xffbce7d5);text(c,"EXIT >",4080,315,24,0xffbce7d5,false);}c.restore();
        if(g.state!=StageGame.TITLE){hud(c);controls(c);}if(g.state!=StageGame.PLAY)overlay(c);c.restore();postInvalidateOnAnimation();
    }
    boolean visible(float x,float w){return x+w>=g.camera-30&&x<=g.camera+990;}
    void background(Canvas c){int st=g.stage;if(skyStage!=st){skyStage=st;sky=new LinearGradient(0,0,0,540,skyTop[st],skyBottom[st],Shader.TileMode.CLAMP);}p.setShader(sky);c.drawRect(0,0,960,540,p);p.setShader(null);
        circle(c,760-g.camera*.035f,100,54,st==0?0xffd6c99c:st==1?0xffe59572:0xffb995ec);
        for(int i=-1;i<10;i++){float x=i*150-(g.camera*.15f%150);poly(c,st==0?0xff2f5050:st==1?0xff413b4b:0xff34294c,x,410,x+80,140+(i%3)*35,x+165,410);}
        for(int i=-1;i<15;i++){float x=i*95-(g.camera*.36f%95);float h=100+Math.abs((i*71)%140);
            if(st==0){rect(c,x+42,410-h,12,h,0xff203b39);for(int a=0;a<3;a++){poly(c,0xff274a42,x-13+a*15,410-h+35+a*32,x+48,410-h-38+a*32,x+105-a*10,410-h+35+a*32);}}
            else if(st==1){rect(c,x,410-h,67,h,0xff302e3d);rect(c,x+5,410-h-29,9,29,0xff302e3d);for(int a=0;a<4;a++)rect(c,x+10,420-h+a*28,8,12,0xff8b5949);}
            else{poly(c,0xff302641,x,410,x+12,410-h,x+38,390-h,x+65,410);line(c,x+12,410-h,x+36,410,2,0xff7b568d);}}
        rect(c,0,410,960,130,0xff131b26);
    }
    void platform(Canvas c,StageGame.Platform a){int st=g.stage;rect(c,a.x,a.y,a.w,a.h,terrain[st]);rect(c,a.x,a.y,a.w,6,edge[st]);rect(c,a.x,a.y+6,a.w,4,0xff141f29);for(int i=0;i<a.w;i+=46){float x=a.x+i;rect(c,x,a.y+12,Math.min(2,a.w-i),Math.max(0,a.h-12),0xff202937);if(a.h>25){line(c,x,a.y+42,Math.min(x+30,a.x+a.w),a.y+42,2,0xff414554);}}}
    void hero(Canvas c){if(g.invuln>0&&g.invuln%10<4)return;c.save();c.translate(g.x+15,g.y+g.height());c.scale(g.face,1);float h=g.height();float stride=g.grounded&&((keys()&(StageGame.LEFT|StageGame.RIGHT))!=0)?(float)Math.sin(g.tick*.35)*7:0;
        line(c,-6,-h*.42f,-9+stride,-3,9,0xff42596b);line(c,6,-h*.42f,9-stride,-3,9,0xff69818b);rect(c,-15+stride,-5,12,5,0xff172331);rect(c,3-stride,-5,12,5,0xff172331);
        round(c,-12,-h+14,24,h*.50f,4,0xffa47542);rect(c,-12,-h+16,7,14,0xff495b5c);rect(c,-4,-h+16,12,12,0xff577c76);rect(c,-9,-h+3,19,15,0xffd6a079);rect(c,-12,-h,24,8,0xff263b4a);rect(c,4,-h+7,10,4,0xff9ee1ed);rect(c,-15,-h+2,5,5,0xffff8d57);
        int k=keys();c.save();c.translate(4,-h*.60f);if((k&StageGame.UP)!=0)c.rotate((k&(StageGame.LEFT|StageGame.RIGHT))!=0?-48:-90);else if((k&StageGame.DOWN)!=0&&!g.grounded)c.rotate((k&(StageGame.LEFT|StageGame.RIGHT))!=0?48:90);rect(c,0,-3,17,7,0xffcba481);rect(c,9,-7,24,8,0xff30414d);rect(c,27,-6,8,4,0xffa4bbc1);rect(c,12,1,6,7,0xff24333f);c.restore();c.restore();}
    void enemy(Canvas c,StageGame.Enemy e){float x=e.x,y=e.y;int metal=g.stage==2?0xff8b72b3:0xff73828b;
        if(e.type==3){round(c,x,y+20,e.w,e.h-20,10,0xff242c3b);round(c,x+8,y+9,e.w-16,65,9,metal);rect(c,x+17,y+18,e.w-34,12,0xff344656);circle(c,x+63,y+47,23,0xff263744);circle(c,x+63,y+47,15,0xffff784e);circle(c,x+63,y+47,7,0xffffddb1);for(int i=0;i<5;i++)circle(c,x+15+i*24,y+91,11,0xff65707c);rect(c,x-15,y+37,32,12,0xff31394a);rect(c,x+110,y+37,30,12,0xff31394a);}
        else if(e.type==2){poly(c,metal,x,y+8,x+e.w*.5f,y,x+e.w,y+8,x+e.w-4,y+20,x+4,y+20);circle(c,x+21,y+12,6,0xffff5c69);rect(c,x+7,y+22,7,4,0xffe5ac60);rect(c,x+28,y+22,7,4,0xffe5ac60);}
        else if(e.type==1){round(c,x,y+17,e.w,31,4,metal);circle(c,x+17,y+19,16,0xff374452);rect(c,x-12,y+12,34,9,metal);circle(c,x+17,y+19,5,0xffff5c69);}
        else{line(c,x+11,y+28,x+7,y+47,8,0xff495260);line(c,x+22,y+28,x+28,y+47,8,0xff495260);round(c,x+5,y+14,24,20,4,metal);rect(c,x+7,y+2,21,15,0xff4a5268);rect(c,x+8,y+7,17,4,0xffff6275);rect(c,x-8,y+19,30,6,0xff353b49);}
        if(e.type==3||e.hp<e.maxHp){rect(c,x,y-9,e.w,4,0xff392c3a);rect(c,x,y-9,e.w*e.hp/e.maxHp,4,0xffff735e);}}
    void pickup(Canvas c,StageGame.Pickup a){float y=a.y+(float)Math.sin(g.tick*.1+a.x)*3;int col=a.type==1?0xffffc568:a.type==2?0xff75dbff:0xff83e5a2;poly(c,col,a.x,y-15,a.x+15,y,a.x,y+15,a.x-15,y);circle(c,a.x,y,10,0xff21313d);text(c,a.type==1?"S":a.type==2?"R":"+",a.x,y+6,16,col,true);}
    void hud(Canvas c){round(c,16,12,340,64,8,0xc91a2430);text(c,"IRON STRIKE",29,34,17,0xffffba62,false);text(c,String.format(java.util.Locale.US,"SCORE %06d   LIVES %d",g.score,g.lives),29,59,19,0xffe8eef2,false);for(int i=0;i<3;i++)round(c,282+i*19,25,13,24,3,i<g.hp?0xff79e0a3:0xff49515d);
        text(c,"0"+(g.stage+1)+" / "+StageGame.NAMES[g.stage],480,34,20,0xfff4edf0,true);text(c,g.weapon==1?"SPREAD SHOT":g.weapon==2?"RAPID FIRE":"STANDARD RIFLE",480,57,14,0xffffcf81,true);round(c,378,66,204,5,2,0xff253447);round(c,378,66,204*g.x/StageGame.LENGTH,5,2,0xffffb968);round(c,890,12,54,44,8,0xa322303d);rect(c,906,24,6,20,0xfff3f6f6);rect(c,920,24,6,20,0xfff3f6f6);
        for(StageGame.Enemy e:g.enemies)if(e.type==3&&Math.abs(e.x-g.x)<750){text(c,StageGame.BOSSES[g.stage],480,94,15,0xffff9b83,true);rect(c,330,102,300,7,0xff3f293b);rect(c,330,102,300f*e.hp/e.maxHp,7,0xffff785e);}}
    void button(Canvas c,float x,float y,float rad,String label,int key){boolean active=(keys()&key)!=0;circle(c,x,y,rad,active?0xdda66a3d:0xa0202e40);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(active?0xffffbd75:0xbab3c4d0);c.drawCircle(x,y,rad-2,p);p.setStyle(Paint.Style.FILL);text(c,label,x,y+5,16,0xffeff4f6,true);}
    void controls(Canvas c){button(c,61,473,38,"LEFT",StageGame.LEFT);button(c,145,473,38,"RIGHT",StageGame.RIGHT);button(c,103,405,27,"UP",StageGame.UP);button(c,228,473,34,"DUCK",StageGame.DOWN);button(c,785,474,48,"JUMP",StageGame.JUMP);button(c,899,453,49,"FIRE",StageGame.FIRE);}
    void overlay(Canvas c){rect(c,0,0,960,540,0xc20e1524);String title,sub,action;switch(g.state){case StageGame.TITLE:title="IRON STRIKE";sub="RUN • JUMP • SHOOT  /  3 COMBAT ZONES";action="START MISSION";break;case StageGame.PAUSED:title="MISSION PAUSED";sub="Take your time. Your progress is held.";action="RESUME";break;case StageGame.DEAD:title="MISSION FAILED";sub="Score: "+g.score+"  /  Best: "+best;action="TRY AGAIN";break;case StageGame.CLEAR:title="ZONE SECURED";sub=StageGame.NAMES[g.stage+1]+" is next";action="NEXT MISSION";break;default:title="MISSION COMPLETE";sub="All three bosses defeated  /  Score: "+g.score;action="PLAY AGAIN";}
        text(c,"//  OPERATION  01",480,128,17,0xff92a8b9,true);text(c,title,480,204,60,0xffffb562,true);text(c,sub,480,245,22,0xffe3e8ee,true);round(c,330,285,300,65,10,0xffeaa45a);text(c,action,480,326,24,0xff172330,true);text(c,"Best score  "+best,480,389,19,0xffb6c7d5,true);if(g.state==StageGame.TITLE)text(c,"Hold FIRE to shoot continuously • UP aims high • DUCK avoids fire",480,450,17,0xffb6c7d5,true);}
    int touchKey(float x,float y){if(y>435&&y<530){if(x>=20&&x<102)return StageGame.LEFT;if(x>=102&&x<185)return StageGame.RIGHT;if(x>=185&&x<268)return StageGame.DOWN;if(x>845)return StageGame.FIRE;if(x>730)return StageGame.JUMP;}if(y>373&&y<=435&&x>68&&x<138)return StageGame.UP;if(x>850&&y>395&&y<=435)return StageGame.FIRE;return 0;}
    @Override public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),i=e.getActionIndex();float x=(e.getX(i)-offX)/scale,y=(e.getY(i)-offY)/scale;
        if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){if(g.state!=StageGame.PLAY){if(x>=330&&x<=630&&y>=285&&y<=350){g.action();fingers.clear();keyboard=0;}return true;}if(x>=890&&y<=60){g.pause();fingers.clear();keyboard=0;return true;}fingers.put(e.getPointerId(i),touchKey(x,y));}
        else if(action==MotionEvent.ACTION_MOVE){if(g.state==StageGame.PLAY)for(int j=0;j<e.getPointerCount();j++){int id=e.getPointerId(j);if(fingers.indexOfKey(id)>=0)fingers.put(id,touchKey((e.getX(j)-offX)/scale,(e.getY(j)-offY)/scale));}}
        else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){fingers.delete(e.getPointerId(i));if(action==MotionEvent.ACTION_UP)performClick();}else if(action==MotionEvent.ACTION_CANCEL)fingers.clear();return true;}
    @Override public boolean performClick(){super.performClick();return true;}
    int key(int k){switch(k){case KeyEvent.KEYCODE_DPAD_LEFT:case KeyEvent.KEYCODE_A:return StageGame.LEFT;case KeyEvent.KEYCODE_DPAD_RIGHT:case KeyEvent.KEYCODE_D:return StageGame.RIGHT;case KeyEvent.KEYCODE_DPAD_UP:case KeyEvent.KEYCODE_W:return StageGame.UP;case KeyEvent.KEYCODE_DPAD_DOWN:case KeyEvent.KEYCODE_S:return StageGame.DOWN;case KeyEvent.KEYCODE_SPACE:case KeyEvent.KEYCODE_BUTTON_A:return StageGame.JUMP;case KeyEvent.KEYCODE_X:case KeyEvent.KEYCODE_BUTTON_B:return StageGame.FIRE;default:return 0;}}
    @Override public boolean onKeyDown(int code,KeyEvent e){if(code==KeyEvent.KEYCODE_ENTER||code==KeyEvent.KEYCODE_BUTTON_START){if(e.getRepeatCount()==0){if(g.state==StageGame.PLAY)g.pause();else g.action();}return true;}int bit=key(code);if(bit!=0){keyboard|=bit;return true;}return super.onKeyDown(code,e);}
    @Override public boolean onKeyUp(int code,KeyEvent e){int bit=key(code);if(bit!=0){keyboard&=~bit;return true;}return super.onKeyUp(code,e);}
}
