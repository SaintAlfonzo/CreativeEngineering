# jei-coverage-catalog

> JEI gap catalog (feature_writeup/jei_coverage.md): part 1 crafting done 2026-10-01 via /dumpcraftingaudit + tools/jei_coverage.py; parts 2 (recipe types) and 3 (world interactions) not started

Moved from agent memory 2026-11-16 (last edited there 2026-10-02). Repo status docs win over any status line here.

Writeup: [jei_coverage.md](../jei_coverage.md) (what JEI doesn't show: crafting part, `/dumpcraftingaudit` and
`tools/jei_coverage.py`, JEI 11.8 visibility rule, fix kinds).

- KubeJS reflection here takes Mojang names only; `Recipe.getType()` is `kjs$getType` (returns the serializer id), so
  list by type with `RecipeManager.getAllRecipesFor`; use `getStacks()`, not `Ingredient.getItems()`. See memory
  `rhino-fieldandmethods-gotcha`.
