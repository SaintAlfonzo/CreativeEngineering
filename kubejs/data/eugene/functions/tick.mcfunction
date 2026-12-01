# Perf (2026-11-29, plan_load_tick_perf.md P2): no entity selector here; eugene:check sets the flags once a second.
execute if score #fake_trader eugene_flags matches 1 run function eugene:tick_fake_trader
execute if score #ser_marrow eugene_flags matches 1 run function eugene:tick_ser_marrow
execute if score #pig_ranger eugene_flags matches 1 run function eugene:tick_pig_ranger
# Trader's Lost Llama: once, not once per wandering trader (its commands already address every matching entity)
execute if score #lost_llama eugene_flags matches 1 run function eugene:tick_lost_llama_trader
