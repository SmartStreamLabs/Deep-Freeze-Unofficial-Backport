function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes'),A=Java.type('net.minecraftforge.coremod.api.ASMAPI');
 var Field=Java.type('org.objectweb.asm.tree.FieldNode'),List=Java.type('org.objectweb.asm.tree.InsnList'),Load=Java.type('org.objectweb.asm.tree.VarInsnNode'),Insn=Java.type('org.objectweb.asm.tree.InsnNode'),Get=Java.type('org.objectweb.asm.tree.FieldInsnNode'),Jump=Java.type('org.objectweb.asm.tree.JumpInsnNode'),Label=Java.type('org.objectweb.asm.tree.LabelNode'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 return {
  'ice_climate_parameter_distance':{target:{type:'CLASS',name:'net.minecraft.world.level.biome.Climate$Parameter'},transformer:function(c){
   c.fields.add(new Field(O.ACC_PUBLIC|O.ACC_SYNTHETIC,'deepfreeze$halfOpen','Z',null,null));var count=0;
   for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(m.desc==='(J)J'&&(m.name==='distance'||m.name==='m_186825_'||m.name===A.mapMethod('m_186825_'))){
    var code=new List(),original=new Label(),below=new Label(),owner='net/minecraft/world/level/biome/Climate$Parameter';
    code.add(new Load(O.ALOAD,0));code.add(new Get(O.GETFIELD,owner,'deepfreeze$halfOpen','Z'));code.add(new Jump(O.IFEQ,original));
    code.add(new Load(O.LLOAD,1));code.add(new Load(O.ALOAD,0));code.add(new Get(O.GETFIELD,owner,A.mapField('f_186814_'),'J'));code.add(new Insn(O.LSUB));code.add(new Insn(O.LCONST_1));code.add(new Insn(O.LADD));code.add(new Load(O.LSTORE,3));
    code.add(new Load(O.LLOAD,3));code.add(new Insn(O.LCONST_0));code.add(new Insn(O.LCMP));code.add(new Jump(O.IFLE,below));code.add(new Load(O.LLOAD,3));code.add(new Insn(O.LRETURN));code.add(below);
    code.add(new Load(O.ALOAD,0));code.add(new Get(O.GETFIELD,owner,A.mapField('f_186813_'),'J'));code.add(new Load(O.LLOAD,1));code.add(new Insn(O.LSUB));code.add(new Insn(O.LCONST_0));code.add(new Call(O.INVOKESTATIC,'java/lang/Math','max','(JJ)J',false));code.add(new Insn(O.LRETURN));code.add(original);
    m.instructions.insert(code);count++;
   }}if(count!==1)throw new Error('Deep Freeze expected exactly one climate distance method, got '+count);return c;
  }}
 };
}
