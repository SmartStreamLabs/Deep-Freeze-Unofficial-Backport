package com.smartstreamlabs.deepfreeze.client;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.EquipmentSlot;

/** 26.4 baby armor proportions, and original 64x64 armor UV layout. */
final class BabyFrostbiteArmor extends HumanoidModel<net.minecraft.client.renderer.entity.state.ZombieRenderState> {
    private final java.util.List<ModelPart> parts;
    private final FrostbiteModel poseSource=new FrostbiteModel(FrostbiteModel.layer(true,0).bakeRoot());
    BabyFrostbiteArmor(ModelPart root){super(root);parts=java.util.List.of(body,leftArm,rightArm,leftLeg,rightLeg,hat,root.getChild("waist"));}
    protected Iterable<ModelPart> bodyParts(){return parts;}
    static LayerDefinition layer(EquipmentSlot slot){MeshDefinition mesh=new MeshDefinition();var root=mesh.getRoot();for(String p:new String[]{"head","hat","body","right_arm","left_arm","right_leg","left_leg","waist"})root.addOrReplaceChild(p,CubeListBuilder.create(),PartPose.ZERO);
        CubeDeformation g=new CubeDeformation(-0.1F,slot==EquipmentSlot.LEGS?0.3F:0.5F,0.3F);
        if(slot==EquipmentSlot.HEAD)root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-4.5F,-7,-4.5F,9,8,8,g),PartPose.offset(0,15,0));
        if(slot==EquipmentSlot.CHEST){
            root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,17).addBox(-3,-3,-1.5F,6,5,3,g),PartPose.offset(0,18,0));
            for(boolean left:new boolean[]{false,true})root.addOrReplaceChild(left?"left_arm":"right_arm",CubeListBuilder.create().texOffs(30,left?17:25).addBox(-1,0,-1.53F,2,5,3,g),PartPose.offset(left?3.5F:-3.5F,15.5F,0));
        }
        if(slot==EquipmentSlot.LEGS)root.addOrReplaceChild("waist",CubeListBuilder.create().texOffs(0,36).addBox(-3,-1.2F,-1.49F,5.9F,2,2.9F,g.extend(-0.1F)),PartPose.offset(0,19,0));
        if(slot==EquipmentSlot.LEGS||slot==EquipmentSlot.FEET)for(boolean left:new boolean[]{false,true}){
            var cubes=CubeListBuilder.create();if(slot==EquipmentSlot.LEGS)cubes.texOffs(18,left?24:17).addBox(left?-2:-1,-0.2F,-2,3,4,3,g.extend(-0.1F));
            var leg=root.addOrReplaceChild(left?"left_leg":"right_leg",cubes,PartPose.offset(left?1.5F:-1.5F,20,0.5F));
            if(slot==EquipmentSlot.FEET)leg.addOrReplaceChild("foot",CubeListBuilder.create().texOffs(0,left?25:29).mirror(!left).addBox(left?-2:-1,2.9F,-2,3,1,3,g),PartPose.ZERO);
        }
        root.getChild("head").addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void setupAnim(net.minecraft.client.renderer.entity.state.ZombieRenderState state){resetPose();poseSource.setupAnim(state);poseFrom(poseSource);}
    void poseFrom(FrostbiteModel model){ModelPart[] from={model.head,model.hat,model.body,model.leftArm,model.rightArm,model.leftLeg,model.rightLeg},to={head,hat,body,leftArm,rightArm,leftLeg,rightLeg};for(int i=0;i<from.length;i++){to[i].xRot=from[i].xRot;to[i].yRot=from[i].yRot;to[i].zRot=from[i].zRot;}}
}
