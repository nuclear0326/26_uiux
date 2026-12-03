# Development history integration

This integration connects the original development commits from the three remote
branches to the default branch. Original commit IDs, authors, emails and dates
are preserved. No squash, rebase or force push is used.

Baseline: `13501d6816104c9a704e65b99859ff34ec4cb1a0` (final v176).

| Branch | Integrated tip | Treatment |
| --- | --- | --- |
| feature/past-bookshelf-puzzle | ef5f49a6647cb2a8f8c4d9ed2a24fbbfe02a0bd7 | Retain final implementation; connect original development history |
| feature/seed-planting-puzzle | 7446681bfc9ccdce73ea1e0af9ee5dccf9a9b5bf | Preserve prototype history only; prototype remains excluded from the game |
| 미래-시간대 | 7f144a9bce7f4167f7e581008db4f3401656d998 | Retain final implementation; connect original development history |

`MINIGAME_INTEGRATION_V123.md` records that selected bookshelf and future-era
functionality was previously ported without merging complete branches, and that
the unfinished seed prototype was excluded. Consequently these merges use the
Git `ours` strategy to preserve the final tree instead of restoring superseded
code. This is history integration, not adoption of every branch change.

The tree immediately after the three merges is identical to the baseline.
Only this documentation is added afterward. Branches are not deleted.

Original non-merge commit counts across the integrated history:

- Tom Go / TaeWon01: 31
- a01038967053-alt: 11
- nuclear0326: 14 (before this documentation commit)

GitHub Contributors applies its own date, identity, empty-commit and merge-commit
filters. These Git counts do not guarantee identical or immediate dashboard counts.
