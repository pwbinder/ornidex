# Ornidex

- Work on a feature branch. Never commit directly to main.
- Show me the diff before committing.
- Never read, print or commit credentials, tokens or .env files.
- Never commit eBird data files.
- Ask before any command that creates, changes or deletes AWS resources.

## Keep the documents current

- `docs/SPEC.md` is the source of truth. `docs/ARCHITECTURE.md` holds the diagrams.
- `docs/METHODS.md` explains the counting rules to website visitors. Update it whenever those rules, the labels or the data source change.
- When a change affects product behavior, the data model, the API, hosting, the data import or the development setup, update both documents where they apply, in the same commit as the code. Change the "Updated" date too.
- Label every design choice decided, proposed or open. Mark something decided only when Peter says so.
- Ask Peter before making a design decision the spec does not cover, or before writing code that contradicts it.
- Before finishing a task, compare the change with both documents, and tell Peter what you updated or that no update was needed.

The current spec:

@docs/SPEC.md
