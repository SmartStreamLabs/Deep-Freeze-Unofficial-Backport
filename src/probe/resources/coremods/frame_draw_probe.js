function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 return {'dynamic_draw_count':{target:{type:'CLASS',name:'net.minecraft.client.renderer.RenderType'},transformer:function(clazz){
  var count=0;
  for(var mi=0;mi<clazz.methods.size();mi++){var m=clazz.methods.get(mi);if(m.desc!=='(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lcom/mojang/blaze3d/vertex/VertexSorting;)V')continue;
   var nodes=m.instructions.toArray();for(var i=0;i<nodes.length;i++){var n=nodes[i];if(n.getOpcode()===O.INVOKESTATIC&&n.owner==='com/mojang/blaze3d/vertex/BufferUploader'&&n.desc==='(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V'){m.instructions.insertBefore(n,new Call(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/probe/RenderProbeCounters','submitted','()V',false));count++;}}
  }
  if(count!==1)throw new Error('QA expected one RenderType dynamic submission, got '+count);return clazz;
 }}};
}
