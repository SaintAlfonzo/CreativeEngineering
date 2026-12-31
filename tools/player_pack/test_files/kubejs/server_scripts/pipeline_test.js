// SPDX-License-Identifier: GPL-3.0-only
// Small test pack only: shows that a server script arrived with an update.
PlayerEvents.loggedIn(event => {
	event.player.tell('Pipeline test: update 7 is running on the server')
})
