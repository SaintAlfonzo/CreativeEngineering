# Wave 3 rerun list (test-row rewrites after r1211w2b, 2026-12-11)

One line per batch: batch file (repo-relative) and the row ids to run. Server rows first, client rows after.
Rows already queued elsewhere (product fixes: CSW-66..69, -78, -93, -97, SRM-36, FBB-05) are not listed.

## Server

- tools/scratch_query/batches/r1206cs/csw.qb: CSW-56, CSW-61, CSW-11, CSW-17, CSW-19, CSW-20, CSW-21, CSW-40, CSW-42, CSW-47, CSW-04, CSW-27
- tools/scratch_query/batches/r1211/csw_new.qb: CSW-88, CSW-96
- tools/scratch_query/batches/r1211/w2b_rows.qb: SQ-OXD-19 (the EC nugget `shared=2` check still fails by product; only the veridium checks were rewritten)

## Client

- tools/scratch_query/batches/r1211/csw_client.qb: CQ-CSW-66, CQ-CSW-96, CQ-CSW-97
- tools/scratch_query/batches/r1205/C2_pots.qb: CQ-POT-11
- tools/scratch_query/batches/r1205/C2_food.qb: CQ-FO-66, CQ-FDI-06
- tools/scratch_query/batches/r1205/C1_gear.qb: CQ-CN-01
- tools/scratch_query/batches/r1205/C2_misc_client.qb: CQ-CP-06
- tools/scratch_query/batches/r1208/client_tail.qb: CQ-RPI-101

## Notes

- CSW-11, -17, -19, -20, -21, -40, -42, -47 (and -04, -27, same cause): plains is temperate with a snow line region
  (from y48, lowers the winter value, adds -3). The rows now set `temperature.season snowRegion false` (and, for -04 and
  -40, a temperate list with winter 17.5) and put both back at the end. -04 and -27 were not on the owner list.
- CSW-84 and CSW-89 stay `@draft` (no fixture can be written from the writeup: IE multiblock layouts, keg fields).
- CSW-61 now reads the surface y first and builds the basins from it (frozen_peaks target sat inside the mountain at y119).
