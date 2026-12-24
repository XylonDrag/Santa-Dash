package com.jesse.santadash;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.os.*;import android.view.*;
import java.util.*;
public class MainActivity extends Activity{
 protected void onCreate(Bundle b){super.onCreate(b);setContentView(new Game(this));}
 static class Obj{int type;float x,z,alt,seed;boolean done,hit;Obj(int t,float x,float z,float a){type=t;this.x=x;this.z=z;alt=a;seed=(float)Math.random()*100;}}
 static class Game extends View{
  static final int LOBBY=0,PLAY=1,PAUSE=2,OVER=3,BOARD=4;
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Random rnd=new Random();ArrayList<Obj> objs=new ArrayList<Obj>();
  int state=LOBBY,score,gifts,hearts,zone;float px=.0f,alt=.18f,dist,timeLeft,speed,bannerT,invuln,shake,spawnT,houseT,joyX,joyY,downX,downY,lastX,lastY,anim;
  boolean touching,joyActive,newBest;String banner="";long last;SharedPreferences pref;ToneGenerator tone;
  int[] cols={0xffd92335,0xff159947,0xff2767d8,0xffd83a9b,0xffe3a008,0xff7b3fd4};
  Game(Context c){super(c);pref=c.getSharedPreferences("santa",0);try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,35);}catch(Exception e){}setFocusable(true);}
  void beep(int t){try{if(tone!=null)tone.startTone(t,90);}catch(Exception e){}}
  void start(){state=PLAY;score=0;bonus=0;gifts=0;hearts=3;zone=-1;px=0;alt=.18f;dist=0;timeLeft=60;speed=17;invuln=0;objs.clear();spawnT=0;houseT=2.2f;banner="PRESENTS DOWN CHIMNEYS";bannerT=3;newBest=false;for(int i=0;i<45;i++)spawn(8+i*3.2f);invalidate();}
  void spawn(float z){float r=rnd.nextFloat();int t;float x=-1.25f+rnd.nextFloat()*2.5f,a=0;
   if(r<.42){t=0;x=(rnd.nextBoolean()?-1:1)*(.72f+rnd.nextFloat()*.75f);} // tree sides mostly
   else if(r<.55)t=1; // rock
   else if(r<.88){t=2;a=rnd.nextFloat()*.85f;} // present
   else if(r<.94)t=3; // snowman
   else t=4; // candy/star
   objs.add(new Obj(t,x,z,a));}
  void house(float z){objs.add(new Obj(5,(rnd.nextFloat()*1.5f-.75f),z,0));}
  void update(float dt){anim+=dt;if(state!=PLAY)return;timeLeft-=dt;if(timeLeft<=0){timeLeft=0;finish();return;}
   speed=17+dist*.012f;if(speed>30)speed=30;dist+=speed*dt;score=(int)(dist*1.15f)+bonus;
   px+=joyX*dt*1.55f;alt-=joyY*dt*1.25f;px=clamp(px,-1.15f,1.15f);alt=clamp(alt,0,1);
   if(bannerT>0)bannerT-=dt;if(invuln>0)invuln-=dt;if(shake>0)shake-=dt;
   int z=(int)(dist/220);if(z!=zone){zone=z;String[] n={"PINE FOREST","FROZEN LAKE","VILLAGE LIGHTS","AURORA RIDGE","CANDY WOODS"};banner="* "+n[z%n.length];bannerT=2.4f;}
   spawnT-=dt;if(spawnT<=0){spawn(150);spawnT=.32f;}
   houseT-=dt;if(houseT<=0){house(155);houseT=6+rnd.nextFloat()*4;}
   for(Iterator<Obj> it=objs.iterator();it.hasNext();){Obj o=it.next();o.z-=speed*dt;if(o.z<-8){it.remove();continue;}
    if(!o.done&&o.z<2.2f&&o.z>-1.5f){float dx=Math.abs(o.x-px);
     if(o.type==2&&dx<.28f&&Math.abs(o.alt-alt)<.38f){o.done=true;if(gifts<8){gifts++;bonus+=100;beep(ToneGenerator.TONE_PROP_BEEP);if(gifts==8){banner="SACK FULL";bannerT=2;}}else{banner="SACK FULL";bannerT=1.2f;}}
     else if(o.type==4&&dx<.3f){o.done=true;bonus+=50;timeLeft=Math.min(60,timeLeft+2);banner="+2 SECONDS";bannerT=1.2f;beep(ToneGenerator.TONE_PROP_ACK);}
     else if(o.type==5&&dx<.42f&&alt>.28f&&gifts>0){o.done=true;bonus+=gifts*250;banner=gifts+" PRESENTS DELIVERED!";bannerT=2.2f;gifts=0;beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);}
     else if((o.type==0||o.type==1||o.type==3||o.type==5)&&invuln<=0&&dx<(o.type==5?.48f:.30f)&&alt<(o.type==0?.72f:o.type==5?.30f:.34f)){o.hit=true;hearts--;invuln=1.6f;shake=.45f;beep(ToneGenerator.TONE_PROP_NACK);banner=hearts==1?"LAST LIFE":hearts<=0?"CRASHED!":"OUCH!";bannerT=1.8f;if(hearts<=0){finish();return;}}
    }}}
  int bonus;
  void finish(){state=OVER;score=(int)(dist*1.15f)+bonus;int best=pref.getInt("best",0);newBest=score>best;SharedPreferences.Editor e=pref.edit();if(newBest)e.putInt("best",score);
   String old=pref.getString("scores","");ArrayList<Integer> a=new ArrayList<Integer>();if(old.length()>0)for(String s:old.split(","))try{a.add(Integer.parseInt(s));}catch(Exception ex){}
   a.add(score);Collections.sort(a,Collections.reverseOrder());StringBuilder sb=new StringBuilder();for(int i=0;i<Math.min(5,a.size());i++){if(i>0)sb.append(',');sb.append(a.get(i));}e.putString("scores",sb.toString());e.apply();}
  float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
  protected void onDraw(Canvas c){super.onDraw(c);long now=System.nanoTime();float dt=last==0?.016f:Math.min(.05f,(now-last)/1e9f);last=now;update(dt);
   int w=getWidth(),h=getHeight();drawWorld(c,w,h);
   if(state==PLAY||state==PAUSE)drawHud(c,w,h);
   if(state==LOBBY)drawLobby(c,w,h);if(state==PAUSE)drawPause(c,w,h);if(state==OVER)drawOver(c,w,h);if(state==BOARD)drawBoard(c,w,h);
   postInvalidateOnAnimation();}
  void drawWorld(Canvas c,int w,int h){float horizon=h*.30f;
   // sky aurora
   for(int i=0;i<24;i++){p.setColor(Color.rgb(105+i*3,105+i*3,205+i));c.drawRect(0,horizon*i/24,w,horizon*(i+1)/24+2,p);}
   p.setStyle(Paint.Style.STROKE);for(int i=0;i<5;i++){p.setStrokeWidth(18-i*2);p.setColor(Color.argb(55,110,255,210));Path pa=new Path();pa.moveTo(-50,horizon*.25f+i*22);pa.cubicTo(w*.3f,horizon*.05f+i*30,w*.65f,horizon*.55f,w+50,horizon*.15f+i*18);c.drawPath(pa,p);}p.setStyle(Paint.Style.FILL);
   // distant trees
   for(int i=0;i<18;i++){float x=((i*97+(int)(dist*2))%(w+160))-80;tree(c,x,horizon+18,55+((i*37)%45),false,i);}
   // snow
   p.setColor(0xffaeb4ee);c.drawRect(0,horizon,w,h,p);
   for(int i=0;i<16;i++){float t=((i/16f)+(dist*.025f)%(1/16f));float y=horizon+(h-horizon)*t*t;p.setColor(Color.argb(45,255,255,255));c.drawRect(0,y,w,y+3,p);}
   // tracks
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(7);p.setColor(Color.argb(110,80,85,170));
   for(int s=-1;s<=1;s+=2){Path pa=new Path();pa.moveTo(w/2f+s*28,horizon+5);pa.cubicTo(w/2f-px*w*.12f+s*65,h*.62f,w/2f-px*w*.2f+s*90,h*.82f,w/2f-px*w*.25f+s*105,h);c.drawPath(pa,p);}p.setStyle(Paint.Style.FILL);
   // objects far to near
   ArrayList<Obj> sorted=new ArrayList<Obj>(objs);Collections.sort(sorted,new Comparator<Obj>(){public int compare(Obj a,Obj b){return Float.compare(b.z,a.z);}});
   for(Obj o:sorted)if(!o.done)drawObj(c,w,h,horizon,o);
   drawSleigh(c,w,h);
   // snowfall
   p.setColor(Color.argb(190,255,255,255));for(int i=0;i<70;i++){float x=(i*83+anim*(18+i%20))%w;float y=(i*137+anim*(55+i%45))%h;c.drawCircle(x,y,2+(i%3),p);}
  }
  float projX(int w,Obj o){float s=18f/(o.z+18f);return w/2f+(o.x-px)*w*.72f*s;}
  float projY(int h,float horizon,Obj o){float s=18f/(o.z+18f);return horizon+(h*.88f-horizon)*(1-s)-o.alt*h*.34f*s;}
  float scale(Obj o){return 18f/(o.z+18f);}
  void drawObj(Canvas c,int w,int h,float horizon,Obj o){float x=projX(w,o),y=projY(h,horizon,o),s=scale(o);if(x<-250||x>w+250)return;
   if(o.type==0)tree(c,x,y,300*s,o.seed%5<1,(int)o.seed);
   else if(o.type==1){p.setColor(0xffdfe9ff);c.drawOval(x-70*s,y-55*s,x+75*s,y+15*s,p);p.setColor(0xff5577bb);c.drawOval(x-55*s,y-18*s,x+60*s,y+18*s,p);}
   else if(o.type==2)present(c,x,y-55*s,105*s,cols[(int)o.seed%cols.length],o.seed);
   else if(o.type==3){p.setColor(Color.WHITE);c.drawCircle(x,y-35*s,48*s,p);c.drawCircle(x,y-105*s,34*s,p);p.setColor(0xff222222);c.drawCircle(x-11*s,y-112*s,4*s,p);c.drawCircle(x+11*s,y-112*s,4*s,p);p.setColor(0xffff7722);Path pa=new Path();pa.moveTo(x,y-102*s);pa.lineTo(x+38*s,y-94*s);pa.lineTo(x,y-88*s);c.drawPath(pa,p);p.setColor(0xffd92335);c.drawRect(x-30*s,y-82*s,x+30*s,y-68*s,p);}
   else if(o.type==4){star(c,x,y-80*s,55*s,0xffffd94d);}
   else if(o.type==5)house(c,x,y,260*s);
  }
  void tree(Canvas c,float x,float y,float sz,boolean decorated,int seed){p.setColor(0xff4b2b1d);c.drawRect(x-sz*.045f,y-sz*.12f,x+sz*.045f,y,p);
   for(int i=0;i<6;i++){float ww=sz*(.52f-i*.065f),yy=y-sz*.08f-i*sz*.14f;p.setColor(i%2==0?0xff294d68:0xff3d6784);Path pa=new Path();pa.moveTo(x-ww,yy);pa.lineTo(x,yy-sz*.30f);pa.lineTo(x+ww,yy);pa.close();c.drawPath(pa,p);
    p.setColor(0xffe8f2ff);Path sn=new Path();sn.moveTo(x-ww*.72f,yy-sz*.07f);sn.lineTo(x,yy-sz*.30f);sn.lineTo(x+ww*.72f,yy-sz*.07f);sn.lineTo(x+ww*.35f,yy-sz*.12f);sn.lineTo(x,yy-sz*.18f);sn.lineTo(x-ww*.35f,yy-sz*.12f);sn.close();c.drawPath(sn,p);}
   if(decorated)for(int i=0;i<12;i++){p.setColor(cols[(seed+i)%cols.length]);c.drawCircle(x+(((seed+i*37)%100)/100f-.5f)*sz*.62f,y-sz*(.18f+(i%6)*.11f),sz*.035f,p);}}
  void present(Canvas c,float x,float y,float sz,int col,float seed){float bob=(float)Math.sin(anim*3+seed)*sz*.05f;y+=bob;p.setColor(Color.argb(70,255,255,255));c.drawOval(x-sz*.55f,y+sz*.48f,x+sz*.55f,y+sz*.68f,p);
   p.setColor(col);RectF r=new RectF(x-sz/2,y-sz/2,x+sz/2,y+sz/2);c.drawRoundRect(r,sz*.08f,sz*.08f,p);p.setColor(0xfff2c66d);c.drawRect(x-sz*.08f,y-sz/2,x+sz*.08f,y+sz/2,p);c.drawRect(x-sz/2,y-sz*.08f,x+sz/2,y+sz*.08f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,sz*.07f));c.drawOval(x-sz*.34f,y-sz*.78f,x-sz*.02f,y-sz*.48f,p);c.drawOval(x+sz*.02f,y-sz*.78f,x+sz*.34f,y-sz*.48f,p);p.setStyle(Paint.Style.FILL);}
  void star(Canvas c,float x,float y,float r,int col){p.setColor(col);Path pa=new Path();for(int i=0;i<10;i++){float a=-1.57f+i*.628f,rr=i%2==0?r:r*.45f;float xx=x+(float)Math.cos(a)*rr,yy=y+(float)Math.sin(a)*rr;if(i==0)pa.moveTo(xx,yy);else pa.lineTo(xx,yy);}pa.close();c.drawPath(pa,p);}
  void house(Canvas c,float x,float y,float sz){ // beam
   p.setColor(Color.argb(95,205,150,255));c.drawRect(x+sz*.08f,y-sz*2.5f,x+sz*.30f,y-sz*.72f,p);
   p.setColor(0xff8e2434);c.drawRect(x-sz*.48f,y-sz*.58f,x+sz*.48f,y,p);p.setColor(0xffdfe8f7);Path roof=new Path();roof.moveTo(x-sz*.58f,y-sz*.55f);roof.lineTo(x,y-sz*1.02f);roof.lineTo(x+sz*.58f,y-sz*.55f);roof.close();c.drawPath(roof,p);
   p.setColor(0xffb52b35);c.drawRect(x+sz*.10f,y-sz*1.05f,x+sz*.28f,y-sz*.68f,p);p.setColor(Color.WHITE);c.drawRect(x+sz*.08f,y-sz*1.10f,x+sz*.30f,y-sz*1.02f,p);
   p.setColor(0xffffd36b);c.drawRect(x-sz*.32f,y-sz*.38f,x-sz*.12f,y-sz*.16f,p);c.drawRect(x+sz*.14f,y-sz*.38f,x+sz*.34f,y-sz*.16f,p);}
  void drawSleigh(Canvas c,int w,int h){float x=w/2f+px*w*.18f+(shake>0?(rnd.nextFloat()-.5f)*18:0),ground=h*.79f,y=ground-alt*h*.34f;float s=w/390f;if(invuln>0&&((int)(anim*12)%2==0))p.setAlpha(130);else p.setAlpha(255);
   p.setColor(Color.argb(70,60,60,140));c.drawOval(x-85*s,ground-12*s,x+95*s,ground+18*s,p);
   // sparkles
   for(int i=0;i<28;i++){p.setColor(Color.argb(180,255,255,255));float xx=x-70*s+rnd.nextFloat()*140*s,yy=y+55*s+rnd.nextFloat()*90*s;c.drawCircle(xx,yy,2.5f*s,p);}
   // reindeer ahead (smaller, above)
   deer(c,x-48*s,y-92*s,.72f*s,0);deer(c,x+2*s,y-122*s,.62f*s,2);deer(c,x+52*s,y-92*s,.72f*s,4);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*s);p.setColor(0xffc92835);c.drawLine(x-25*s,y-35*s,x-48*s,y-82*s,p);c.drawLine(x+25*s,y-35*s,x+52*s,y-82*s,p);c.drawLine(x,y-40*s,x+2*s,y-112*s,p);p.setStyle(Paint.Style.FILL);
   // sleigh body blue/gold
   p.setColor(0xff25a9dd);Path body=new Path();body.moveTo(x-82*s,y-45*s);body.lineTo(x+82*s,y-45*s);body.lineTo(x+68*s,y+48*s);body.quadTo(x,y+72*s,x-68*s,y+48*s);body.close();c.drawPath(body,p);
   p.setColor(0xfff0bd62);c.drawRoundRect(new RectF(x-88*s,y-56*s,x+88*s,y-38*s),8*s,8*s,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8*s);p.setColor(0xffe8ad55);c.drawLine(x-62*s,y+62*s,x-58*s,y+88*s,p);c.drawLine(x+62*s,y+62*s,x+58*s,y+88*s,p);c.drawLine(x-78*s,y+90*s,x+78*s,y+90*s,p);p.setStyle(Paint.Style.FILL);
   // presents in sleigh
   present(c,x-28*s,y-62*s,42*s,0xff159947,1);present(c,x+18*s,y-66*s,38*s,0xffd92335,2);
   // Santa
   p.setColor(0xffc81f2e);c.drawRoundRect(new RectF(x-58*s,y-105*s,x-5*s,y-42*s),18*s,18*s,p);c.drawCircle(x-32*s,y-118*s,27*s,p);
   p.setColor(0xffffdfc4);c.drawCircle(x-32*s,y-112*s,20*s,p);p.setColor(Color.WHITE);c.drawOval(x-53*s,y-112*s,x-11*s,y-78*s,p);c.drawRect(x-56*s,y-140*s,x-8*s,y-126*s,p);c.drawCircle(x-8*s,y-143*s,10*s,p);
   // purple heart sack
   p.setColor(0xff8d6be8);Path heart=new Path();heart.moveTo(x+38*s,y-42*s);heart.cubicTo(x+2*s,y-82*s,x+18*s,y-118*s,x+38*s,y-96*s);heart.cubicTo(x+58*s,y-118*s,x+76*s,y-82*s,x+38*s,y-42*s);c.drawPath(heart,p);p.setAlpha(255);
   if(state==PLAY&&dist<55){text(c,"SWIPE TO STEER",w*.09f,h*.66f,20*s,Color.WHITE,Paint.Align.LEFT,true);text(c,"AND FLY",w*.09f,h*.695f,20*s,Color.WHITE,Paint.Align.LEFT,true);}
   if(state==PLAY){float jx=w/2f,jy=h*.84f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5*s);p.setColor(Color.argb(190,145,85,255));c.drawCircle(jx,jy,72*s,p);p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(190,145,85,255));c.drawCircle(jx+joyX*42*s,jy+joyY*42*s,34*s,p);}
  }
  void deer(Canvas c,float x,float y,float s,int ph){float leg=(float)Math.sin(anim*10+ph)*10*s;p.setColor(0xff9a552d);c.drawOval(x-20*s,y-18*s,x+20*s,y+34*s,p);c.drawCircle(x,y-34*s,17*s,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5*s);c.drawLine(x-10*s,y+28*s,x-14*s,y+58*s+leg,p);c.drawLine(x+10*s,y+28*s,x+14*s,y+58*s-leg,p);p.setStrokeWidth(4*s);p.setColor(0xffd9b77c);
   c.drawLine(x-8*s,y-48*s,x-20*s,y-72*s,p);c.drawLine(x-16*s,y-62*s,x-28*s,y-66*s,p);c.drawLine(x+8*s,y-48*s,x+20*s,y-72*s,p);c.drawLine(x+16*s,y-62*s,x+28*s,y-66*s,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0xffff3344);c.drawCircle(x,y-30*s,5*s,p);}
  void text(Canvas c,String t,float x,float y,float sz,int col,Paint.Align a,boolean bold){p.setColor(col);p.setTextSize(sz);p.setTextAlign(a);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setShadowLayer(3,1,2,0x66000000);c.drawText(t,x,y,p);p.setShadowLayer(0,0,0,0);}
  void pill(Canvas c,float l,float t,float r,float b,int col){p.setColor(col);c.drawRoundRect(new RectF(l,t,r,b),(b-t)/2,(b-t)/2,p);}
  void drawHud(Canvas c,int w,int h){float s=w/390f;p.setColor(Color.argb(150,35,35,55));c.drawCircle(42*s,92*s,29*s,p);c.drawCircle(w-42*s,92*s,29*s,p);text(c,"×",42*s,104*s,34*s,Color.WHITE,Paint.Align.CENTER,true);text(c,"Ⅱ",w-42*s,103*s,25*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,82*s,62*s,w-82*s,122*s,Color.argb(155,45,48,72));
   int sec=(int)Math.ceil(timeLeft);text(c,String.format("0:%02d",sec),122*s,101*s,20*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"★ "+fmt(score),205*s,101*s,19*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"🎁 "+gifts+"/8",285*s,101*s,19*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"♥ "+hearts,345*s,101*s,19*s,Color.WHITE,Paint.Align.CENTER,true);
   if(bannerT>0){float bw=Math.min(w*.88f,Math.max(210*s,banner.length()*15*s));pill(c,(w-bw)/2,158*s,(w+bw)/2,214*s,banner.contains("FULL")||banner.contains("DELIVERED")?0xff7b3ff2:Color.argb(175,45,42,70));text(c,banner,w/2f,195*s,20*s,Color.WHITE,Paint.Align.CENTER,true);}}
  String fmt(int n){return String.format(Locale.US,"%,d",n);}
  void drawLobby(Canvas c,int w,int h){float s=w/390f;p.setColor(Color.argb(95,25,20,60));c.drawRect(0,0,w,h,p);
   text(c,"SANTA",w/2f,h*.20f,58*s,Color.WHITE,Paint.Align.CENTER,true);text(c,"DASH",w/2f,h*.275f,68*s,0xffffd94d,Paint.Align.CENTER,true);
   text(c,"Collect presents. Deliver them",w/2f,h*.34f,20*s,Color.WHITE,Paint.Align.CENTER,false);text(c,"down the chimneys!",w/2f,h*.375f,20*s,Color.WHITE,Paint.Align.CENTER,false);
   pill(c,w*.16f,h*.56f,w*.84f,h*.635f,0xff7b3ff2);text(c,"▶  PLAY",w/2f,h*.608f,30*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,w*.16f,h*.66f,w*.84f,h*.725f,Color.argb(190,30,28,48));text(c,"🏆 LEADERBOARD",w/2f,h*.706f,23*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"Best  "+fmt(pref.getInt("best",0)),w/2f,h*.785f,21*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"Swipe to steer and fly • 60 seconds • 3 hearts",w/2f,h*.84f,16*s,Color.WHITE,Paint.Align.CENTER,false);}
  void panel(Canvas c,int w,int h,float top,float bot){p.setColor(Color.argb(238,24,22,38));c.drawRoundRect(new RectF(w*.045f,top,w*.955f,bot),34,34,p);}
  void drawPause(Canvas c,int w,int h){float s=w/390f;p.setColor(Color.argb(130,10,10,25));c.drawRect(0,0,w,h,p);panel(c,w,h,h*.30f,h*.72f);text(c,"PAUSED",w/2f,h*.39f,36*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,w*.16f,h*.45f,w*.84f,h*.525f,0xff7b3ff2);text(c,"RESUME",w/2f,h*.493f,25*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,w*.16f,h*.545f,w*.84f,h*.615f,Color.argb(255,55,52,75));text(c,"RETRY",w/2f,h*.59f,23*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"LOBBY",w/2f,h*.675f,22*s,Color.WHITE,Paint.Align.CENTER,true);}
  void drawOver(Canvas c,int w,int h){float s=w/390f;p.setColor(Color.argb(105,25,20,55));c.drawRect(0,0,w,h,p);panel(c,w,h,h*.29f,h*.82f);
   text(c,"🛷",w/2f,h*.405f,62*s,Color.WHITE,Paint.Align.CENTER,false);
   text(c,newBest?"#1 in your circle":"SANTA DASH",w/2f,h*.465f,31*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,w*.10f,h*.495f,w*.48f,h*.575f,0xff343244);pill(c,w*.52f,h*.495f,w*.90f,h*.575f,0xff343244);
   text(c,fmt(score),w*.29f,h*.535f,27*s,Color.WHITE,Paint.Align.CENTER,true);text(c,"SCORE",w*.29f,h*.562f,14*s,0xffcccccc,Paint.Align.CENTER,false);
   text(c,fmt((int)dist),w*.71f,h*.535f,27*s,Color.WHITE,Paint.Align.CENTER,true);text(c,"METRES",w*.71f,h*.562f,14*s,0xffcccccc,Paint.Align.CENTER,false);
   pill(c,w*.10f,h*.60f,w*.90f,h*.67f,0xff7b3ff2);text(c,"↻  RETRY",w/2f,h*.645f,27*s,Color.WHITE,Paint.Align.CENTER,true);
   pill(c,w*.10f,h*.69f,w*.90f,h*.755f,0xff201e30);text(c,"🏆 LEADERBOARD",w/2f,h*.732f,22*s,Color.WHITE,Paint.Align.CENTER,true);
   text(c,"LOBBY",w/2f,h*.80f,21*s,Color.WHITE,Paint.Align.CENTER,true);}
  void drawBoard(Canvas c,int w,int h){float s=w/390f;p.setColor(Color.argb(150,20,18,45));c.drawRect(0,0,w,h,p);panel(c,w,h,h*.20f,h*.82f);text(c,"🏆 LEADERBOARD",w/2f,h*.28f,30*s,Color.WHITE,Paint.Align.CENTER,true);
   String old=pref.getString("scores","");String[] a=old.length()==0?new String[0]:old.split(",");
   if(a.length==0)text(c,"No runs yet",w/2f,h*.42f,22*s,Color.WHITE,Paint.Align.CENTER,false);
   for(int i=0;i<a.length;i++){text(c,"#"+(i+1),w*.22f,h*(.38f+i*.075f),24*s,0xffffd94d,Paint.Align.CENTER,true);text(c,fmt(Integer.parseInt(a[i])),w*.62f,h*(.38f+i*.075f),24*s,Color.WHITE,Paint.Align.CENTER,true);}
   pill(c,w*.16f,h*.70f,w*.84f,h*.77f,0xff7b3ff2);text(c,"BACK",w/2f,h*.745f,25*s,Color.WHITE,Paint.Align.CENTER,true);}
  public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
   if(e.getAction()==MotionEvent.ACTION_DOWN){downX=lastX=x;downY=lastY=y;touching=true;
    if(state==LOBBY){if(y>h*.56f&&y<h*.635f)start();else if(y>h*.66f&&y<h*.725f)state=BOARD;}
    else if(state==BOARD){if(y>h*.70f&&y<h*.77f)state=LOBBY;}
    else if(state==OVER){if(y>h*.60f&&y<h*.67f)start();else if(y>h*.69f&&y<h*.755f)state=BOARD;else if(y>h*.76f&&y<h*.82f)state=LOBBY;}
    else if(state==PAUSE){if(y>h*.45f&&y<h*.525f)state=PLAY;else if(y>h*.545f&&y<h*.615f)start();else if(y>h*.63f&&y<h*.70f)state=LOBBY;}
    else if(state==PLAY){float s=w/390f;if(Math.hypot(x-42*s,y-92*s)<42*s)state=LOBBY;else if(Math.hypot(x-(w-42*s),y-92*s)<42*s)state=PAUSE;else joyActive=true;}
   }else if(e.getAction()==MotionEvent.ACTION_MOVE&&state==PLAY&&joyActive){joyX=clamp((x-downX)/(w*.22f),-1,1);joyY=clamp((y-downY)/(h*.16f),-1,1);}
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){touching=false;joyActive=false;joyX=0;joyY=0;}
   invalidate();return true;}
 }
}
