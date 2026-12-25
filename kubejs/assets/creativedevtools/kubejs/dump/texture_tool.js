// requires: creativedevtools
// Resolves the texture resource-location string for an item's currently baked model,
// in the same format .texture(...) expects (e.g. 'quarkdelight:items/crab_bars').
// Must be called after resources are loaded (e.g. from the client console once
// in-game, not from ClientEvents.init) since it needs a real baked model.
function getItemTextureLocation(itemId) {
	try {
		var mc = Java.loadClass('net.minecraft.client.Minecraft').getInstance();
		var stack = Item.of(itemId);
		var model = mc.getItemRenderer().getModel(stack, mc.level, null, 0);
		return model.getParticleIcon().getName().toString();
	} catch (err) {
		console.error('[textureTools] failed to resolve texture for ' + itemId + ': ' + err);
		return null;
	}
}

// Prints the location to chat + console in a copy-paste-ready form.
function printItemTexture(itemId) {
	var loc = getItemTextureLocation(itemId);
	if (!loc) return;
	console.log("[textureTools] " + itemId + " -> .texture('" + loc + "')");
	if (Client.player) Client.player.tell("§b" + itemId + " §7-> §a.texture('" + loc + "')");
}

global.getItemTextureLocation = getItemTextureLocation;
global.printItemTexture = printItemTexture;

// Resolves each key's own item texture and prints a ready-to-paste
// R.createIncompleteItem(...) line for transition_items.js.
function dumpIncompleteItemTextures(keys) {
	var i = global.item;
	(keys || []).forEach(key => {
		var id = i[key];
		if (!id) {
			console.error('[textureTools] global.item.' + key + ' is not defined — skipping');
			return;
		}
		var loc = getItemTextureLocation(id);
		if (!loc) return;
		var line = "R.createIncompleteItem(event, 'incomplete_" + key + "', '" + loc + "')";
		console.log('[textureTools] ' + line);
		if (Client.player) Client.player.tell("§a" + line);
	});
}

global.dumpIncompleteItemTextures = dumpIncompleteItemTextures;
