package dev.nova.menu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.List;
public final class HudEditorScreen extends Screen {
    private static final int GRID=8;
    private static final List<String> IDS=List.of("INFO","ARMOR","KEYS","EFFECTS","TARGET");
    private String dragging, selected="INFO";
    private int dx,dy;
    public HudEditorScreen(){super(Component.literal("NOVA HUD EDITOR"));}
    public boolean shouldPause(){return false;}
    private int anchorX(String id){return HudLayout.x(id,switch(id){case "EFFECTS"->width-6;case "TARGET"->width/2;case "KEYS"->width-82;default->8;});}
    private int top(String id){return HudLayout.y(id,switch(id){case "ARMOR"->height-76;case "KEYS"->height-78;case "TARGET"->height-54;default->6;});}
    private int left(String id){return id.equals("EFFECTS")?anchorX(id)-150:id.equals("TARGET")?anchorX(id)-62:anchorX(id);}
    private int bw(String id){return id.equals("INFO")?160:id.equals("ARMOR")?104:id.equals("KEYS")?86:id.equals("EFFECTS")?150:124;}
    private int bh(String id){return id.equals("INFO")?42:id.equals("ARMOR")?30:id.equals("KEYS")?64:id.equals("EFFECTS")?48:24;}
    public void render(GuiGraphics c,int mx,int my,float d){
        renderBackground(c,mx,my,d);
        for(int x=0;x<width;x+=GRID)c.fill(x,0,x+1,height,0x283F6078);
        for(int y=0;y<height;y+=GRID)c.fill(0,y,width,y+1,0x283F6078);
        c.fill(12,10,Math.min(width-12,500),58,0xE916202B);
        c.drawText(textRenderer,"NOVA / HUD EDITOR",22,18,0xFFF2F7FC,false);
        c.drawText(textRenderer,"DRAG  •  GRID 8PX  •  V HIDE/SHOW  •  R RESET  •  ESC CLOSE",22,36,0xFF9CB0C2,false);
        for(String id:IDS){
            int x=left(id),y=top(id),w=bw(id),h=bh(id);
            int fill=HudLayout.visible(id)?0xB91C2835:0xB9442525;
            c.fill(x,y,x+w,y+h,fill);
            c.fill(x,y,x+w,y+2,id.equals(selected)?0xFFFFD166:0xFF8CDBFF);
            c.drawText(textRenderer,id+(HudLayout.visible(id)?"":" (HIDDEN)"),x+7,y+8,0xFFF2F7FC,false);
            if(id.equals(selected)){c.fill(x,y,x+w,y+1,0xFFFFD166);c.fill(x,y+h-1,x+w,y+h,0xFFFFD166);}
        }
        super.render(c,mx,my,d);
    }
    public boolean mouseClicked(double x,double y,int b){
        if(b!=0)return super.mouseClicked(x,y,b);
        for(String id:IDS){int l=left(id),t=top(id);if(x>=l&&x<=l+bw(id)&&y>=t&&y<=t+bh(id)){selected=id;dragging=id;dx=(int)x-anchorX(id);dy=(int)y-top(id);return true;}}
        return true;
    }
    public boolean mouseDragged(double x,double y,int b,double sx,double sy){
        if(dragging!=null&&b==0){
            int ax=(int)Math.round((x-dx)/(double)GRID)*GRID;
            int ay=(int)Math.round((y-dy)/(double)GRID)*GRID;
            ax=Math.max(0,Math.min(width,ax)); ay=Math.max(0,Math.min(height,ay));
            HudLayout.move(dragging,ax,ay); return true;
        }
        return super.mouseDragged(x,y,b,sx,sy);
    }
    public boolean mouseReleased(double x,double y,int b){if(b==0){dragging=null;HudLayout.save();return true;}return super.mouseReleased(x,y,b);}
    public boolean keyPressed(int k,int s,int m){
        if(k==GLFW.GLFW_KEY_R){HudLayout.reset();return true;}
        if(k==GLFW.GLFW_KEY_V){HudLayout.toggleVisible(selected);return true;}
        if(k==GLFW.GLFW_KEY_ESCAPE){close();return true;}
        return super.keyPressed(k,s,m);
    }
}
