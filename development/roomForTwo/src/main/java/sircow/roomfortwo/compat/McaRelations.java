// SPDX-License-Identifier: GPL-3.0-only
// MCA (Minecraft Comes Alive 7.5.x) family tree read by reflection, so Room For Two builds and loads without MCA:
// FamilyTree.get(ServerLevel).getOrEmpty(UUID) -> FamilyTreeNode.partner(), getRelationshipState() (ENGAGED,
// MARRIED_TO_VILLAGER, MARRIED_TO_PLAYER count; PROMISED, WIDOW, SINGLE do not), isPlayer() of the partner's node.
// Players are in the tree too. Called only through Relations once MCA is loaded; a missing method turns sharing off
// with one warning.
package sircow.roomfortwo.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import sircow.roomfortwo.Constants;

final class McaRelations {
	private static final Set<String> COUPLE_STATES = Set.of("ENGAGED", "MARRIED_TO_VILLAGER", "MARRIED_TO_PLAYER");
	private static final UUID NIL = new UUID(0L, 0L);
	private static Method treeGet;
	private static Method getOrEmpty;
	private static Method partner;
	private static Method state;
	private static Method isPlayer;
	private static boolean broken;

	private McaRelations() {
	}

	static boolean init() {
		try {
			Class<?> tree = Class.forName("forge.net.mca.server.world.data.FamilyTree");
			Class<?> node = Class.forName("forge.net.mca.server.world.data.FamilyTreeNode");
			treeGet = tree.getMethod("get", ServerLevel.class);
			getOrEmpty = tree.getMethod("getOrEmpty", UUID.class);
			partner = node.getMethod("partner");
			state = node.getMethod("getRelationshipState");
			isPlayer = node.getMethod("isPlayer");
			return true;
		} catch (ReflectiveOperationException | LinkageError e) {
			Constants.LOG.warn("MCA family tree not readable, beds are not shared between couples: {}", e.toString());
			return false;
		}
	}

	static Relations.Partner partnerOf(ServerLevel level, UUID id) {
		if (broken || id == null) {
			return null;
		}
		try {
			Object tree = treeGet.invoke(null, level);
			Optional<?> self = (Optional<?>)getOrEmpty.invoke(tree, id);
			if (self.isEmpty() || !COUPLE_STATES.contains(String.valueOf(state.invoke(self.get())))) {
				return null;
			}
			UUID other = (UUID)partner.invoke(self.get());
			if (other == null || NIL.equals(other)) {
				return null;
			}
			Optional<?> otherNode = (Optional<?>)getOrEmpty.invoke(tree, other);
			boolean player = otherNode.isPresent() && (Boolean)isPlayer.invoke(otherNode.get());
			return new Relations.Partner(other, player);
		} catch (ReflectiveOperationException | RuntimeException e) {
			broken = true;
			Constants.LOG.warn("MCA family tree read failed, beds are no longer shared between couples: {}", e.toString());
			return null;
		}
	}
}
