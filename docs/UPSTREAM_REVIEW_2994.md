# Upstream PR #2994 review — Python parity tooling compatibility

**Upstream PR:** [ryanbr/noop#2994](https://github.com/ryanbr/noop/pull/2994)  
**Title:** `fix(tools): parity ledger crashes on Python <3.12 + malformed radix literal; de app-name placeholder`  
**Author:** @evoveotech  
**Classification:** Tooling bug fix + localization correction  
**Diff:** 3 files, 11 additions, 8 deletions  
**Related issue:** none identified.  
**PR discussion:** no comments, review submissions or inline review threads returned.

## Reported defects and upstream changes

| Area | Reported defect | Upstream change |
|---|---|---|
| Python archive extraction | `tarfile.extractall(filter="data")` raises `TypeError` on runtimes that do not accept the `filter` argument. | Skip the filter when `sys.version_info < (3, 12)`. |
| Parity number parser | A malformed radix literal can raise `ValueError` from `int(..., 0)` instead of being treated as an invalid literal. | Catch `ValueError` and re-raise `decimal.InvalidOperation`. |
| German localization | One string contains the placeholder `xnoopx` rather than the product name. | Replace it with `NOOP`. |

The PR does not add tests. The current repository has parser tests for valid radix values, but no regression test for malformed radix literals or compatibility of archive extraction across Python versions.

## Independent review findings

### 1. Python version check is too coarse

The upstream PR uses `sys.version_info >= (3, 12)` to decide whether to pass `filter="data"`. Python's official documentation says extraction filters were added in 3.12 **and backported to older maintenance releases**, including Python 3.11.4 and 3.10.12. It explicitly recommends feature detection with `hasattr(tarfile, "data_filter")`, not a Python version comparison:

- [Python 3.11 tarfile documentation](https://docs.python.org/3.11/library/tarfile.html)
- [Python 3.13 tarfile documentation — supporting older versions](https://docs.python.org/3.13/library/tarfile.html)

A version check at 3.12 would unnecessarily disable the safety filter on supported 3.11.4+ runtimes. The fork implementation should use capability detection.

### 2. Do not silently weaken archive extraction security

The `data` extraction filter rejects dangerous paths, links and special files. The parity tools extract GitHub source archives into temporary directories. If a runtime has no `tarfile.data_filter`, silently falling back to unrestricted extraction would make the tool run but weaken its archive safety. The fork should fail clearly on a runtime without the safe filter, or explicitly document and test any trusted-archive fallback. The preferred implementation is fail-closed.

### 3. Current CI does not cover the reported runtime

The Linux Tools Python workflow currently runs only Python 3.12. The PR's Python-compatibility claim would not be independently verified by that workflow. Add a Python 3.11 + 3.12 matrix to the Linux Tools leg; GitHub's Python 3.11 runner resolves to a maintenance release that includes the backported filter.

### 4. Missing regression coverage

Add tests for:
- `0x_`, `0b_` and `0o_` returning `None` rather than raising `ValueError`.
- The safe `data` filter being passed when `tarfile.data_filter` exists.
- Fail-closed behaviour when the runtime lacks `data_filter`.
- A parent-traversal tar member being rejected by the data filter.
- The same Tools suite running on Python 3.11 and 3.12.

### 5. Existing codebase applicability

The same three unguarded `extractall(..., filter="data")` calls and the uncaught radix conversion are present in our fork. Both `parity_ledger.py` and `parity_ratchet.py` already import `sys`; a shared extraction helper in `parity_ledger.py` can remove the duplicated compatibility logic and be reused by `parity_ratchet.py`.

## Proposed fork implementation

1. Add a shared `_extractall_data(bundle, destination)` helper in `Tools/parity_ledger.py`.
2. Use `callable(getattr(tarfile, "data_filter", None))` for capability detection. Pass `filter="data"` when available; otherwise raise a clear error rather than extract an untrusted archive without filtering.
3. Replace all three direct extraction calls in `parity_ledger.py` and `parity_ratchet.py` with the helper.
4. Catch `ValueError` from radix conversion and normalize it to `InvalidOperation`.
5. Add the parser and archive-safety regression tests.
6. Correct the German `xnoopx` placeholder.
7. Expand the Linux Tools Python CI matrix to Python 3.11 and 3.12.

## Acceptance criteria

- [x] Malformed radix literals return `None` without crashing the ledger.
- [x] All three archive extraction paths use the shared safe helper.
- [x] Python 3.11.4+ and 3.12 retain the `data` filter.
- [x] Runtimes without a safe filter fail clearly before extracting.
- [x] Parent-traversal archive test is rejected.
- [x] Linux Tools Python suite passes on Python 3.11 and 3.12.
- [x] Parity governance / ratchet CI passes.
- [x] German localization placeholder is corrected and source hygiene passes.

**Disposition (2026-12-23): VERIFIED in the fork.** The fork implementation intentionally tightens the upstream proposal to preserve archive-extraction safety.


## Verification evidence (2026-12-23)

- Implementation: [`c526e59`](https://github.com/binesheb/noop/commit/c526e5982aa14fb87a8e7ad243c8b864e8f62e73); German localization: [`eff804e`](https://github.com/binesheb/noop/commit/eff804eb727452505a1faba0cb3fca303eec190a).
- Current source at `66b232a` has the shared capability-gated helper, all three callers, malformed radix normalization, and regression tests in `Tools/tests/test_parity_ledger.py`.
- [Tools Python CI](https://github.com/binesheb/noop/actions/runs/50635146491): both Python 3.11 and 3.12 jobs passed every test step. [Parity Governance CI](https://github.com/binesheb/noop/actions/runs/50635146537): passed.
- Localization commit: [Android CI](https://github.com/binesheb/noop/actions/runs/50635423763), [i18n Coverage](https://github.com/binesheb/noop/actions/runs/50635423870), [Source Hygiene](https://github.com/binesheb/noop/actions/runs/50635423800), [Apple build](https://github.com/binesheb/noop/actions/runs/50635423876) all passed.
- Reviewer: independent repository inspection, 2026-12-23. Residual risk: runtimes without security-backported tar filtering intentionally fail closed; no physical Android device test is claimed.
