# 0014. How search reads the pack

- Status: accepted
- Date: 2026-11-01

## Context

ADR 0009 puts an FTS5 index with the trigram tokenizer in the pack. A trigram index cuts text into
3-letter pieces, which brings three surprises:

- A word under 3 letters finds nothing, and there is no error. "D4" and "3C" look like they don't
  exist.
- A query with a space is one phrase, so "esp32 gpio" must appear in one row. Part names and pin
  names are separate rows.
- Each row's kind and part are not in the index, so asking for "pins only" still reads every row
  that matches. "gpio" matches every pin of every board.

## Decision

Search splits the text into words, then asks for each group in the way that stays fast at any size:

- **Parts:** a part must match every word in its name, maker or an alias. These tables are small, so
  `LIKE` is fine and works for any word length.
- **Pins:** one word names the pin; every other word names its part. "esp32 gpio 34" is pin GPIO34 on
  the parts called esp32.
  - An exact name goes through the index on `pin_alias.label_lower`, at any length. A plain number
    also tries the usual prefixes: 34 means GPIO34, GP34, IO34, D34 and A34.
  - Part of a name needs 3 letters. Alone it uses the trigram index; with other words it reads the
    names of at most 100 matching parts, never the whole table.
  - One pass over the parts finds, for every word at once, the parts the other words name.
- **Gotchas:** every word is in the gotcha or names its part, and at least one is in the gotcha.
  Danger comes first.

"gpio 34" joins into `gpio34`, because people type both. Words people bring from web searches are
dropped when other words remain: "pins", "pinout", and "pin" before a pin name. So "uno pin d4" and
"esp32 pinout" find what they ask for, while "pin header" stays two words. Words are quoted for FTS5 and escaped for
`LIKE`, so `"`, `*` and `%` are ordinary letters. A long paste is cut to 6 words of 64 letters.

Each list stops at 30 results. When something was cut the screen says so, because a missing result
must never look like a part or pin that doesn't exist.

## Consequences

- No pack format change. Packs hold only data that ships, so pins nobody has checked can't be found.
- Only pin names are searched. "SDA" finds a pin only if SDA is one of its names; searching functions
  would need them in the index.
- Rare words in the very last parts of a big maker can be cut by the 100-part limit. The screen says
  there is more.
- Past 30 exact pin hits, the list is cut by part id and then sorted by name, so it can skip a board.
  The screen says there is more. Cutting by name would sort every hit: 0.2 to 13.6 ms per word.
- I²C addresses, glossary terms and tools join the results when that content exists. The speed test
  covers the slow shapes on a 5,000-part pack.
