# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 1/2 (50.0%)
- **Function parity:** 8/14 matched (target 11) — 57.1%
- **Class/type parity:** 1/2 matched (target 5) — 50.0%
- **Combined symbol parity:** 9/16 matched (target 16) — 56.2%
- **Average inline-code cosine:** 0.14 (function body across 1 matched files)
- **Average documentation cosine:** 0.00 (doc text across 1 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 1 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. parse

- **Target:** `mime.Parse`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 71608.6
- **Functions:** 8/14 matched (target 11)
- **Missing functions:** `new`, `next`, `test_lookup_tables`, `test_parse_iterator`, `test_parse_iterator_invalid`, `test_parse_iterator_all_invalid`
- **Types:** 1/2 matched (target 5)
- **Missing types:** `Item`
- **Tests:** 0/3 matched

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

