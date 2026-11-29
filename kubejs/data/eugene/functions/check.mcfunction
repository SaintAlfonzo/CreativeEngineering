# Perf (2026-11-29, plan_load_tick_perf.md P2): once a second, set the eugene_flags that gate eugene:tick from typed
# selectors with limit=1. A boss bar is hidden once, when its boss flag changes from 1 to 0. Summon functions set
# their flag at once. Started from eugene:load; schedule replaces, so /reload keeps one loop.
scoreboard players operation #ser_marrow_was eugene_flags = #ser_marrow eugene_flags
scoreboard players operation #pig_ranger_was eugene_flags = #pig_ranger eugene_flags

scoreboard players set #ser_marrow eugene_flags 0
scoreboard players set #pig_ranger eugene_flags 0
scoreboard players set #fake_trader eugene_flags 0
scoreboard players set #lost_llama eugene_flags 0

execute if entity @e[type=skeleton,tag=ser_marrow,limit=1] run scoreboard players set #ser_marrow eugene_flags 1
execute if entity @e[type=piglin,tag=pig_ranger,limit=1] run scoreboard players set #pig_ranger eugene_flags 1
execute if entity @e[type=wandering_trader,tag=fake,limit=1] run scoreboard players set #fake_trader eugene_flags 1
execute if entity @e[type=wandering_trader,tag=lost_llama,limit=1] run scoreboard players set #lost_llama eugene_flags 1
execute if entity @e[type=wandering_trader,tag=llama_quest,limit=1] run scoreboard players set #lost_llama eugene_flags 1
execute if entity @e[type=wandering_trader,tag=llama_found,limit=1] run scoreboard players set #lost_llama eugene_flags 1

execute if score #ser_marrow_was eugene_flags matches 1 if score #ser_marrow eugene_flags matches 0 run bossbar set ser_marrow visible false
execute if score #pig_ranger_was eugene_flags matches 1 if score #pig_ranger eugene_flags matches 0 run bossbar set pig_ranger visible false

schedule function eugene:check 1s
