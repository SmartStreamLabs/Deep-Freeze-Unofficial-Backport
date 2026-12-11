// Main is reached after loader discovery, but before Minecraft/mod construction.
// Only this startup invocation is inspected; no tick/render/gameplay hook exists.
function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var I=Java.type('org.objectweb.asm.tree.InsnList');
    var C=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var J=Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var L=Java.type('org.objectweb.asm.tree.LabelNode');
    var N=Java.type('org.objectweb.asm.tree.InsnNode');
    function guard(side) {
        return function(method) {
            var next=new L(),code=new I();
            code.add(new C(O.INVOKESTATIC,'com/smartstreamlabs/deepfreeze/forge/IncompatibleMods',side,'()Z',false));
            code.add(new J(O.IFEQ,next));code.add(new N(O.RETURN));code.add(next);
            method.instructions.insert(code);return method;
        };
    }
    return {
        'deepfreeze_client_preflight': {target:{type:'METHOD',class:'net.minecraft.client.main.Main',methodName:'main',methodDesc:'([Ljava/lang/String;)V'},transformer:guard('client')},
        'deepfreeze_server_preflight': {target:{type:'METHOD',class:'net.minecraft.server.Main',methodName:'main',methodDesc:'([Ljava/lang/String;)V'},transformer:guard('server')}
    };
}
