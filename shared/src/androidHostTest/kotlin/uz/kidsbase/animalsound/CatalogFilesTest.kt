package uz.kidsbase.animalsound

import uz.kidsbase.animalsound.feature.animals.data.AnimalRepositoryImpl
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Host (JVM) testi: katalog va diskdagi tovush fayllari mos bo'lishi shart. cwd = shared/. */
class CatalogFilesTest {
    private val dir = File("src/commonMain/composeResources/files/animals")
    private val all = AnimalRepositoryImpl().all()

    @Test
    fun everySoundAnimalHasNonEmptyMp3() {
        assertTrue(dir.isDirectory, "missing dir ${dir.absolutePath}")
        val missing = all.filter { it.hasSound }
            .filter { File(dir, "${it.id}.mp3").let { f -> !f.isFile || f.length() < 1000 } }
        assertTrue(missing.isEmpty(), "no file for: ${missing.map { it.id }}")
    }

    @Test
    fun noOrphanOrUnflaggedSoundFiles() {
        val files =
            dir.listFiles { f -> f.extension == "mp3" }.orEmpty().map { it.nameWithoutExtension }
                .toSet()
        val flagged = all.filter { it.hasSound }.map { it.id }.toSet()
        assertEquals(flagged, files, "mp3 files and hasSound flags differ")
    }

    @Test
    fun totalSoundsSizeUnderBudget() {
        val total = dir.listFiles().orEmpty().sumOf { it.length() }
        assertTrue(total < 25L * 1024 * 1024, "sounds $total bytes")
    }
}
