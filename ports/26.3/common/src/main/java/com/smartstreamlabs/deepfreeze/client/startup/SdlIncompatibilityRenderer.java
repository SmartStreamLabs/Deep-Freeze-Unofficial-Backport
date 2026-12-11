package com.smartstreamlabs.deepfreeze.client.startup;

import com.mojang.logging.LogUtils;
import com.smartstreamlabs.deepfreeze.common.IncompatibilityPolicy;
import java.awt.image.DataBufferInt;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_Texture;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLVideo.*;
import static org.lwjgl.sdl.SDLRender.*;
import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLKeycode.*;
import static org.lwjgl.sdl.SDLMouse.*;
import static org.lwjgl.sdl.SDLPixels.*;
import static org.lwjgl.sdl.SDLError.*;

/** Native 26.3 SDL window adapter for the unchanged early warning canvas.
 * It runs only on the rejected startup path, before game initialization.
 * No frame loop, game renderer, assets or registry initialization is needed. */
public final class SdlIncompatibilityRenderer {
    public static void show(int guiScale) {
        if (!SDL_Init(SDL_INIT_VIDEO)) throw new IllegalStateException("Cannot initialize warning window: " + SDL_GetError());
        long window=0,renderer=0; SDL_Texture texture=null;
        try (var stack=MemoryStack.stackPush(); var event=SDL_Event.malloc()) {
            window=SDL_CreateWindow(IncompatibilityPolicy.MOD_NAME+" — "+IncompatibilityPolicy.TITLE,
                    1000,500,SDL_WINDOW_RESIZABLE|SDL_WINDOW_HIGH_PIXEL_DENSITY);
            if(window==0) throw new IllegalStateException("Cannot create warning window: "+SDL_GetError());
            SDL_SetWindowMinimumSize(window,480,280);
            SDL_SetWindowPosition(window,SDL_WINDOWPOS_CENTERED,SDL_WINDOWPOS_CENTERED);
            // SDL accepts NULL for automatic renderer selection; the LWJGL
            // CharSequence overload encodes its argument without a null check.
            renderer=nSDL_CreateRenderer(window,MemoryUtil.NULL);
            if(renderer==0) throw new IllegalStateException("Cannot create warning renderer: "+SDL_GetError());
            var fw=stack.ints(0);var fh=stack.ints(0);var ww=stack.ints(0);var wh=stack.ints(0);
            boolean running=true,dirty=true,hover=false;int tw=0,th=0;
            IncompatibilityView view=null;
            LogUtils.getLogger().info("DEEPFREEZE_CUSTOM_INCOMPATIBILITY_SCREEN ready; Minecraft initialization has not started");
            while(running) {
                if(dirty) {
                    dirty=false;
                    SDL_GetRenderOutputSize(renderer,fw,fh);SDL_GetWindowSize(window,ww,wh);
                    int w=fw.get(0),h=fh.get(0);
                    if(w>0&&h>0) {
                        if(texture==null||tw!=w||th!=h) {
                            if(texture!=null)SDL_DestroyTexture(texture);
                            texture=SDL_CreateTexture(renderer,SDL_PIXELFORMAT_ARGB8888,SDL_TEXTUREACCESS_STREAMING,w,h);
                            if(texture==null)throw new IllegalStateException("Cannot create warning canvas: "+SDL_GetError());
                            tw=w;th=h;
                        }
                        view=new IncompatibilityView(w,h,guiScale);
                        var canvas=view.paint(w,h,hover);var pixels=MemoryUtil.memAlloc(w*h*4);
                        try {
                            pixels.asIntBuffer().put(((DataBufferInt)canvas.getRaster().getDataBuffer()).getData());
                            if(!SDL_UpdateTexture(texture,null,pixels,w*4))throw new IllegalStateException("Cannot upload warning canvas: "+SDL_GetError());
                        } finally {MemoryUtil.memFree(pixels);canvas.flush();}
                        SDL_SetRenderDrawColor(renderer,(byte)0,(byte)0,(byte)0,(byte)255);
                        SDL_RenderClear(renderer);SDL_RenderTexture(renderer,texture,null,null);SDL_RenderPresent(renderer);
                    }
                }
                // Block until actual input/exposure; no polling or idle redraw.
                if(!SDL_WaitEvent(event))break;
                switch(event.type()) {
                    case SDL_EVENT_QUIT,SDL_EVENT_WINDOW_CLOSE_REQUESTED -> running=false;
                    case SDL_EVENT_WINDOW_EXPOSED,SDL_EVENT_WINDOW_PIXEL_SIZE_CHANGED,
                            SDL_EVENT_WINDOW_RESIZED,SDL_EVENT_WINDOW_RESTORED -> dirty=true;
                    case SDL_EVENT_MOUSE_MOTION -> {
                        boolean next=view!=null&&view.buttonContains(event.motion().x()*fw.get(0)/Math.max(1,ww.get(0)),event.motion().y()*fh.get(0)/Math.max(1,wh.get(0)));
                        if(next!=hover){hover=next;dirty=true;}
                    }
                    case SDL_EVENT_MOUSE_BUTTON_UP -> {
                        if(event.button().button()==SDL_BUTTON_LEFT&&view!=null&&view.buttonContains(
                                event.button().x()*fw.get(0)/Math.max(1,ww.get(0)),event.button().y()*fh.get(0)/Math.max(1,wh.get(0))))running=false;
                    }
                    case SDL_EVENT_KEY_DOWN -> {
                        int key=event.key().key();
                        if(key==SDLK_RETURN||key==SDLK_KP_ENTER||key==SDLK_SPACE)running=false;
                        // Escape cannot reach a menu, world or connection screen.
                    }
                    default -> {}
                }
            }
        } finally {
            if(texture!=null)SDL_DestroyTexture(texture);
            if(renderer!=0)SDL_DestroyRenderer(renderer);
            if(window!=0)SDL_DestroyWindow(window);
            SDL_QuitSubSystem(SDL_INIT_VIDEO);
        }
    }
    private SdlIncompatibilityRenderer() {}
}
