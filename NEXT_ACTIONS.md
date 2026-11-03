# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 2/2 (100.0%)
- **Function parity:** 41/62 matched (target 66) — 66.1%
- **Class/type parity:** 12/13 matched (target 26) — 92.3%
- **Combined symbol parity:** 53/75 matched (target 92) — 70.7%
- **Average inline-code cosine:** 0.16 (function body across 2 matched files)
- **Average documentation cosine:** 0.40 (doc text across 2 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 2 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. lib

- **Target:** `mime.Mime`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 185908.6
- **Functions:** 30/48 matched (target 54)
- **Missing functions:** `fmt`, `has_params`, `eq`, `partial_cmp`, `cmp`, `hash`, `eq`, `eq`, `as_ref`, `fmt`, `fmt`, `eq`, `eq`, `as_ref`, `from`, `fmt`, `fmt`, `fmt`
- **Types:** 11/11 matched (target 20)
- **Missing types:** _none_
- **Tests:** 11/12 matched

### 2. parse

- **Target:** `mime.Parse`
- **Similarity:** 0.19
- **Dependents:** 0
- **Priority Score:** 41608.1
- **Functions:** 11/14 matched (target 12)
- **Missing functions:** `fmt`, `new`, `next`
- **Types:** 1/2 matched (target 6)
- **Missing types:** `Item`
- **Tests:** 3/3 matched

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

