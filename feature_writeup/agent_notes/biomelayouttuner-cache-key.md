# BiomeLayoutTuner cache key

BiomeLayoutTuner's cache key hashes the solver's class bytes: any edit to BiomeLayoutTuner invalidates the shipped `biome_layout_cache.json.gz` until it is reseeded. After touching the class, reseed the cache before building a release, or every world pays the solve at first load.
