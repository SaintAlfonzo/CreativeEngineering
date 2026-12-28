// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 BedOccupancySyncPayload.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo.network;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;

public record BedOccupancySyncPayload(Map<Integer, Integer> entitySlots) {
	public BedOccupancySyncPayload(FriendlyByteBuf buf) {
		this(decode(buf));
	}

	private static Map<Integer, Integer> decode(FriendlyByteBuf buf) {
		int size = buf.readVarInt();
		Map<Integer, Integer> map = new HashMap<>();

		for (int i = 0; i < size; i++) {
			map.put(buf.readVarInt(), buf.readVarInt());
		}

		return map;
	}

	public void encode(FriendlyByteBuf buf) {
		buf.writeVarInt(this.entitySlots().size());
		this.entitySlots().forEach((entityId, slot) -> {
			buf.writeVarInt(entityId);
			buf.writeVarInt(slot);
		});
	}
}
