package com.jesse.santadash;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.os.*;import android.view.*;
import java.io.*;import java.util.*;
// Santa Dash v2 — sprites cut directly from Jesse's gameplay recording; gameplay matched to the video:
// wide open snow plain, swipe joystick steer+fly, presents up to 8, purple chimney beam delivery
// (TOO HIGH above the band), 60s, 3 hearts, score ~2/metre, zones, sparkle trail + tracks.
public class MainActivity extends Activity{
 protected void onCreate(Bundle b){super.onCreate(b);setContentView(new Game(this));}
 static class Obj{int type;float x,z,alt,seed,sz;boolean done;
  Obj(int t,float x,float z,float a,float s){type=t;this.x=x;this.z=z;alt=a;seed=(float)Math.random()*100;sz=s;}}
 static class Part{float x,y,vx,vy,life,max,sz;int col;}
 static class Game extends View{
  static final int LOBBY=0,PLAY=1,PAUSE=2,OVER=3,BOARD=4;
  static final int TREE=0,DECOR=1,ROCK=2,PRESENT=3,HOUSE=4;
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);Random rnd=new Random();
  ArrayList<Obj> objs=new ArrayList<Obj>();ArrayList<Part> parts=new ArrayList<Part>();
  HashMap<String,Bitmap> bmp=new HashMap<String,Bitmap>();
  Bitmap[] presents=new Bitmap[6];
  int state=LOBBY,score,gifts,hearts,zone,bonus;
  float px,pxCam,alt=.22f,dist,timeLeft,speed,bannerT,invuln,shake,anim,joyX,joyY,joyOx,joyOy,spawnAcc,houseAcc,flash;
  boolean joyActive,touched,newBest,bannerPurple,bannerGift;
  String banner="";long last;SharedPreferences pref;ToneGenerator tone;Context ctx;
  Game(Context c){super(c);ctx=c;pref=c.getSharedPreferences("santa",0);
   try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,35);}catch(Exception e){}
   String[] names={"sleigh","tree","tree_decor","house","rock","sleigh_icon","swipe_hint",
    "icon_star","icon_gift","icon_heart","snow","aurora"};
   for(String n:names)bmp.put(n,load(n));
   String[] pc={"green","red","pink","blue","gold","purple"};
   for(int i=0;i<6;i++)presents[i]=load("present_"+pc[i]);
   setFocusable(true);}
  Bitmap load(String n){try{InputStream in=ctx.getAssets().open(n+".png");
   Bitmap b=BitmapFactory.decodeStream(in);in.close();return b;}catch(Exception e){return null;}}
  void beep(int t){try{if(tone!=null)tone.startTone(t,90);}catch(Exception e){}}
  float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
  void start(){state=PLAY;score=0;bonus=0;gifts=0;hearts=3;zone=0;px=0;pxCam=0;alt=.22f;dist=0;
   timeLeft=60;speed=16;invuln=0;flash=0;objs.clear();parts.clear();spawnAcc=0;houseAcc=55;
   touched=false;newBest=false;showBanner("PRESENTS DOWN CHIMNEYS",3.2f,false,true);
   for(float z=18;z<150;z+=6)spawnRow(z);invalidate();}
  void showBanner(String t,float dur,boolean purple,boolean gift){
   banner=t;bannerT=dur;bannerPurple=purple;bannerGift=gift;}
  void spawnRow(float z){
   // forest walls both sides, like the video
   for(int s=-1;s<=1;s+=2){
    if(rnd.nextFloat()<.92f)objs.add(new Obj(TREE,s*(2.5f+rnd.nextFloat()*2.2f),z+rnd.nextFloat()*5,0,.85f+rnd.nextFloat()*.8f));
    if(rnd.nextFloat()<.55f)objs.add(new Obj(TREE,s*(3.6f+rnd.nextFloat()*2.4f),z+3+rnd.nextFloat()*5,0,1.1f+rnd.nextFloat()*.9f));}
   float r=rnd.nextFloat();
   if(r<.30f){ // present cluster / line at a flying height
    float cx=-2.2f+rnd.nextFloat()*4.4f,ca=.08f+rnd.nextFloat()*.72f;int n=1+rnd.nextInt(3);
    for(int i=0;i<n;i++)objs.add(new Obj(PRESENT,cx+(rnd.nextFloat()-.5f)*.7f,z+i*4.5f,
     clamp(ca+(rnd.nextFloat()-.5f)*.25f,.05f,.9f),.8f+rnd.nextFloat()*.45f));}
   else if(r<.46f)objs.add(new Obj(TREE,-2.3f+rnd.nextFloat()*4.6f,z,0,.8f+rnd.nextFloat()*.7f));
   else if(r<.56f)objs.add(new Obj(DECOR,-2.4f+rnd.nextFloat()*4.8f,z,0,.75f+rnd.nextFloat()*.5f));
   else if(r<.68f)objs.add(new Obj(ROCK,-2.4f+rnd.nextFloat()*4.8f,z,0,.8f+rnd.nextFloat()*.7f));
   else if(r<.76f)objs.add(new Obj(PRESENT,-2.4f+rnd.nextFloat()*4.8f,z,.06f+rnd.nextFloat()*.8f,.85f+rnd.nextFloat()*.4f));
  }
  void burst(float x,float y,int col,int n,float sp){for(int i=0;i<n;i++){Part q=new Part();
   q.x=x;q.y=y;float a=rnd.nextFloat()*6.283f,v=(.3f+rnd.nextFloat()*.7f)*sp;
   q.vx=(float)Math.cos(a)*v;q.vy=(float)Math.sin(a)*v-sp*.35f;q.max=q.life=.5f+rnd.nextFloat()*.7f;
   q.sz=2+rnd.nextFloat()*4;q.col=col;parts.add(q);}}
  void update(float dt){anim+=dt;
   for(Iterator<Part> it=parts.iterator();it.hasNext();){Part q=it.next();q.life-=dt;
    if(q.life<=0){it.remove();continue;}q.x+=q.vx*dt;q.y+=q.vy*dt;q.vy+=160*dt;}
   if(state==LOBBY){dist+=dt*7;pxCam=(float)Math.sin(anim*.25f)*.7f;
    spawnAcc+=dt*7;while(spawnAcc>6){spawnAcc-=6;spawnRow(150);}
    for(Iterator<Obj> it=objs.iterator();it.hasNext();){Obj o=it.next();o.z-=dt*7;if(o.z<-10)it.remove();}
    return;}
   if(state!=PLAY)return;
   timeLeft-=dt;if(timeLeft<=0){timeLeft=0;finish();return;}
   speed=Math.min(24f,16f+dist*.008f);dist+=speed*dt;score=(int)(dist*2)+bonus;
   px=clamp(px+joyX*dt*3.4f,-3.1f,3.1f);
   if(joyActive)alt=clamp(alt-joyY*dt*1.15f,0,1);
   else alt=clamp(alt+(.20f-alt)*dt*.35f,0,1); // settle to cruise height
   pxCam+=(px-pxCam)*Math.min(1,dt*3.2f);
   if(bannerT>0)bannerT-=dt;if(invuln>0)invuln-=dt;if(shake>0)shake-=dt;if(flash>0)flash-=dt;
   int z=dist<280?0:dist<560?1:dist<840?2:dist<1120?3:4;
   if(z!=zone){zone=z;String[] n={"PINE FOREST","FROZEN LAKE","VILLAGE LIGHTS","AURORA RIDGE","CANDY WOODS"};
    showBanner((z==1?"* ":"")+n[z],2.6f,false,false);}
   spawnAcc+=speed*dt;while(spawnAcc>6){spawnAcc-=6;spawnRow(150);}
   houseAcc-=speed*dt;if(houseAcc<=0){houseAcc=125+rnd.nextFloat()*55;
    objs.add(new Obj(HOUSE,-1.7f+rnd.nextFloat()*3.4f,152,0,1));}
   for(Iterator<Obj> it=objs.iterator();it.hasNext();){Obj o=it.next();o.z-=speed*dt;
    if(o.z<-12){it.remove();continue;}
    if(o.done||o.z>2.4f||o.z<-2.2f)continue;
    float dx=Math.abs(o.x-px);
    if(o.type==PRESENT&&dx<.55f&&Math.abs(o.alt-alt)<.40f){o.done=true;
     if(gifts<8){gifts++;bonus+=10;beep(ToneGenerator.TONE_PROP_BEEP);
      if(gifts==8)showBanner("SACK FULL",2.4f,true,true);}
     else showBanner("SACK FULL",1.4f,true,true);}
    else if(o.type==HOUSE){
     float chim=o.x+.62f;
     if(Math.abs(px-chim)<.60f&&gifts>0){
      if(alt>.86f)showBanner("TOO HIGH",1.6f,false,false);
      else if(alt>=.38f){o.done=true;bonus+=gifts*100;
       showBanner(gifts+" DELIVERED!",2.4f,true,true);gifts=0;
       beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);}
      else showBanner("TOO LOW",1.4f,false,false);}
     if(!o.done&&dx<1.05f&&alt<.42f)hit(o);}
    else if(o.type!=PRESENT&&dx<(o.type==ROCK?.48f:.42f)&&
      alt<(o.type==ROCK?.30f:o.type==DECOR?.62f:.72f))hit(o);
   }}
  void hit(Obj o){if(invuln>0)return;o.done=true;hearts--;invuln=1.7f;shake=.5f;flash=.35f;
   beep(ToneGenerator.TONE_PROP_NACK);
   if(hearts<=0){showBanner("CRASHED!",2,false,false);finish();}
   else showBanner(hearts==1?"LAST LIFE":"OUCH!",1.8f,false,false);}
  void finish(){if(state==OVER)return;state=OVER;score=(int)(dist*2)+bonus;
   int best=pref.getInt("best",0);newBest=score>best;
   SharedPreferences.Editor e=pref.edit();if(newBest)e.putInt("best",score);
   String old=pref.getString("scores","");ArrayList<Integer> a=new ArrayList<Integer>();
   if(old.length()>0)for(String s:old.split(","))try{a.add(Integer.parseInt(s));}catch(Exception ex){}
   a.add(score);Collections.sort(a,Collections.reverseOrder());
   StringBuilder sb=new StringBuilder();
   for(int i=0;i<Math.min(5,a.size());i++){if(i>0)sb.append(',');sb.append(a.get(i));}
   e.putString("scores",sb.toString());e.apply();}
  protected void onDraw(Canvas c){super.onDraw(c);long now=System.nanoTime();
   float dt=last==0?.016f:Math.min(.05f,(now-last)/1e9f);last=now;update(dt);
   int w=getWidth(),h=getHeight();drawWorld(c,w,h);
   if(state==PLAY||state==PAUSE)drawHud(c,w,h);
   if(state==LOBBY)drawLobby(c,w,h);if(state==PAUSE)drawPause(c,w,h);
   if(state==OVER)drawOver(c,w,h);if(state==BOARD)drawBoard(c,w,h);
   if(flash>0){p.setColor(Color.argb((int)(flash*260),255,40,50));c.drawRect(0,0,w,h,p);}
   postInvalidateOnAnimation();}
  float horizon(int h){return h*.295f;}
  float sc(Obj o){return 15f/(o.z+15f);}
  float projX(int w,Obj o){return w/2f+(o.x-pxCam)*w*.335f*sc(o);}
  float projY(int h,Obj o){float hz=horizon(h);
   return hz+(h*.90f-hz)*(1-sc(o))-o.alt*h*.34f*sc(o);}
  void drawBmp(Canvas c,Bitmap b,float cx,float bottom,float width,float alpha){
   if(b==null)return;float ht=width*b.getHeight()/b.getWidth();
   p.setAlpha((int)(255*alpha));
   c.drawBitmap(b,null,new RectF(cx-width/2,bottom-ht,cx+width/2,bottom),p);p.setAlpha(255);}
  void drawWorld(Canvas c,int w,int h){float hz=horizon(h);
   // sky: aurora photo strip over purple gradient
   for(int i=0;i<20;i++){float t=i/19f;
    p.setColor(Color.rgb((int)(118+38*t),(int)(122+42*t),(int)(208+30*t)));
    c.drawRect(0,hz*i/20,w,hz*(i+1)/20+2,p);}
   Bitmap aur=bmp.get("aurora");
   if(aur!=null){p.setAlpha(150);
    c.drawBitmap(aur,null,new RectF(-w*.1f-pxCam*w*.02f,0,w*1.1f-pxCam*w*.02f,hz*1.15f),p);p.setAlpha(255);}
   // distant forest line
   Bitmap tree=bmp.get("tree");
   for(int i=0;i<14;i++){float x=((i*173-(int)(pxCam*36))%(w+240)+w+240)%(w+240)-120;
    drawBmp(c,tree,x,hz+16,w*.16f,.5f);}
   // snow ground: real snow texture, scrolling
   p.setColor(0xffa9aef0);c.drawRect(0,hz,w,h,p);
   Bitmap snow=bmp.get("snow");
   if(snow!=null){p.setAlpha(165);int off=(int)((dist*9)%560);
    c.drawBitmap(snow,new Rect(0,off,1080,560),new RectF(0,hz,w,hz+(h-hz)*(560-off)/560f),p);
    if(off>0)c.drawBitmap(snow,new Rect(0,0,1080,off),
     new RectF(0,hz+(h-hz)*(560-off)/560f,w,h),p);
    p.setAlpha(255);}
   // zone ground tint
   int[] tint={0,0x2e7fd4ff,0x26ffb46b,0x2e63ffc8,0x2eff7fd4};
   if(zone>0){p.setColor(tint[zone]);c.drawRect(0,hz,w,h,p);}
   if(zone==1){p.setColor(Color.argb(70,210,240,255)); // frozen lake sheen
    for(int i=0;i<5;i++){float t=((i*.23f+dist*.004f)%1f);float y=hz+(h-hz)*t*t;
     c.drawOval(w*(.08f+i*.17f),y,w*(.55f+i*.1f),y+h*.035f,p);}}
   // world roll while steering, like the video camera
   c.save();c.rotate(-joyX*4.5f,w/2f,h*.62f);
   ArrayList<Obj> sorted=new ArrayList<Obj>(objs);
   Collections.sort(sorted,new Comparator<Obj>(){public int compare(Obj a,Obj b){
    return Float.compare(b.z,a.z);}});
   for(Obj o:sorted)if(!o.done&&o.z>0)drawObj(c,w,h,o);
   if(state!=LOBBY||true)drawSleigh(c,w,h);
   for(Obj o:sorted)if(!o.done&&o.z<=0)drawObj(c,w,h,o);
   c.restore();
   // sparkle particles + falling snow
   for(Part q:parts){p.setColor(q.col);p.setAlpha((int)(230*clamp(q.life/q.max,0,1)));
    c.drawCircle(q.x,q.y,q.sz,p);}
   p.setAlpha(255);p.setColor(Color.argb(165,255,255,255));
   for(int i=0;i<60;i++){float x=(i*83+anim*(14+i%18))%w;float y=(i*149+anim*(48+i%40))%h;
    c.drawCircle(x,y,1.6f+(i%3),p);}
  }
  void drawObj(Canvas c,int w,int h,Obj o){float x=projX(w,o),y=projY(h,o),s=sc(o);
   if(x<-w*.7f||x>w*1.7f)return;
   // soft shadow
   p.setColor(Color.argb(52,70,70,150));
   float shw=(o.type==HOUSE?w*.30f:w*.085f)*s*o.sz;
   c.drawOval(x-shw,y-4*s,x+shw,y+7*s,p);
   if(o.type==TREE)drawBmp(c,bmp.get("tree"),x,y,w*.30f*s*o.sz,1);
   else if(o.type==DECOR)drawBmp(c,bmp.get("tree_decor"),x,y,w*.24f*s*o.sz,1);
   else if(o.type==ROCK)drawBmp(c,bmp.get("rock"),x,y,w*.21f*s*o.sz,1);
   else if(o.type==PRESENT){float bob=(float)Math.sin(anim*2.6f+o.seed)*h*.008f*s;
    drawBmp(c,presents[(int)o.seed%6],x,y+bob,w*.115f*s*o.sz,1);}
   else if(o.type==HOUSE){float hw=w*.46f*s;
    // purple chimney beam
    float chimX=x+hw*.30f,beamW=hw*.30f;
    p.setColor(Color.argb(88,196,140,255));
    c.drawRect(chimX-beamW/2,0,chimX+beamW/2,y-hw*.62f,p);
    p.setColor(Color.argb(52,220,180,255));
    c.drawRect(chimX-beamW*.85f,0,chimX+beamW*.85f,y-hw*.62f,p);
    drawBmp(c,bmp.get("house"),x,y,hw,1);}
  }
  void drawSleigh(Canvas c,int w,int h){
   float x=w/2f+(px-pxCam)*w*.335f+(shake>0?(rnd.nextFloat()-.5f)*16:0);
   float ground=h*.70f,y=ground-alt*h*.32f+(float)Math.sin(anim*3.1f)*h*.004f;
   float sw=w*.305f;
   // pink glow + shadow
   p.setColor(Color.argb(58,255,120,200));c.drawOval(x-sw*.75f,y-sw*.62f,x+sw*.75f,y+sw*.1f,p);
   p.setColor(Color.argb(70,70,70,150));
   float sh=sw*(.62f-alt*.25f);c.drawOval(x-sh,ground+sw*.16f,x+sh,ground+sw*.30f,p);
   // tracks when low
   if(alt<.30f&&state==PLAY){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.012f);
    p.setColor(Color.argb((int)(120*(1-alt/.30f)),96,100,190));
    for(int sd=-1;sd<=1;sd+=2){Path pa=new Path();
     pa.moveTo(x+sd*sw*.30f,y+sw*.34f);
     pa.cubicTo(x+sd*sw*.42f-joyX*w*.05f,h*.82f,x+sd*sw*.55f-joyX*w*.10f,h*.93f,
      x+sd*sw*.66f-joyX*w*.14f,h*1.02f);c.drawPath(pa,p);}
    p.setStyle(Paint.Style.FILL);}
   // sparkle trail
   if(state==PLAY&&rnd.nextFloat()<.85f){Part q=new Part();
    q.x=x+(rnd.nextFloat()-.5f)*sw*.8f;q.y=y+sw*.30f;q.vx=(rnd.nextFloat()-.5f)*26-joyX*40;
    q.vy=55+rnd.nextFloat()*70;q.max=q.life=.55f+rnd.nextFloat()*.6f;
    q.sz=1.6f+rnd.nextFloat()*3.2f;q.col=0xffffffff;parts.add(q);}
   c.save();c.rotate(-joyX*17f,x,y);
   float alpha=(invuln>0&&((int)(anim*11)%2==0))?.45f:1f;
   drawBmp(c,bmp.get("sleigh"),x,y+sw*.42f,sw,alpha);
   // presents pile grows in the sleigh
   for(int i=0;i<gifts;i++){float gx=x-sw*.19f+(i%4)*sw*.125f;
    float gy=y-sw*.17f-(i/4)*sw*.12f;
    drawBmp(c,presents[i%6],gx,gy,sw*.145f,alpha);}
   c.restore();
   // tutorial hint + ghost joystick, like the opening of the video
   if(state==PLAY&&!touched&&dist<150){
    drawBmp(c,bmp.get("swipe_hint"),w*.27f,h*.80f,w*.42f,.95f);
    joystick(c,w/2f,h*.855f,0,0,w);}
   if(state==PLAY&&joyActive)joystick(c,joyOx,joyOy,joyX,joyY,w);
  }
  void joystick(Canvas c,float cx,float cy,float jx,float jy,int w){
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.011f);
   p.setColor(Color.argb(200,150,90,255));c.drawCircle(cx,cy,w*.155f,p);
   p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(185,150,90,255));
   c.drawCircle(cx+jx*w*.07f,cy+jy*w*.07f,w*.072f,p);}
  void text(Canvas c,String t,float x,float y,float sz,int col,Paint.Align a,boolean bold,boolean pixel){
   p.setColor(col);p.setTextSize(sz);p.setTextAlign(a);
   p.setTypeface(pixel?Typeface.create(Typeface.MONOSPACE,Typeface.BOLD):
    bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
   try{p.setLetterSpacing(pixel?.14f:0f);}catch(Exception e){}
   p.setShadowLayer(3,1,2,0x55000000);c.drawText(t,x,y,p);
   p.setShadowLayer(0,0,0,0);try{p.setLetterSpacing(0f);}catch(Exception e){}}
  void pill(Canvas c,float l,float t,float r,float b,int col){p.setColor(col);
   c.drawRoundRect(new RectF(l,t,r,b),(b-t)/2,(b-t)/2,p);}
  String fmt(int n){return String.format(Locale.US,"%,d",n);}
  void drawHud(Canvas c,int w,int h){float u=w/390f;
   p.setColor(Color.argb(140,40,40,66));
   c.drawCircle(34*u,86*u,22*u,p);c.drawCircle(w-34*u,86*u,22*u,p);
   text(c,"×",34*u,97*u,26*u,Color.WHITE,Paint.Align.CENTER,true,false);
   text(c,"❚❚",w-34*u,95*u,16*u,Color.WHITE,Paint.Align.CENTER,true,false);
   pill(c,62*u,60*u,w-62*u,112*u,Color.argb(148,48,50,78));
   int sec=(int)Math.ceil(timeLeft);
   text(c,String.format(Locale.US,"%d:%02d",sec/60,sec%60),94*u,94*u,16*u,Color.WHITE,Paint.Align.CENTER,true,true);
   drawBmp(c,bmp.get("icon_star"),140*u,98*u,23*u,1);
   text(c,fmt(score),176*u,94*u,15*u,Color.WHITE,Paint.Align.CENTER,true,true);
   drawBmp(c,bmp.get("icon_gift"),220*u,99*u,23*u,1);
   text(c,gifts+"/8",248*u,94*u,15*u,Color.WHITE,Paint.Align.CENTER,true,true);
   drawBmp(c,bmp.get("icon_heart"),282*u,98*u,23*u,1);
   text(c,""+hearts,305*u,94*u,15*u,Color.WHITE,Paint.Align.CENTER,true,true);
   p.setColor(Color.argb(90,255,255,255));
   for(float sx:new float[]{120,202,266})c.drawRect(sx*u,71*u,sx*u+1.5f,101*u,p);
   if(bannerT>0){boolean two=banner.startsWith("PRESENTS");
    float bw=Math.min(w*.94f,Math.max(190*u,banner.length()*15.5f*u+(bannerGift&&!two?44*u:24*u)));
    float bt=136*u,bb=two?206*u:190*u;
    pill(c,(w-bw)/2,bt,(w+bw)/2,bb,bannerPurple?0xf07b2ff2:Color.argb(168,46,44,74));
    float sz=Math.min(19*u,(bw-30*u)/(banner.length()*.80f));
    if(two){drawBmp(c,bmp.get("icon_gift"),w/2f,bt+34*u,27*u,1);
     text(c,banner,w/2f,bb-16*u,sz,Color.WHITE,Paint.Align.CENTER,true,true);}
    else{float tx=w/2f;
     if(bannerGift){drawBmp(c,bmp.get("icon_gift"),tx-bw/2+32*u,bb-13*u,27*u,1);tx+=17*u;}
     text(c,banner,tx,bb-18*u,sz,Color.WHITE,Paint.Align.CENTER,true,true);}}}
  void drawLobby(Canvas c,int w,int h){float u=w/390f;
   p.setColor(Color.argb(88,26,22,64));c.drawRect(0,0,w,h,p);
   drawBmp(c,bmp.get("sleigh_icon"),w/2f,h*.335f,w*.34f,1);
   text(c,"SANTA DASH",w/2f,h*.155f,44*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"Collect presents. Deliver them",w/2f,h*.395f,19*u,Color.WHITE,Paint.Align.CENTER,false,false);
   text(c,"down the chimneys!",w/2f,h*.43f,19*u,Color.WHITE,Paint.Align.CENTER,false,false);
   pill(c,w*.14f,h*.56f,w*.86f,h*.632f,0xff7b2ff2);
   text(c,"▶  PLAY",w/2f,h*.606f,27*u,Color.WHITE,Paint.Align.CENTER,true,true);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(Color.argb(200,255,255,255));
   c.drawRoundRect(new RectF(w*.14f,h*.655f,w*.86f,h*.722f),40,40,p);p.setStyle(Paint.Style.FILL);
   text(c,"LEADERBOARD",w/2f,h*.698f,21*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"Best  "+fmt(pref.getInt("best",0)),w/2f,h*.79f,20*u,Color.WHITE,Paint.Align.CENTER,true,false);
   text(c,"Swipe to steer and fly • 60 seconds • 3 hearts",w/2f,h*.845f,15*u,Color.WHITE,Paint.Align.CENTER,false,false);}
  void panel(Canvas c,int w,float top,float bot){p.setColor(Color.argb(242,22,20,36));
   c.drawRoundRect(new RectF(w*.045f,top,w*.955f,bot),36,36,p);}
  void drawPause(Canvas c,int w,int h){float u=w/390f;
   p.setColor(Color.argb(130,10,10,25));c.drawRect(0,0,w,h,p);
   panel(c,w,h*.30f,h*.72f);
   text(c,"PAUSED",w/2f,h*.39f,34*u,Color.WHITE,Paint.Align.CENTER,true,true);
   pill(c,w*.16f,h*.45f,w*.84f,h*.525f,0xff7b2ff2);
   text(c,"RESUME",w/2f,h*.493f,24*u,Color.WHITE,Paint.Align.CENTER,true,true);
   pill(c,w*.16f,h*.545f,w*.84f,h*.615f,0xff37344b);
   text(c,"RETRY",w/2f,h*.59f,22*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"LOBBY",w/2f,h*.675f,21*u,Color.WHITE,Paint.Align.CENTER,true,true);}
  void drawOver(Canvas c,int w,int h){float u=w/390f;
   p.setColor(Color.argb(96,25,20,55));c.drawRect(0,0,w,h,p);
   panel(c,w,h*.295f,h*.805f);
   drawBmp(c,bmp.get("sleigh_icon"),w/2f,h*.435f,w*.30f,1);
   text(c,newBest?"#1 in your circle":"SANTA DASH",w/2f,h*.485f,29*u,Color.WHITE,Paint.Align.CENTER,true,false);
   pill(c,w*.10f,h*.512f,w*.485f,h*.592f,0xff343244);
   pill(c,w*.515f,h*.512f,w*.90f,h*.592f,0xff343244);
   text(c,fmt(score),w*.292f,h*.552f,26*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"SCORE",w*.292f,h*.580f,13*u,0xffcccccc,Paint.Align.CENTER,false,false);
   text(c,fmt((int)dist),w*.707f,h*.552f,26*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"METRES",w*.707f,h*.580f,13*u,0xffcccccc,Paint.Align.CENTER,false,false);
   pill(c,w*.10f,h*.615f,w*.90f,h*.682f,0xff7b2ff2);
   text(c,"↻  RETRY",w/2f,h*.658f,25*u,Color.WHITE,Paint.Align.CENTER,true,true);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(Color.argb(190,255,255,255));
   c.drawRoundRect(new RectF(w*.10f,h*.698f,w*.90f,h*.760f),40,40,p);p.setStyle(Paint.Style.FILL);
   text(c,"🏆 LEADERBOARD",w/2f,h*.738f,21*u,Color.WHITE,Paint.Align.CENTER,true,true);
   text(c,"LOBBY",w/2f,h*.795f,20*u,Color.WHITE,Paint.Align.CENTER,true,true);}
  void drawBoard(Canvas c,int w,int h){float u=w/390f;
   p.setColor(Color.argb(150,20,18,45));c.drawRect(0,0,w,h,p);
   panel(c,w,h*.20f,h*.82f);
   text(c,"🏆 LEADERBOARD",w/2f,h*.28f,28*u,Color.WHITE,Paint.Align.CENTER,true,true);
   String old=pref.getString("scores","");String[] a=old.length()==0?new String[0]:old.split(",");
   if(a.length==0)text(c,"No runs yet",w/2f,h*.42f,21*u,Color.WHITE,Paint.Align.CENTER,false,false);
   for(int i=0;i<a.length;i++){
    text(c,"#"+(i+1),w*.24f,h*(.38f+i*.075f),23*u,0xffffd94d,Paint.Align.CENTER,true,true);
    text(c,fmt(Integer.parseInt(a[i])),w*.62f,h*(.38f+i*.075f),23*u,Color.WHITE,Paint.Align.CENTER,true,true);}
   pill(c,w*.16f,h*.70f,w*.84f,h*.77f,0xff7b2ff2);
   text(c,"BACK",w/2f,h*.745f,24*u,Color.WHITE,Paint.Align.CENTER,true,true);}
  public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
   if(e.getAction()==MotionEvent.ACTION_DOWN){
    if(state==LOBBY){if(y>h*.56f&&y<h*.632f)start();else if(y>h*.655f&&y<h*.722f)state=BOARD;}
    else if(state==BOARD){if(y>h*.70f&&y<h*.77f)state=LOBBY;}
    else if(state==OVER){if(y>h*.615f&&y<h*.682f)start();
     else if(y>h*.698f&&y<h*.760f)state=BOARD;else if(y>h*.762f&&y<h*.805f)state=LOBBY;}
    else if(state==PAUSE){if(y>h*.45f&&y<h*.525f)state=PLAY;
     else if(y>h*.545f&&y<h*.615f)start();else if(y>h*.63f&&y<h*.70f)state=LOBBY;}
    else if(state==PLAY){float u=w/390f;
     if(Math.hypot(x-34*u,y-86*u)<40*u)state=LOBBY;
     else if(Math.hypot(x-(w-34*u),y-86*u)<40*u)state=PAUSE;
     else{joyActive=true;touched=true;joyOx=x;joyOy=y;joyX=0;joyY=0;}}
   }else if(e.getAction()==MotionEvent.ACTION_MOVE&&state==PLAY&&joyActive){
    joyX=clamp((x-joyOx)/(w*.20f),-1,1);joyY=clamp((y-joyOy)/(h*.13f),-1,1);}
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
    joyActive=false;joyX=0;joyY=0;}
   invalidate();return true;}
 }
}
