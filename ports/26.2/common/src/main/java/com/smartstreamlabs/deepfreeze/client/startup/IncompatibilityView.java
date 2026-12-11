package com.smartstreamlabs.deepfreeze.client.startup;

import com.smartstreamlabs.deepfreeze.common.IncompatibilityPolicy;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** Loader-independent early view. System logical fonts only; no Minecraft assets.
 * Rasterized only when resized, exposed, or the button's hover state changes. */
public final class IncompatibilityView {
    private static final double PANEL_W=766,PANEL_H=330;
    private final double scale,left,top;
    public IncompatibilityView(int width,int height,int guiScale) {
        double fit=Math.min((width-32.0)/PANEL_W,(height-20.0)/PANEL_H);
        double desired=guiScale<=0?Math.min(width/805.0,height/350.0):guiScale/2.0;
        scale=Math.max(.1,Math.min(fit,Math.max(.65,desired)));
        left=(width-PANEL_W*scale)/2;top=(height-PANEL_H*scale)/2;
    }
    public boolean buttonContains(double x,double y) {
        return x>=left+20*scale&&x<=left+746*scale&&y>=top+232*scale&&y<=top+276*scale;
    }
    public BufferedImage paint(int width,int height,boolean hover) {
        BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();
        try {
            g.setColor(Color.BLACK);g.fillRect(0,0,width,height);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.translate(left,top);g.scale(scale,scale);
            g.setColor(new Color(24,24,24));g.fillRoundRect(0,0,766,330,16,16);
            Font title=new Font(Font.SANS_SERIF,Font.BOLD,20);g.setFont(title);
            int tw=g.getFontMetrics().stringWidth(IncompatibilityPolicy.TITLE);
            double tx=(PANEL_W-(tw+30))/2;
            Path2D triangle=new Path2D.Double();triangle.moveTo(tx+10,25);triangle.lineTo(tx,43);triangle.lineTo(tx+20,43);triangle.closePath();
            g.setColor(new Color(255,191,74));g.fill(triangle);
            g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13));g.setColor(new Color(71,49,10));g.drawString("!",(float)tx+8,40);
            g.setFont(title);g.setColor(new Color(255,78,78));g.drawString(IncompatibilityPolicy.TITLE,(float)tx+30,42);
            text(g,IncompatibilityPolicy.MOD_NAME,82,16,true,new Color(238,238,238));
            text(g,IncompatibilityPolicy.NOTIFICATION,124,16,false,new Color(255,73,73));
            text(g,IncompatibilityPolicy.EXPLANATION,168,15,false,new Color(238,238,238));
            text(g,IncompatibilityPolicy.INSTRUCTIONS,210,15,true,new Color(238,238,238));
            g.setColor(new Color(hover?88:65,hover?88:65,hover?88:65));g.fill(new Rectangle2D.Double(20,232,726,44));
            g.setColor(new Color(hover?210:145,hover?210:145,hover?210:145));g.draw(new Rectangle2D.Double(20,232,726,44));
            text(g,IncompatibilityPolicy.EXIT,260,15,false,Color.WHITE);
            text(g,IncompatibilityPolicy.FOOTER,307,14,false,new Color(205,205,205));
        } finally {g.dispose();}
        return image;
    }
    private static void text(Graphics2D g,String value,int y,int size,boolean bold,Color color) {
        g.setFont(new Font(Font.SANS_SERIF,bold?Font.BOLD:Font.PLAIN,size));g.setColor(color);
        g.drawString(value,(float)((PANEL_W-g.getFontMetrics().stringWidth(value))/2),y);
    }
}
