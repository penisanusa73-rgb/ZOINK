package com.example.zoinkmod.client;

import com.example.zoinkmod.ZoinkMod;
import com.example.zoinkmod.entity.ZoinkEntity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Модель Зоинка: полая голубая рамка-куб (12 балок) и белый куб ровно в 1 блок, парящий в центре.
 * Части костюма добавляются к белому кубу.
 *
 * Текстура 128x64:
 *   (0,0)    голубая рамка
 *   (0,32)   обычный белый куб
 *   (64,32)  белый куб с мордой фурри
 *   (64,0)+  лапы, наушники, уши, морда
 */
public class ZoinkModel extends EntityModel<ZoinkRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(ZoinkMod.id("zoink"), "main");

	private final ModelPart group;
	private final ModelPart corePlain;
	private final ModelPart coreFurry;
	private final ModelPart snout;
	private final ModelPart paws;
	private final ModelPart headphones;

	public ZoinkModel(ModelPart root) {
		super(root);
		this.group = root.getChild("core_group");
		this.corePlain = this.group.getChild("core_plain");
		this.coreFurry = this.group.getChild("core_furry");
		this.snout = this.group.getChild("snout");
		this.paws = this.group.getChild("paws");
		this.headphones = this.group.getChild("headphones");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Рамка: 28x28x28 пикселей (1,75 блока), балки 4 пикселя. Низ рамки на уровне ног.
		root.addOrReplaceChild("frame", CubeListBuilder.create().texOffs(0, 0)
				// 4 вертикальные стойки
				.addBox(-14, -28, -14, 4, 28, 4)
				.addBox(10, -28, -14, 4, 28, 4)
				.addBox(-14, -28, 10, 4, 28, 4)
				.addBox(10, -28, 10, 4, 28, 4)
				// верх и низ вдоль X (спереди и сзади)
				.addBox(-10, -28, -14, 20, 4, 4)
				.addBox(-10, -28, 10, 20, 4, 4)
				.addBox(-10, -4, -14, 20, 4, 4)
				.addBox(-10, -4, 10, 20, 4, 4)
				// верх и низ вдоль Z (слева и справа)
				.addBox(-14, -28, -10, 4, 4, 20)
				.addBox(10, -28, -10, 4, 4, 20)
				.addBox(-14, -4, -10, 4, 4, 20)
				.addBox(10, -4, -10, 4, 4, 20),
				PartPose.offset(0, 24, 0));

		// Центр рамки: 14 пикселей над ногами. Всё ниже задано относительно центра белого куба.
		PartDefinition group = root.addOrReplaceChild("core_group", CubeListBuilder.create(), PartPose.offset(0, 10, 0));

		// Белый куб 16x16x16 = ровно 1 блок
		group.addOrReplaceChild("core_plain", CubeListBuilder.create().texOffs(0, 32)
				.addBox(-8, -8, -8, 16, 16, 16), PartPose.ZERO);

		// Тот же куб с мордой фурри (показывается вместо обычного)
		group.addOrReplaceChild("core_furry", CubeListBuilder.create().texOffs(64, 32)
				.addBox(-8, -8, -8, 16, 16, 16), PartPose.ZERO);
		group.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(98, 14)
				.addBox(-3, 0, -11, 6, 4, 3), PartPose.ZERO);

		// Лапы: две подушечки спереди внизу
		group.addOrReplaceChild("paws", CubeListBuilder.create().texOffs(64, 0)
				.addBox(-7, 2, -11, 5, 5, 3)
				.addBox(2, 2, -11, 5, 5, 3), PartPose.ZERO);

		// Наушники с кошачьими ушками: дужка, чашки, уши
		group.addOrReplaceChild("headphones", CubeListBuilder.create()
				.texOffs(64, 8).addBox(-11, -10, -1.5F, 22, 2, 3)
				.texOffs(86, 14).addBox(-11, -10, -1.5F, 3, 6, 3)
				.texOffs(86, 14).addBox(8, -10, -1.5F, 3, 6, 3)
				.texOffs(64, 14).addBox(-11, -4, -4, 3, 8, 8)
				.texOffs(64, 14).addBox(8, -4, -4, 3, 8, 8)
				.texOffs(106, 8).addBox(-7, -12, -0.5F, 4, 2, 1)
				.texOffs(106, 8).addBox(3, -12, -0.5F, 4, 2, 1)
				.texOffs(116, 8).addBox(-6, -14, -0.5F, 2, 2, 1)
				.texOffs(116, 8).addBox(4, -14, -0.5F, 2, 2, 1),
				PartPose.ZERO);

		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(ZoinkRenderState state) {
		super.setupAnim(state);

		// Куб левитирует: плавно покачивается вверх и вниз.
		this.group.y = 10.0F + Mth.sin(state.ageInTicks * 0.1F) * 1.5F;

		boolean head = (state.costume & ZoinkEntity.HEAD) != 0;
		this.corePlain.visible = !head;
		this.coreFurry.visible = head;
		this.snout.visible = head;
		this.paws.visible = (state.costume & ZoinkEntity.PAWS) != 0;
		this.headphones.visible = (state.costume & ZoinkEntity.HEADPHONES) != 0;
	}
}
