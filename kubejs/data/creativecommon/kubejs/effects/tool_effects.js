// Creative Common (plan_cb_polish.md 2). Applies global.toolEffects (Common startup
// effects/tool_effects.js; rows in Equipment gear_effects.js) onHit()/held() effects. Tooltip text for the same data
// lives in Common client effects/tool_effects_tooltip.js.
//
// onHit fires once per hit (EntityEvents.hurt, keyed to a thrown trident's own item, else the attacker's main-hand item)
// and applies each effect for its own configured duration — a one-shot
// MobEffectInstance, not refreshed, since there's no "still holding it" tick to refresh
// it from once the hit has already landed. Replaces the old dedicated
// server_scripts/magic/echo_tool_effects.js, which did the same EntityEvents.hurt dance
// hardcoded to just the 4 echo tools — see that reasoning (SwordItem/DiggerItem
// override hurtEnemy for their own durability call, HoeItem doesn't override it at all,
// so piggybacking on the hurt event instead of Item#hurtEnemy avoids re-implementing
// that per-tool logic) which still applies here.
//
// held is kept up for whichever hand(s) hold a registered item, same continuously-refreshed "(infinite)" idiom as
// armor_effects.js's PlayerEvents.tick. A row's `duration` is how long the effect stays after the item leaves the hand.

// Named $ToolMobEffectInstance, not $MobEffectInstance - ALL server_scripts share one
// top-level JS scope in this KubeJS/Rhino build, and server_scripts/magic/
// armor_effects.js already declares its own top-level `const $MobEffectInstance`.
// Redeclaring the same const name here throws "redeclaration of const
// $MobEffectInstance" and knocked whichever of the two files loaded second out
// entirely (see [[rhino-fieldandmethods-gotcha]]).
const $ToolMobEffectInstance = Java.loadClass('net.minecraft.world.effect.MobEffectInstance')
// Held effects are marked gear-held for the inventory effect list's permanent column (plan_diet_books_r2.md B2).
const $ToolGearMarks = Java.loadClass('com.SaintAlfonzo.creativecommon.effect.GearEffectMarks')
const $ToolGearEffects = Java.loadClass('com.SaintAlfonzo.creativecommon.effect.GearEffects')
const HELD_DEFAULT_TICKS = 40 // a held row without a duration
const HELD_CROUCH_TICKS = 10 // same for an unlessCrouching row: gone half a second after the wielder crouches

EntityEvents.hurt(event => {
	var heldId = String($ToolGearEffects.hitItem(event.getSource()))
	if (!heldId) return

	var TE = global.toolEffects
	if (!TE) return
	var effects = TE.ON_HIT[heldId]
	if (!effects || !effects.length) return

	const target = event.getEntity()
	effects.forEach(spec => {
		var me = global.armorEffects._resolveEffect(spec.effect)
		if (!me) return
		target.addEffect(new $ToolMobEffectInstance(me, spec.duration, spec.amplifier || 0))
	})
})

PlayerEvents.tick(event => {
	var player = event.getPlayer()
	if (!player || player.getLevel().isClientSide()) return

	var TE = global.toolEffects
	if (!TE || !Object.keys(TE.HELD).length) return

	var heldIds = []
	try {
		var mainStack = player.getMainHandItem()
		if (mainStack && !mainStack.isEmpty()) heldIds.push(String(mainStack.getItem().getId()))
	} catch (err) {}
	try {
		var offStack = player.getOffhandItem()
		if (offStack && !offStack.isEmpty()) heldIds.push(String(offStack.getItem().getId()))
	} catch (err) {}

	var crouching = player.isCrouching()
	heldIds.forEach(id => {
		var effects = TE.HELD[id]
		if (!effects) return
		effects.forEach(spec => {
			// skipped, never removed: the same effect from a beacon or a potion stays
			if (spec.unlessCrouching && crouching) return
			var me = global.armorEffects._resolveEffect(spec.effect)
			if (!me) return
			$ToolGearEffects.keep(player, me, spec.duration || (spec.unlessCrouching ? HELD_CROUCH_TICKS : HELD_DEFAULT_TICKS), spec.amplifier || 0, spec.visible === true)
			$ToolGearMarks.mark(player, me)
		})
	})
})
