// requires: creativeflesh
// requires: enchdesc
// Creative Flesh client text (feature_writeup/creative_flesh.md 9). Smite also hits flesh mobs (plan_flesh_that_hates.md
// 3.2, mixin/flesh/SmiteFleshMixin): Enchantment Descriptions names them. KubeJS lang sits above the mod jars, so this
// wins over Enchantment Descriptions' own key.
ClientEvents.lang('en_us', e => {
	e.add('enchdesc', 'enchantment.minecraft.smite.desc',
		'Increases damage against undead mobs such as Zombies and Skeletons, and flesh mobs.')
})
