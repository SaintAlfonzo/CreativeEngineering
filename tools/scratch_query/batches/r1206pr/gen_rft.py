#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes rft.qb: Room for Two fork server rows SQ-RFT-01 to -07 and -09 (rows room-for-two-fork #1, #2, #4, #5, #7;
rulings PFR-11, PFR-12, PFR-15, PFR-16, PFR-19 in feature_writeup/plan_performance.md; tests in feature_writeup/room_for_two.md).
Run r1206pr, 2026-12-06. Probe tools/scratch_query/rft_probe.js (/zrft, copied in by qrun).

    python3 tools/scratch_query/batches/r1206pr/gen_rft.py
"""
import os

Y = -60
HERE = os.path.dirname(os.path.abspath(__file__))
NOAI = 'NoAI:1b,PersistenceRequired:1b'


def bed(x, z, color="red"):
	"""Bed facing south: foot at z, head at z + 1 (the sleeping position)."""
	return [f"> setblock {x} {Y} {z} minecraft:{color}_bed[part=foot,facing=south]",
			f"> setblock {x} {Y} {z + 1} minecraft:{color}_bed[part=head,facing=south]"]


def summon(kind, x, z, tags, nbt=NOAI):
	t = ",".join(f'"{s}"' for s in tags)
	return f"> summon mca:{kind}_villager {x + 0.5} {Y} {z + 0.5} {{{nbt},Tags:[{t}]}}"


def pen(x0, z0, x1, z1):
	return [f"> fill {x0} {Y} {z0} {x1} {Y} {z0} minecraft:oak_fence", f"> fill {x0} {Y} {z1} {x1} {Y} {z1} minecraft:oak_fence",
			f"> fill {x0} {Y} {z0} {x0} {Y} {z1} minecraft:oak_fence", f"> fill {x1} {Y} {z0} {x1} {Y} {z1} minecraft:oak_fence"]


REJECT = r"reject (\[zrft\] (error|unknown verb)|Unknown or incomplete command|Incorrect argument for command|No entity was found|Exception in server tick loop)"


def main():
	L = []
	a = L.append
	a("""# SPDX-License-Identifier: GPL-3.0-only
# Run r1206pr (2026-12-06): Room for Two fork server rows (rows room-for-two-fork #1, #2, #4, #5; rulings PFR-11, -12,
# -15, -16). Written by gen_rft.py; edit that, not this file. Probe: tools/scratch_query/rft_probe.js (/zrft).
# Prep: prep_srv.sh OUT rft A, plus the section @@prep (-Droomfortwo.debugSleep=true)  (flat, the instance's mods/ with the fork jar roomForTwo-0.2.0-ce-19.2-01.jar installed)
# Row #3 (sleep position look) is a client check: feature_writeup/testing/user_checks.md, not here.
pace 1

@@section 1
@@title r1206pr Room for Two fork
@@phase server
@@date 2026-12-06
@@reviewed 2026-12-07
@@sources feature_writeup/room_for_two.md
@@prep run echo -Droomfortwo.debugSleep=true >> user_jvm_args.txt
""")
	# 01 boot
	a("""## SQ-RFT-01 | fork jar replaces Room for Two; boots without mixin errors
@group A
@commands boot; `shell` jar listing
@pass RFT-01: the fork jar is in mods/, the upstream roomfortwo-forge jar is not; no mixin error naming roomfortwo or its classes; RoomForTwo initialized (log line spelled as upstream)
@fails development/roomForTwo mixins (VillagerMixin makeBoundingBox, McaWalkTowardsMixin @Pseudo, BedBlockMixin redirects)
@from RFT-01
shell ls mods | grep -i -E "roomfortwo" ; ls mods | grep -c -E "^roomfortwo-forge" || true
bootexpect Initiali[sz]ing RoomForTwo
bootreject (?i)(mixin.*(roomfortwo|sircow)|(roomfortwo|sircow).*(mixin|InvalidInjection|InjectionError|ClassNotFound|NoSuchMethod|NoClassDefFound))
bootreject (?i)MCA family tree not readable
look RFT-01: shell lists only roomForTwo-0.2.0-ce-19.2-01.jar and count 0 for roomfortwo-forge
""")
	setup = ["> forceload add 0 0 143 63", "> gamerule playersSleepingPercentage 101", "> gamerule doDaylightCycle false",
			 "> gamerule doMobSpawning false", "> gamerule doWeatherCycle false", "> weather clear", "> time set 18000",
			 "> pbot spawn bot1 2 -60 2", "sleep 3"]
	# 02 first slot, 9 single sleepers
	a("""## SQ-RFT-02 | sleeping MCA villager, first sleeper in a bed: a bot's pick hits it on its drawn side and a click wakes it
@group A
@needs SQ-RFT-01
@commands 9 beds, an NoAI MCA villager forced asleep in each (cdevtest sleep); `zrft pickall bot1 rft2`
@pass RFT-02: pickall n=9 hit=9 woke=9; LOOK: first-sleeper slots spread over right, left and face-up (PFR-11; 9 sleepers miss a kind with p about 0.08)
@fails sircow.roomfortwo.mixin.VillagerMixin (makeBoundingBox, mobInteract HEAD: MCA's own mobInteract may skip it), util/SleepingHitbox
@from RFT-02""")
	L.extend(setup)
	for i in range(9):
		x = 10 + 4 * i
		L.extend(bed(x, 10))
		a(summon("female" if i % 2 else "male", x, 13, ["rft2", f"rft2_{i}"]))
	a("sleep 2")
	for i in range(9):
		a(f"> cdevtest sleep @e[tag=rft2_{i},limit=1] {10 + 4 * i} {Y} 11")
	a("sleep 2")
	a("> zrft selftest rft2_0")
	a("> zrft state rft2")
	a("> zrft pickall bot1 rft2")
	a("waitlog \\[zrft\\] pickall n= 30")
	a("expect \\[zrft\\] pickall n=9 hit=9 woke=9")
	a(REJECT)
	a("look RFT-02: slots in the pick lines (0 right/first side, 1 second, -2 face-up) and box vs aim per sleeper\n")
	# 03 second slot: couples forced into one bed
	a("""## SQ-RFT-03 | second sleeper in a bed (married villagers): each one's pick lands on its own drawn side and a click wakes it
@group A
@needs SQ-RFT-02
@commands 3 beds, two NoAI MCA villagers married (zrft marry) forced asleep in each; `zrft pickall rbot3 rft3`
@pass RFT-03: pickall n=6 hit=6 woke=6; the two sleepers of a bed hold different slots
@fails util/SleepingHitbox side by slot, LivingEntityMixin slot assignment (BedSlots)
@from RFT-03""")
	for i in range(3):
		x = 60 + 4 * i
		L.extend(bed(x, 10, "blue"))
		a(summon("female", x, 13, ["rft3", f"rft3a_{i}"]))
		a(summon("male", x, 14, ["rft3", f"rft3b_{i}"]))
	a("sleep 2")
	for i in range(3):
		a(f"> zrft marry rft3a_{i} rft3b_{i} MARRIED_TO_VILLAGER")
		a(f"> cdevtest sleep @e[tag=rft3a_{i},limit=1] {60 + 4 * i} {Y} 11")
		a(f"> cdevtest sleep @e[tag=rft3b_{i},limit=1] {60 + 4 * i} {Y} 11")
	a("sleep 2")
	a("> zrft state rft3")
	a("> pbot spawn rbot3 3 -60 3")
	a("sleep 2")
	a("> zrft pickall rbot3 rft3")
	a("waitlog \\[zrft\\] pickall n= 30")
	a("expect \\[zrft\\] pickall n=6 hit=6 woke=6")
	a("count \\[zrft\\] marry .* partner_ok=true == 3")
	a(REJECT)
	a("look RFT-03: per bed, the two state lines hold different slots (one of 0/1, or -2 rolled to a side)\n")
	# 04 unrelated villager kicked out
	a("""## SQ-RFT-04 | a bot clicking an unrelated villager's occupied bed kicks the villager out and does not lie down
@group A
@needs SQ-RFT-02
@commands NoAI MCA villager asleep in a bed; bot rbot4 next to it uses the bed (pbot use) at night
@pass RFT-04: villager sleeping=false after the click, rbot4 sleeping=false
@fails mixin/BedBlockMixin, sleep/SleepPlanner.blocksPlayer
@from RFT-04""")
	L.extend(bed(80, 10, "green"))
	a(summon("female", 80, 13, ["rft4"]))
	a("sleep 1")
	a(f"> cdevtest sleep @e[tag=rft4,limit=1] 80 {Y} 11")
	a("> zrft state rft4")
	a("> pbot spawn rbot4 4 -60 3")
	a("sleep 2")
	a(f"> tp rbot4 81.5 {Y} 11.5")
	a("sleep 1")
	a(f"> pbot use rbot4 80 {Y} 11")
	a("sleep 2")
	a("> zrft state rft4")
	a("> zrft state rbot4")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=true bed=80,-60,11")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=false bed=none")
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=false")
	a(REJECT)
	a("")
	# 05 married and engaged share with a bot
	a("""## SQ-RFT-05 | a bot married (or engaged) to the sleeping villager lies down beside it
@group A
@needs SQ-RFT-02
@commands villager m MARRIED_TO_PLAYER with bot rbot5m, villager g ENGAGED with rbot5g (zrft marry); each asleep in its bed; the bot uses the bed
@pass RFT-05: rbot5m and rbot5g sleeping=true in their partner's bed; m and g still sleeping, on the other slot
@fails mixin/BedBlockMixin, compat/McaRelations (family tree read), sleep/SleepPlanner.blocksPlayer
@from RFT-05""")
	for (x, kind, tag, botn, st) in ((90, "female", "rft5m", "rbot5m", "MARRIED_TO_PLAYER"), (96, "male", "rft5g", "rbot5g", "ENGAGED")):
		L.extend(bed(x, 10, "yellow"))
		a(f"> pbot spawn {botn} {x} {Y} 4")
		a(summon(kind, x, 13, [tag]))
		a("sleep 1")
		a(f"> zrft marry {tag} {botn} {st}")
		a(f"> cdevtest sleep @e[tag={tag},limit=1] {x} {Y} 11")
		a(f"> tp {botn} {x + 1.5} {Y} 11.5")
		a("sleep 1")
		a(f"> pbot use {botn} {x} {Y} 11")
		a("sleep 2")
		a(f"> zrft state {botn}")
		a(f"> zrft state {tag}")
	a("count \\[zrft\\] marry .* partner_ok=true == 2")
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=true bed=90,-60,11")
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=true bed=96,-60,11")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=true bed=90,-60,11")
	a("expect \\[zrft\\] state \\d+ type=\\S*male_villager sleeping=true bed=96,-60,11")
	a(REJECT)
	a("look RFT-05: bot and villager of each bed on different slots")
	a("> zrft wake rbot5m")
	a("> zrft wake rbot5g")
	a("")
	# 06 villager couple over 30 nights
	a("""## SQ-RFT-06 | a married villager couple shares one of their two beds a night, about 20 % of nights apart
@group A
@needs SQ-RFT-02
@commands two AI MCA villagers married, own beds 6 apart in a pen (zrft sethome); 30 nights: time to night, tickwarp 1600, `zrft couple`, time to morning, tickwarp 200; `zrft couplesum`
@pass RFT-06: every night both asleep, where they sleep matches CouplePlan (mismatch 0); LOOK: apart nights near 20 % (exp_apart count is the plan's own)
@fails sleep/SleepPlanner (home), util/CouplePlan, mcamixin/McaWalkTowardsMixin, ValidateNearbyPoiMixin
@from RFT-06""")
	L.extend(pen(14, 34, 34, 48))
	L.extend(bed(20, 40, "white"))
	L.extend(bed(26, 40, "white"))
	ai = "PersistenceRequired:1b"
	a(summon("female", 22, 44, ["rft6a"], ai))
	a(summon("male", 24, 44, ["rft6b"], ai))
	a("sleep 2")
	a("> zrft marry rft6a rft6b MARRIED_TO_VILLAGER")
	a(f"> zrft sethome rft6a 20 {Y} 41")
	a(f"> zrft sethome rft6b 26 {Y} 41")
	a("> time set 1000")
	a("> cdevtest tickwarp 200")
	a("waitlog verb=tickwarp end=done ticks=200 120")
	a("repeat 30")
	a("> time add 12500")
	a("> cdevtest tickwarp 1600")
	a("waitlog verb=tickwarp end=done ticks=1600 300")
	a("> zrft couple rft6a rft6b")
	a("> time add 11500")
	a("> cdevtest tickwarp 200")
	a("waitlog verb=tickwarp end=done ticks=200 120")
	a("end")
	a("> zrft couplesum")
	a("> zrft state rft6a")
	a("> zrft state rft6b")
	a('expect \\[zrft\\] couplesum .*"nights":30')
	a('expect \\[zrft\\] couplesum .*"mismatch":0')
	a(REJECT)
	a("look RFT-06: couplesum both = nights (both asleep every night), apart / both near 0.2, apart == expApart\n")
	# 07 player's spouse, PFR-16
	a("""## SQ-RFT-07 | a player's spouse sleeps in the player's bed within 48 blocks of the spawn bed, else in the spawn bed
@group A
@needs SQ-RFT-02
@commands AI villager s MARRIED_TO_PLAYER with rbot7, own bed 10 from rbot7's spawn bed; night 1: rbot7 asleep 30 blocks from the spawn bed; night 2: 60 blocks; `zrft home`, tickwarp 1600, `zrft state`
@pass RFT-07: night 1 tonight=rbot7's bed and s asleep in it; night 2 tonight=the spawn bed and s asleep there (PFR-16)
@fails sleep/SleepPlanner (player partner branch), util/CouplePlan.playerSpouseBed
@from RFT-07""")
	L.extend(pen(54, 36, 136, 46))
	L.extend(bed(60, 40, "orange"))
	L.extend(bed(70, 40, "orange"))
	L.extend(bed(100, 40, "orange"))
	L.extend(bed(130, 40, "orange"))
	a(summon("female", 62, 43, ["rft7s"], ai))
	a(f"> pbot spawn rbot7 72 {Y} 43")
	a("sleep 2")
	a("> zrft marry rft7s rbot7 MARRIED_TO_PLAYER")
	a(f"> zrft sethome rft7s 60 {Y} 41")
	a(f"> spawnpoint rbot7 70 {Y} 41")
	a("> time set 13500")
	a(f"> tp rbot7 101.5 {Y} 41.5")
	a("sleep 1")
	a(f"> pbot use rbot7 100 {Y} 41")
	a("sleep 2")
	# lying down sets the spawn to that bed (vanilla startSleepInBed; r1206pr rft_res2): put the spawn bed back
	a(f"> spawnpoint rbot7 70 {Y} 41")
	a("> zrft state rbot7")
	a("> zrft home rft7s")
	a("> cdevtest tickwarp 1600")
	a("waitlog verb=tickwarp end=done ticks=1600 300")
	a("> zrft state rft7s")
	a("> zrft wake rbot7")
	# the spouse gets up too (a sleeper's tonight is its bed), and a day passes before night 2
	a("> zrft wake rft7s")
	a("> time set 25000")
	a("> cdevtest tickwarp 400")
	a("waitlog verb=tickwarp end=done ticks=400 120")
	a("> zrft state rft7s")
	a("> time set 37500")
	a(f"> tp rbot7 131.5 {Y} 41.5")
	a("sleep 1")
	a(f"> pbot use rbot7 130 {Y} 41")
	a("sleep 2")
	a(f"> spawnpoint rbot7 70 {Y} 41")
	a("> zrft state rbot7")
	a("> zrft home rft7s")
	a("> cdevtest tickwarp 1600")
	a("waitlog verb=tickwarp end=done ticks=1600 300")
	a("> zrft state rft7s")
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=true bed=100,-60,41")
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=true bed=130,-60,41")
	a("expect \\[zrft\\] home \\d+ own=60,-60,41 tonight=100,-60,41")
	a("expect \\[zrft\\] home \\d+ own=60,-60,41 tonight=70,-60,41")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=true bed=100,-60,41")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=true bed=70,-60,41")
	a(REJECT)
	a("")
	# 09 a bed holds two (row #7, PFR-19)
	a("""## SQ-RFT-09 | a bed holds two: a third bot is turned away and a villager forced in as a third gets up
@group A
@needs SQ-RFT-02
@commands night; bots rbot9a and rbot9b lie down in one bed (pbot use), rbot9c uses it next; then a NoAI MCA villager is forced asleep in it (cdevtest sleep); `zrft state`
@pass RFT-09: rbot9a and rbot9b sleeping=true in the bed, rbot9c sleeping=false; the villager sleeping=false (refused); LOOK: rbot9c got the bed-occupied message, nobody was kicked
@fails util/BedSlots (CAPACITY), sleep/SleepPlanner.blocksPlayer, mixin/BedBlockMixin (kick skipped when full), mixin/LivingEntityMixin (third refused)
@from RFT-09""")
	# its own night rules: run alone (rft_res4, --rows 01,09) the fresh world kept vanilla's 100 % sleep rule, so one
	# sleeping bot skipped the night and woke (room-for-two-fork #8)
	a("> forceload add 96 0 143 31")
	a("> gamerule playersSleepingPercentage 101")
	a("> gamerule doDaylightCycle false")
	a("> gamerule doMobSpawning false")
	L.extend(bed(120, 10, "purple"))
	a("> time set 18000")
	for n, x in (("rbot9a", 121.5), ("rbot9b", 119.5), ("rbot9c", 121.5)):
		a(f"> pbot spawn {n} 120 {Y} 4")
		a("sleep 1")
		a(f"> tp {n} {x} {Y} 11.5")
		a("sleep 1")
		a(f"> pbot use {n} 120 {Y} 11")
		a("sleep 2")
		a(f"> zrft state {n}")
	a(summon("female", 120, 14, ["rft9v"]))
	a("sleep 1")
	a(f"> cdevtest sleep @e[tag=rft9v,limit=1] 120 {Y} 11")
	a("sleep 2")
	a("> zrft state rbot9a")
	a("> zrft state rbot9b")
	a("> zrft state rbot9c")
	a("> zrft state rft9v")
	a("count \\[zrft\\] state \\d+ type=\\S*player sleeping=true bed=120,-60,11 == 4")
	# 4 = rbot9a and rbot9b each read after their own click and again at the end
	a("expect \\[zrft\\] state \\d+ type=\\S*player sleeping=false")
	a("expect \\[zrft\\] state \\d+ type=\\S*female_villager sleeping=false")
	# the fork's debug lines (room-for-two-fork #8; on through the section's @@prep JVM flag): each click's JoinRule
	# result and Forge's sleep event result (a mod's refusal), each lie-down, and each get-up with its callers
	a("expect \\[rft-debug\\] click \\S+ id=\\d+ name=rbot9a bed=")
	a("expect \\[rft-debug\\] sleepevent \\S+ id=\\d+ name=rbot9a bed=")
	a("look RFT-09 debug: every [rft-debug] stop line's by= frames name who woke each bot; sleepevent result=null unless a mod refused (OTHER_PROBLEM = Creative Atmosphere temperature)")
	a(REJECT)
	a("look RFT-09: rbot9c's chat or action bar shows the bed-occupied message; rbot9a and rbot9b still asleep after the villager's try")
	a("> zrft wake rbot9a")
	a("> zrft wake rbot9b")
	a("")
	with open(os.path.join(HERE, "rft.qb"), "w") as f:
		f.write("\n".join(L) + "\n")


if __name__ == "__main__":
	main()
