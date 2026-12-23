# Offline Translation Import Format

Selah ships **without** hardcoded scripture and stores imported translations locally inside its Room SQLite database with automatic FTS4 full-text indexing.

You can import any properly formatted translation file via **Settings → Offline Translations → Import Translation File**.

## Supported Formats

### 1. JSON (`.json`)

```json
{
  "code": "MYTRANS",
  "name": "My Offline Translation",
  "language": "en",
  "copyright": "Optional copyright notice",
  "license": "Optional license label",
  "description": "Optional description",
  "books": [
    {
      "number": 1,
      "name": "Book Name",
      "shortName": "BK",
      "testament": "OT",
      "chapters": [
        {
          "number": 1,
          "verses": [
            {
              "number": 1,
              "text": "Placeholder verse text line one.",
              "heading": "Optional section heading"
            },
            {
              "number": 2,
              "text": "Placeholder verse text line two."
            }
          ]
        }
      ]
    }
  ]
}
```

- `testament`: `"OT"`, `"NT"`, or `"OTHER"`.
- `number`: canonical book ordering integer (`1..66` or any custom range).
- Re-importing a file with the same `code` cleanly replaces that translation while preserving your canonical bookmarks and personal notes.

### 2. Tab-Separated (`.tsv`) or Pipe-Separated (`.txt`)

Each non-empty line (lines starting with `#` are ignored):

```text
bookNumber|bookName|shortName|testament|chapter|verse|text|optionalHeading
```

Example:

```text
1|Book Name|BK|OT|1|1|Placeholder verse text line one.|Optional Heading
1|Book Name|BK|OT|1|2|Placeholder verse text line two.
```

Tab-separated (`\t`) files use the exact same column order.
