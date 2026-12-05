# Yuushya Modelling backport: open decisions

**Type:** decisions doc for `plan_yuushya_backport.md` (link it). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. The file is deleted when it is empty.

- **Q1** (`mod-integration #36`): The Text Block has no recipe and no loot table (breaking it by hand drops nothing; the Destroy item returns it). Rec: keep, as upstream. Answer:
- **Q2** (`mod-integration #36`): `isShown` does not hide a layer's text. Rec: keep, as upstream. Answer:
- **Q3** (`mod-integration #36`): The hex color field is built but never shown. Rec: keep, as upstream. Answer:
- **Q4** (`mod-integration #36`): Picking a color or font with nothing selected does not affect the next typed text. Rec: keep, as upstream. Answer:
- **Q5** (`mod-integration #29`): The Item Block screen probably queues REMOVE behind pending edits, as the Text Block screen did before its fix; fix it too? Rec: no, keep upstream until seen. Answer:
- **Q6** (`mod-integration #29`): The "No Collision" label is wider than its button. Rec: keep. Answer:
