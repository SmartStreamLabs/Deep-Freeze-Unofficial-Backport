package com.smartstreamlabs.deepfreeze.client.startup;

import com.mojang.logging.LogUtils;
import com.smartstreamlabs.deepfreeze.common.IncompatibilityPolicy;
import java.awt.image.DataBufferInt;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.EarlyLoadingScreenController;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL32C.*;

/** Takes ownership of Forge's early GLFW window using its normal handoff API.
 * Runs on the launch thread before Minecraft exists. The only possible outcome
 * is closing this window and returning from Main.main; no main menu is created. */
public final class IncompatibilityWindow {
    public static void show() {
        // The handoff's fourth supplier is a monitor handle, not a window factory.
        // NoVizFallback creates the window itself when early display is disabled.
        glfwInit();glfwDefaultWindowHints();glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR,3);glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR,2);
        glfwWindowHint(GLFW_OPENGL_PROFILE,GLFW_OPENGL_CORE_PROFILE);glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT,GLFW_TRUE);
        var early = EarlyLoadingScreenController.current();
        long window=early!=null?early.takeOverGlfwWindow():glfwCreateWindow(1000,500,IncompatibilityPolicy.MOD_NAME+" — "+IncompatibilityPolicy.TITLE,0L,0L);
        if(window==0L)throw new IllegalStateException("Unable to create incompatibility warning window");
        glfwSetWindowTitle(window,IncompatibilityPolicy.MOD_NAME+" — "+IncompatibilityPolicy.TITLE);
        glfwMakeContextCurrent(window);GL.createCapabilities();
        glfwSetWindowSizeLimits(window,480,280,GLFW_DONT_CARE,GLFW_DONT_CARE);
        glfwSetWindowSize(window,1000,500);glfwShowWindow(window);glfwFocusWindow(window);
        int guiScale=guiScale();
        int vertex=shader(GL_VERTEX_SHADER,"""
            #version 150
            out vec2 uv;
            void main(){vec2 p=gl_VertexID==0?vec2(-1,-1):(gl_VertexID==1?vec2(3,-1):vec2(-1,3));
            uv=vec2((p.x+1)*0.5,1-(p.y+1)*0.5);gl_Position=vec4(p,0,1);}
            """);
        int fragment=shader(GL_FRAGMENT_SHADER,"""
            #version 150
            uniform sampler2D canvas;
            in vec2 uv;out vec4 color;
            void main(){color=texture(canvas,uv);}
            """);
        int program=glCreateProgram();glAttachShader(program,vertex);glAttachShader(program,fragment);glLinkProgram(program);
        if(glGetProgrami(program,GL_LINK_STATUS)==GL_FALSE)throw new IllegalStateException("Cannot link incompatibility screen shader: "+glGetProgramInfoLog(program));
        glDeleteShader(vertex);glDeleteShader(fragment);
        int vao=glGenVertexArrays(),texture=glGenTextures();
        glBindVertexArray(vao);glUseProgram(program);glUniform1i(glGetUniformLocation(program,"canvas"),0);
        glActiveTexture(GL_TEXTURE0);glBindTexture(GL_TEXTURE_2D,texture);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
        glBindFramebuffer(GL_FRAMEBUFFER,0);glDisable(GL_BLEND);glDisable(GL_DEPTH_TEST);glDisable(GL_CULL_FACE);glDisable(GL_SCISSOR_TEST);
        // FML's font upload leaves GL_UNPACK_ROW_LENGTH set (151 observed).
        // Our tightly packed full-window canvas needs its own pixel layout.
        glPixelStorei(GL_UNPACK_ALIGNMENT,4);
        glPixelStorei(GL_UNPACK_ROW_LENGTH,0);glPixelStorei(GL_UNPACK_SKIP_ROWS,0);glPixelStorei(GL_UNPACK_SKIP_PIXELS,0);
        final boolean[] dirty={true};final IncompatibilityView[] view={null};final boolean[] hover={false};
        int[] ww={0},wh={0},fw={0},fh={0};double[] mx={0},my={0};
        glfwSetFramebufferSizeCallback(window,(w,x,y)->dirty[0]=true);
        glfwSetWindowRefreshCallback(window,w->dirty[0]=true);
        glfwSetCursorPosCallback(window,(w,x,y)->{
            glfwGetWindowSize(w,ww,wh);glfwGetFramebufferSize(w,fw,fh);
            boolean next=view[0]!=null&&view[0].buttonContains(x*fw[0]/Math.max(1,ww[0]),y*fh[0]/Math.max(1,wh[0]));
            if(next!=hover[0]){hover[0]=next;dirty[0]=true;}
        });
        glfwSetMouseButtonCallback(window,(w,button,action,mods)->{
            if(button==GLFW_MOUSE_BUTTON_LEFT&&action==GLFW_RELEASE&&hover[0])glfwSetWindowShouldClose(w,true);
        });
        glfwSetKeyCallback(window,(w,key,scan,action,mods)->{
            if(action==GLFW_PRESS&&(key==GLFW_KEY_ENTER||key==GLFW_KEY_KP_ENTER||key==GLFW_KEY_SPACE))glfwSetWindowShouldClose(w,true);
            // Escape has no navigation destination; no menu/world/connect path exists.
        });
        LogUtils.getLogger().info("DEEPFREEZE_CUSTOM_INCOMPATIBILITY_SCREEN ready; Minecraft initialization has not started");
        try {
            while(!glfwWindowShouldClose(window)) {
                if(dirty[0]) {
                    dirty[0]=false;glfwGetFramebufferSize(window,fw,fh);glfwGetWindowSize(window,ww,wh);
                    if(fw[0]>0&&fh[0]>0) {
                        view[0]=new IncompatibilityView(fw[0],fh[0],guiScale);
                        glfwGetCursorPos(window,mx,my);hover[0]=view[0].buttonContains(mx[0]*fw[0]/Math.max(1,ww[0]),my[0]*fh[0]/Math.max(1,wh[0]));
                        var image=view[0].paint(fw[0],fh[0],hover[0]);
                        ByteBuffer pixels=MemoryUtil.memAlloc(fw[0]*fh[0]*4);
                        try {
                            pixels.asIntBuffer().put(((DataBufferInt)image.getRaster().getDataBuffer()).getData());
                            glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,fw[0],fh[0],0,GL_BGRA,GL_UNSIGNED_BYTE,pixels);
                        } finally {MemoryUtil.memFree(pixels);image.flush();}
                        glViewport(0,0,fw[0],fh[0]);glDrawArrays(GL_TRIANGLES,0,3);glfwSwapBuffers(window);
                    }
                }
                glfwWaitEvents();
            }
        } finally {
            glDeleteTextures(texture);glDeleteVertexArrays(vao);glDeleteProgram(program);
            Callbacks.glfwFreeCallbacks(window);glfwDestroyWindow(window);GL.setCapabilities(null);glfwTerminate();
        }
    }
    private static int shader(int type,String source) {
        int shader=glCreateShader(type);glShaderSource(shader,source);glCompileShader(shader);
        if(glGetShaderi(shader,GL_COMPILE_STATUS)==GL_FALSE)throw new IllegalStateException("Cannot compile incompatibility screen shader: "+glGetShaderInfoLog(shader));return shader;
    }
    private static int guiScale() {
        // Options are not initialized at this stage. Read only the existing user's
        // scale preference once; never create or change an options/config file.
        var path=FMLPaths.GAMEDIR.get().resolve("options.txt");
        if(Files.isRegularFile(path))try(var lines=Files.lines(path)) {
            return lines.filter(s->s.startsWith("guiScale:")).map(s->s.substring(9)).mapToInt(Integer::parseInt).findFirst().orElse(0);
        } catch(java.io.IOException|NumberFormatException ignored) {return 0;}
        return 0;
    }
    private IncompatibilityWindow(){}
}
