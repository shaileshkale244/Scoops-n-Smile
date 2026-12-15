# CLAUDE.md

## Context Management
- Always read `DEVELOPMENT_PROGRESS.md` before starting a new task.
- Reuse existing conversation context whenever available.
- Do not repeatedly analyze unchanged files.
- Do not scan the entire codebase for every request.
- Inspect only relevant files and their dependencies.
- Use existing implementation details and architectural decisions.

## Incremental Development
- Continue from the existing code.
- Never unnecessarily rewrite working modules.
- Avoid duplicate implementations.
- Preserve existing functionality and API contracts.
- Preserve user modifications and uncommitted changes.
- Do not modify unrelated files.
- Identify dependencies before making changes.

## Git-Based Change Tracking
Use Git as the source of truth.

Before modifying code, inspect:
- `git status --short`
- Relevant `git diff`
- Recent commits when necessary.

Never overwrite or discard existing user changes.

Do not assume every uncommitted change was made by you.

## Progress Updates
After every logical development task:
- Update `DEVELOPMENT_PROGRESS.md`.
- Record actual files modified.
- Record implementation details.
- Record test results.
- Record pending work.
- Update `CHANGELOG.md` for meaningful changes.
- Update `README.md` only when documentation needs updating.

## Workflow Optimization
- Maintain awareness of files already inspected during the current session.
- Reuse previously established knowledge when the files have not changed.
- Use Git to identify changed files.
- Re-read files only when they have changed or when additional context is necessary.
- Explore dependent classes only when required.
- Avoid unnecessary directory listings and repetitive searches.
- Do not sacrifice correctness or security to reduce file exploration.
