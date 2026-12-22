package dev.partlore.tools.packer

import dev.partlore.core.packformat.PackFormat
import dev.partlore.tools.content.ship.Mode
import dev.partlore.tools.content.testing.ContentFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PackerTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun content(vararg boards: String) =
        ContentFixture(tmp.newFolder()).apply { boards.forEach { addBoard(it) } }

    private fun pack(fixture: ContentFixture, mode: Mode = Mode.RELEASE): Packer.Result =
        Packer(fixture.root, tmp.newFolder(), TODAY).pack(mode)

    private fun packed(fixture: ContentFixture): Packer.Result.Packed = pack(fixture) as Packer.Result.Packed

    @Test
    fun theSameContentGivesTheSameBytes() {
        val fixture = content("testmaker/a-board")
        assertEquals(packed(fixture).entry.sha256, packed(fixture).entry.sha256)
    }

    @Test
    fun packsAreIdenticalWhateverOrderFoldersWereCreatedIn() {
        val first = packed(content("testmaker/a-board", "testmaker/b-board"))
        val second = packed(content("testmaker/b-board", "testmaker/a-board"))
        assertEquals(first.entry.sha256, second.entry.sha256)
    }

    @Test
    fun theManifestDescribesThePackFile() {
        val result = packed(content("testmaker/a-board"))
        val manifest = File(result.file.parentFile, "manifest.json").readText()
        assertEquals(sha256(result.file), result.entry.sha256)
        assertTrue(manifest, manifest.contains("\"sha256\" : \"${result.entry.sha256}\""))
        assertTrue(manifest, manifest.contains("\"size\" : ${result.file.length()}"))
        assertTrue(manifest, manifest.contains("\"schemaVersion\" : ${PackFormat.SCHEMA_VERSION}"))
        assertEquals("partlore-content-0.0.1.db", result.file.name)
    }

    @Test
    fun invalidContentIsNotPacked() {
        val fixture = content("testmaker/a-board")
        fixture.edit("parts/testmaker/a-board/part.yaml") { it.replace("source: s2, section", "source: s9, section") }
        assertTrue(pack(fixture) is Packer.Result.Invalid)
    }

    @Test
    fun anEmptyContentFolderPacksAnEmptyPack() {
        val result = packed(content())
        assertEquals(0, result.entry.parts)
        assertEquals("0", single(result.file, "SELECT count(*) FROM part"))
    }

    @Test
    fun previewPacksSayTheyArePreviews() {
        val fixture = content("testmaker/a-board")
        fixture.edit("parts/testmaker/a-board/part.yaml") { it.replace("level: checked", "level: draft") }
        val result = pack(fixture, Mode.PREVIEW) as Packer.Result.Packed
        assertTrue(result.entry.preview)
        assertEquals("1", single(result.file, "SELECT value FROM meta WHERE key = 'preview'"))
        assertEquals("testmaker/a-board", single(result.file, "SELECT id FROM part"))
    }

    // ADR 0010: an imported board ships as a part with its sources, but its pins wait for a check.
    @Test
    fun importedPinsShipOnlyInPreviewPacks() {
        val fixture = content("testmaker/a-board")
        fixture.edit("parts/testmaker/a-board/pins.yaml") {
            it.replace(
                "  level: checked\n  checked_by: [tester]\n  checked_on: 2026-01-01\n  against: [s1]\n",
                "  level: imported\n" +
                    "  imported_from: { importer: test-importer, source: s1, ref: pins.rst, on: 2026-01-01 }\n",
            )
        }
        // Imported boards have no gotchas yet: checked gotchas can't name unchecked pins.
        File(fixture.root, "parts/testmaker/a-board/gotchas.yaml").delete()
        val result = pack(fixture)
        check(result is Packer.Result.Packed) {
            (result as Packer.Result.Invalid).diagnostics.joinToString("\n") { it.plain("") }
        }
        val release = result.file
        val preview = (pack(fixture, Mode.PREVIEW) as Packer.Result.Packed).file
        val pins = "SELECT count(*) FROM pin WHERE part_id = 'testmaker/a-board'"
        assertEquals("1", single(release, "SELECT count(*) FROM part"))
        assertEquals("0", single(release, pins))
        assertNotEquals("0", single(release, "SELECT count(*) FROM source"))
        assertNotEquals("0", single(preview, pins))
    }
}
