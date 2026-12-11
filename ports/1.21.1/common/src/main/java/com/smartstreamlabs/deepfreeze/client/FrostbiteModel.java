package com.smartstreamlabs.deepfreeze.client;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

/** Geometry dimensions/UV placements are measured facts; meshes use vanilla builders. */
public final class FrostbiteModel extends ZombieModel<Frostbite> {
    public FrostbiteModel(ModelPart root){super(root);}
    public static LayerDefinition layer(boolean baby,float inflate){
        CubeDeformation deformation=new CubeDeformation(inflate);
        MeshDefinition mesh=HumanoidModel.createMesh(deformation,0);PartDefinition root=mesh.getRoot();
        if(!baby){
            root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(32,48).addBox(-1,-2,-2,4,12,4,deformation),PartPose.offset(5,2,0));
            root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(16,48).addBox(-2,0,-2,4,12,4,deformation),PartPose.offset(1.9F,12,0));
        }else{
            root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(3,3).addBox(-3,-6.25F,-3,6,6,6).texOffs(35,3).addBox(-3,-6.15F,-3,6,6,6,new CubeDeformation(0.25F)),PartPose.offset(0,15.25F,0));
            root.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
            root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(16,16).addBox(-2,-2.5F,-1,4,5,2,deformation),PartPose.offset(0,17.5F,0));
            String[] parts={"right_arm","left_arm","right_leg","left_leg"};int[] u={36,28,8,0};
            for(int i=0;i<4;i++){boolean arm=i<2;root.addOrReplaceChild(parts[i],CubeListBuilder.create().texOffs(u[i],16).addBox(-1,arm?-0.5F:0,-1,2,arm?5:4,2,deformation),PartPose.offset(i%2==0?(arm?-3:-1):(arm?3:1),arm?15.5F:20,0));}
        }
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void prepareMobModel(Frostbite entity,float limb,float amount,float partial){super.prepareMobModel(entity,limb,amount,partial);young=false;}
    @Override public void setupAnim(Frostbite entity,float limb,float amount,float age,float yaw,float pitch){
        super.setupAnim(entity,limb,amount,age,yaw,pitch);
        if(entity.isBaby()){
            // 1.20.1's animation code writes adult pivots every frame. Restore the
            // measured baby pivots after it computes the ordinary joint rotations.
            head.y+=15.25F;body.y+=17.5F;
            rightArm.y+=13.5F;leftArm.y+=13.5F;
            float shoulderScale=attackTime>0?0.5F:0.6F;
            rightArm.x*=shoulderScale;leftArm.x*=shoulderScale;rightArm.z*=shoulderScale;leftArm.z*=shoulderScale;
            rightLeg.y+=8;leftLeg.y+=8;rightLeg.x=-1;leftLeg.x=1;
            if(!entity.getMainHandItem().isEmpty()){
                // Final baby undead lower both arms while carrying an item.
                float swing=(float)Math.sin(attackTime*Math.PI);
                float follow=(float)Math.sin((2*attackTime-attackTime*attackTime)*Math.PI);
                rightArm.xRot=leftArm.xRot=-1.2F*swing-0.4F*follow;
                rightArm.yRot=0.1F+0.6F*swing;leftArm.yRot=-rightArm.yRot;
                rightArm.zRot=leftArm.zRot=0;
                net.minecraft.client.model.AnimationUtils.bobArms(rightArm,leftArm,age);
            }
        }
    }
}
