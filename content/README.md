# Content

Everything the app knows about parts lives here as text files, licensed CC BY-SA 4.0 (see
[LICENSE](LICENSE)). The tools in `tools/` check these files and build the content pack the app
reads.

## Layout

```
version.txt              version of the content pack
categories.yaml          the category tree of the Library tab
tags.yaml                tags parts may use
schema/                  the rules for every file (JSON Schema) and the allowed spec keys
parts/<maker>/<part>/    one folder per part; the folder path is the part's id
  part.yaml              name, maker, kind, specs, I²C addresses, status
  sources.yaml           the documents every fact comes from
  pins.yaml              every pin, by header (optional)
  gotchas.yaml           traps the datasheet doesn't make obvious (optional)
  article.md             a longer text in our own words (optional)
glossary/                words the gotchas link to
  terms.yaml             each word with a short definition, status
  sources.yaml           the pages the definitions come from
import/<importer>/       hints a person writes for an importer, one file per board
```

Each YAML file starts with a `# yaml-language-server: $schema=…` line. Editors with YAML
language support, such as VS Code with the Red Hat YAML extension, use it to autocomplete keys
and underline mistakes while you type.

## Adding a part

1. Make the folder `parts/<maker>/<part>/`. The maker is the manufacturer's name in lowercase
   with hyphens; the part is its name the same way. The id never changes once published.
2. List every document in `sources.yaml` with its link, the date you downloaded it and its
   licence. PDFs also need their version and the SHA-256 of the exact file you read. Datasheets
   are `license: link-only`: we store facts and where they are, never copied text or pictures.
3. Write `part.yaml`, `pins.yaml` and `gotchas.yaml` with every value cited:
   - PDF documents: `page`, the page number your PDF viewer shows (the first page of the file
     is 1).
   - Web pages: `section`, the heading the value is under.
   - Open datasets: `ref`, the path inside the dataset.
4. Leave out anything a document doesn't state clearly. Missing is better than wrong.
5. Start with `status: { level: draft }` and run the checks below.

## Glossary links

Write `[[word]]` in a gotcha's `body` to link it to `glossary/terms.yaml`. The word must match a
term's `term` or one of its `aliases`; upper and lower case don't matter. Links only work
in a gotcha's body, on a whole word: `USB-to-[[UART]]` would hide the gotcha from search. Link a word
once per gotcha, and only where the definition fits that board.

## Where headers sit (`edges`)

The pinout viewer draws each header on the side of the board where it really is. Every header in
`pins.yaml` says so in `edges`: one or more runs, in pin order, each with its own source.

```yaml
# ESP32-DevKitC V4: J2 runs down the left edge, pin 1 (3V3) at the top.
edges:
  - { edge: left, pins: 19, first: top, source: s4, page: 1 }

# ESP32-WROOM-32E: the pads wrap around the module, so the header has three runs.
edges:
  - { edge: left, pins: 14, first: top, source: s1, page: 10 }
  - { edge: bottom, pins: 10, first: left, source: s1, page: 10 }
  - { edge: right, pins: 14, first: bottom, source: s1, page: 10 }
```

- `first` is the end of the run where its first pin is.
- `row1` is only for 2-row headers: the side row 1 is on.
- `order` sorts runs that share an edge: top to bottom on the sides, left to right on the top and
  bottom.
- `edge: inside` is for a header away from the edges; it also needs `run: vertical` or
  `run: horizontal`.

The runs of a header must add up to its pins per row. Check `first` against a photo or drawing of
the real board: a header drawn backwards shows the wrong pins at the bench.

## Importing a board from Espressif's esp-dev-kits

Espressif's board user guides (the esp-dev-kits repository, Apache-2.0) list each header's pins in
tables. `tools:importer` turns those tables into `pins.yaml`. What the tables don't say, a person
writes in a hints file, each value with its source: which edge each header is on and where pin 1
is, the pitch, how safe each pin is (strapping, flash and PSRAM pins, the USB-to-UART pins), its
voltage and 5 V tolerance, and board labels where the board prints something other than the guide.

1. Get the guide: `git clone --filter=blob:none --sparse https://github.com/espressif/esp-dev-kits.git`,
   then `git sparse-checkout set docs/en/<board>` inside it.
2. Write `import/esp-dev-kits/<board>.yaml`; start from an existing one. Every pin needs `safe`,
   and anything more than an ordinary pin needs `cites`.
3. Run `./gradlew :tools:importer:importEspDevKits -Pcheckout=<the clone> -Pboard=<board>`. It
   writes `parts/espressif/<board>/` at level `imported` and lists what to look at: footnotes,
   pins the guide's notes name, and words that aren't pin functions.
4. Run `./gradlew validateContent`, then `contentChecklist` to list what to check on the board.
5. When every value has been checked against the place it cites, set `checked` in each file's
   `status`. The importer never overwrites those files after that.

The importer stops instead of guessing: an unknown signal name, a pin without `safe`, or a guide
with local changes. See [ADR 0013](../docs/adr/0013-importers-write-facts-people-write-judgments.md).

## Status levels

| Level | Meaning | In release packs |
|---|---|---|
| `draft` | Work in progress | No (preview packs only) |
| `imported` | Copied by a tool from an open dataset; not checked yet | The part yes; its pins and gotchas no |
| `checked` | Every value was compared with its cited place | Yes |
| `verified` | Two different people checked independently | Yes |
| `needs-review` | A source changed or a problem was reported | Yes, marked as needing review |
| `disputed` | Sources disagree | Yes, marked as disputed |

`part.yaml`, `pins.yaml` and `gotchas.yaml` each have their own status. Gotchas are written by
people, so `gotchas.yaml` is never `imported`.

`glossary/terms.yaml` has one status for all terms and is never `imported` either. The app can't mark a
term as disputed yet, so a release pack needs the glossary to be `checked` or `verified`.

## Commands

| Command | What it does |
|---|---|
| `./gradlew validateContent` | Checks every rule; problems print as `content/…:line:column` |
| `./gradlew contentChecklist -Ppart=<maker>/<part>` | Writes a checklist grouped by document and page to `build/content/checklists/` |
| `./gradlew :tools:importer:importEspDevKits -Pcheckout=<clone> -Pboard=<board>` | Imports a board from a local esp-dev-kits clone and its hints file |
| `./gradlew packContent` | Builds the release pack in `build/content/pack/`; with `-Ppreview`, a pack that includes drafts in `build/content/preview/` |
