# KubeJS tag scripts run before loadResources

KubeJS 1902.6 runs `ServerEvents.tags` handlers in `PreTagEventJS.handle` inside `ServerScriptManager.wrapResourceManager`, before `ReloadableServerResources.loadResources`. Anything a tag script reads (for example the datapack namespace set behind `global.has.datapack`) must be ready before that point; on a first load it is still empty otherwise.

Fix (2026-11-28, plan_scratch_fixes_r1126q.md C1): Creative Common's `mixin/KubeJSServerScriptsNamespacesMixin` captures the namespaces at `reloadScriptManager` HEAD. Found from bytecode, not from a log. Consumer: the tag helper's absent-mod filter in worldgen tags; see structure_tuning.md 3.15.
