// Creative Delight: creativedelight:brain_freeze (TODO sweets #9, feature_writeup/smoothies.md section 3). Cold foods
// (#creativedelight:brain_freeze) eaten close together roll for it; while it lasts the player stays fully frozen (the
// powdered snow overlay and vanilla freeze damage). Registered like Creative Common's Wither Immunity;
// the roll and the freezing are Java (food/BrainFreeze.java), lengths in creativedelight-common.toml [brain_freeze].
// No potion. Creative Delight rebuild + restart.

StartupEvents.registry('mob_effect', event => {
	const SimpleColor = Java.loadClass('dev.latvian.mods.rhino.mod.util.color.SimpleColor')

	event.create(global.effect.brain_freeze, 'basic')
		.displayName(Text.of('Brain Freeze'))
		.harmful()
		.color(new SimpleColor(0x8cb4f0)) // powdered snow blue
})
