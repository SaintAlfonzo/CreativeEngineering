// SPDX-License-Identifier: GPL-3.0-only
// Small test pack only: shows that a client script arrived with an update.
ItemEvents.tooltip(event => {
	event.add('minecraft:stick', 'Pipeline test: update 8')
})
