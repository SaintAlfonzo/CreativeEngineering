# Tools batch their git work

Rule (owner, 2026-11-29): any tool that asks git about many rows, paths or files (planners, linters, status and stale
checks) batches the git work and does the per-item work afterward on an index. Never one git call, or one scan of a
git result, per item.

- One git call per distinct input (commit, range): `git diff --name-only COMMIT`, one `git log --name-only` for all
  times. Cache it (`lru_cache`) and reuse it across rows.
- Build the lookup once from that result: a sorted tuple of paths, then look up a prefix (a path and everything under
  it) with `bisect`. Never `sorted(...)` or a full loop over the result inside a per-row or per-path function.
- Cache pure per-path helpers that read files (`jar_of_path` read gradle.properties 60k times per plan).
- Before you change one, time it with a call-count wrapper around the suspect functions (cProfile was too slow to
  finish on qplan). After the change, run the old and new function side by side in one process on every call and
  require zero mismatches. Two separate runs are not a valid comparison while another session commits.

Case: `qrun.py plan`, 2026-11-29. 3869 rows took about 95 s, 70 s of it in `code_changes`: per path, it re-sorted and
scanned the whole cached diff list (58k times). `qrowlint.newest_change` scanned every tracked path per source (12 s).
After the change (`qplan._diff_sorted` + `under`, `qrowlint._under_tracked`, cached `jar_of_path`) the plan runs in
38 s, with 0 mismatches over 4415 + 3335 calls.
