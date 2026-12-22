package ru.fireplacetv;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/**
 * Lightweight animated fireplace prototype.
 * The final photorealistic mode will use seamless locally stored 1080p fire footage.
 */
public class FireplaceView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(7);
    private final int[] emberX = new int[55], emberY = new int[55];
    private final float[] emberSpeed = new float[55], emberSize = new float[55];
    private long start = System.currentTimeMillis();
    private final float density;
    private Bitmap vignette;

    public FireplaceView(Context c) {
        super(c);
        density = getResources().getDisplayMetrics().density;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        for (int i=0;i<emberX.length;i++) resetEmber(i, 1080);
    }

    private void resetEmber(int i, int h) {
        emberX[i] = 330 + random.nextInt(420);
        emberY[i] = h + random.nextInt(500);
        emberSpeed[i] = 1.1f + random.nextFloat()*2.5f;
        emberSize[i] = 1f + random.nextFloat()*2.2f;
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w=getWidth(), h=getHeight();
        if (w==0 || h==0) return;
        float sx=w/1920f, sy=h/1080f;
        c.save(); c.scale(sx,sy);
        long now=System.currentTimeMillis();
        float t=(now-start)/1000f;

        // Deep, dark room; all light comes from the fire opening.
        c.drawColor(Color.rgb(8,7,7));
        p.setShader(new RadialGradient(960,760,850,
            new int[]{0xff24100a,0xff100b09,0xff080707},
            new float[]{0f,.48f,1f}, Shader.TileMode.CLAMP));
        c.drawRect(0,0,1920,1080,p); p.setShader(null);

        // Fireplace surround: dark stone and subtle warm edge highlights.
        p.setColor(0xff171717); c.drawRoundRect(285,225,1635,1000,18,18,p);
        p.setShader(new LinearGradient(300,230,1600,990,
            new int[]{0xff393431,0xff171615,0xff292522},null,Shader.TileMode.CLAMP));
        c.drawRoundRect(315,250,1605,980,10,10,p); p.setShader(null);
        p.setColor(0xff090909); c.drawRect(420,340,1500,930,p);

        // Firebox glow.
        float pulse=(float)Math.sin(t*2.1)*.045f+(float)Math.sin(t*.73)*.035f;
        p.setShader(new RadialGradient(960,800,680,
            new int[]{0x99ff6a16,0x44d52b08,0x00000000},null,Shader.TileMode.CLAMP));
        c.drawRect(340,300,1580,1080,p); p.setShader(null);

        // Rear fire bed and layered tongues of flame.
        p.setShader(new LinearGradient(0,560,0,950,
            new int[]{0x00ff3b00,0x99f04a08,0xffff8a16,0xff351008},null,Shader.TileMode.CLAMP));
        c.drawOval(470,650,1450,1000,p); p.setShader(null);

        for (int layer=0;layer<5;layer++) {
            for (int i=0;i<15;i++) {
                float x=490+i*66+(float)Math.sin(t*(1.1f+i*.07f)+i*2+layer)*18;
                float height=(210+layer*42)*(0.65f+(float)Math.sin(t*2.4f+i*1.7f+layer)*.22f);
                float width=34+layer*9;
                float base=875-layer*8;
                Path flame=new Path();
                flame.moveTo(x-width,base);
                flame.cubicTo(x-width*1.15f,base-height*.38f,
                    x+width*.65f,base-height*.72f,
                    x+(float)Math.sin(t*3+i)*12,base-height);
                flame.cubicTo(x+width*1.1f,base-height*.55f,
                    x+width*.85f,base-height*.2f,x+width,base);
                flame.close();
                int color;
                if(layer==0) color=0xffff3c05;
                else if(layer==1) color=0xffff7a08;
                else if(layer==2) color=0xffffb321;
                else if(layer==3) color=0xffffe06a;
                else color=0xfffff1b0;
                p.setColor(color); p.setAlpha(190-layer*23);
                p.setMaskFilter(new BlurMaskFilter(7+layer*2,BlurMaskFilter.Blur.NORMAL));
                c.drawPath(flame,p); p.setMaskFilter(null);
            }
        }

        // Burning logs in front of the flame.
        p.setShadowLayer(25,0,0,0xffff4a08);
        p.setColor(0xff21120d);
        c.drawRoundRect(560,840,1370,915,35,35,p);
        c.drawRoundRect(620,790,1300,875,30,30,p);
        p.clearShadowLayer();
        p.setShader(new LinearGradient(0,790,0,910,
            new int[]{0xff5d3420,0xff24130e,0xff080606},null,Shader.TileMode.CLAMP));
        c.drawRoundRect(620,790,1300,875,30,30,p); p.setShader(null);
        p.setColor(0xffff6a16); p.setStrokeWidth(5);
        c.drawLine(680,824,1220,824,p);

        // Floating embers.
        for(int i=0;i<emberX.length;i++) {
            emberY[i]-=Math.max(1,(int)(emberSpeed[i]*(1+Math.sin(t+i)*.3f)));
            emberX[i]+=(int)(Math.sin(t*1.7+i)*1.4);
            if(emberY[i]<390) resetEmber(i,h);
            p.setColor((i%3==0)?0xffffd36a:0xffff6a16);
            p.setAlpha(100+random.nextInt(130));
            c.drawCircle(emberX[i],emberY[i],emberSize[i],p);
        }

        // Darken edges to sell the recessed firebox.
        p.setShader(new RadialGradient(960,680,820,
            new int[]{0x00000000,0x55000000,0xdd000000},new float[]{.45f,.78f,1f},Shader.TileMode.CLAMP));
        c.drawRect(0,0,1920,1080,p); p.setShader(null);
        c.restore();
        postInvalidateDelayed(33);
    }
}
