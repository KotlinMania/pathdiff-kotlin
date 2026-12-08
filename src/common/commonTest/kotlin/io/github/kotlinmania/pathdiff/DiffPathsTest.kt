package io.github.kotlinmania.pathdiff

import io.github.kotlinmania.io.files.Path
import kotlin.test.Test
import kotlin.test.assertEquals

internal fun abs(path: String): String = "/$path"

internal fun assertDiffPaths(
    path: String,
    base: String,
    expected: String?,
) {
    assertEquals(expected, diffPaths(path, base))
    assertEquals(expected, diffUtf8Paths(path, base))
}

internal fun assertDiffKmPaths(
    path: String,
    base: String,
    expected: String?,
) {
    val expectedPath = expected?.let { Path(it) }
    assertEquals(expectedPath, diffPaths(Path(path), Path(base)))
    assertEquals(expectedPath, diffPaths(Path(path), base))
    assertEquals(expectedPath, diffPaths(path, Path(base)))
    assertEquals(expectedPath, diffUtf8Paths(Path(path), Path(base)))
    assertEquals(expectedPath, diffUtf8Paths(Path(path), base))
    assertEquals(expectedPath, diffUtf8Paths(path, Path(base)))
}

class DiffPathsTest {
    @Test
    fun testAbsolute() {
        assertDiffPaths(abs("foo"), abs("bar"), "../foo")
        assertDiffPaths(abs("foo"), "bar", abs("foo"))
        assertDiffPaths("foo", abs("bar"), null)
        assertDiffPaths("foo", "bar", "../foo")

        assertDiffKmPaths(abs("foo"), abs("bar"), "../foo")
        assertDiffKmPaths(abs("foo"), "bar", abs("foo"))
        assertDiffKmPaths("foo", abs("bar"), null)
        assertDiffKmPaths("foo", "bar", "../foo")
    }

    @Test
    fun testWindowsDriveAbsolute() {
        fun winAbs(path: String): String = "C:\\$path"
        assertDiffPaths(winAbs("foo"), winAbs("bar"), "../foo")
        assertDiffPaths(winAbs("foo"), "bar", winAbs("foo"))
        assertDiffPaths("foo", winAbs("bar"), null)
    }

    @Test
    fun testDocumentationExamples() {
        assertDiffPaths("/foo/bar", "/foo/bar/baz", "..")
        assertDiffPaths("/foo/bar/baz", "/foo/bar", "baz")
        assertDiffPaths("/foo/bar/quux", "/foo/bar/baz", "../quux")
        assertDiffPaths("/foo/bar/baz", "/foo/bar/quux", "../baz")
        assertDiffPaths("/foo/bar", "/foo/bar/quux", "..")

        assertDiffPaths("/foo/bar", "baz", "/foo/bar")
        assertDiffPaths("/foo/bar", "/baz", "../foo/bar")
        assertDiffPaths("foo", "bar", "../foo")

        assertDiffKmPaths("/foo/bar", "/foo/bar/baz", "..")
        assertDiffKmPaths("/foo/bar/baz", "/foo/bar", "baz")
        assertDiffKmPaths("/foo/bar/quux", "/foo/bar/baz", "../quux")
        assertDiffKmPaths("/foo/bar/baz", "/foo/bar/quux", "../baz")
        assertDiffKmPaths("/foo/bar", "/foo/bar/quux", "..")
        assertDiffKmPaths("/foo/bar", "baz", "/foo/bar")
        assertDiffKmPaths("/foo/bar", "/baz", "../foo/bar")
        assertDiffKmPaths("foo", "bar", "../foo")
    }

    @Test
    fun testIdentity() {
        assertDiffPaths(".", ".", "")
        assertDiffPaths("../foo", "../foo", "")
        assertDiffPaths("./foo", "./foo", "")
        assertDiffPaths("/foo", "/foo", "")
        assertDiffPaths("foo", "foo", "")

        assertDiffPaths("../foo/bar/baz", "../foo/bar/baz", "")
        assertDiffPaths("foo/bar/baz", "foo/bar/baz", "")

        assertDiffKmPaths(".", ".", "")
        assertDiffKmPaths("../foo", "../foo", "")
        assertDiffKmPaths("./foo", "./foo", "")
        assertDiffKmPaths("/foo", "/foo", "")
        assertDiffKmPaths("foo", "foo", "")
        assertDiffKmPaths("../foo/bar/baz", "../foo/bar/baz", "")
        assertDiffKmPaths("foo/bar/baz", "foo/bar/baz", "")
    }

    @Test
    fun testSubset() {
        assertDiffPaths("foo", "fo", "../foo")
        assertDiffPaths("fo", "foo", "../fo")

        assertDiffKmPaths("foo", "fo", "../foo")
        assertDiffKmPaths("fo", "foo", "../fo")
    }

    @Test
    fun testEmpty() {
        assertDiffPaths("", "", "")
        assertDiffPaths("foo", "", "foo")
        assertDiffPaths("", "foo", "..")

        assertDiffKmPaths("", "", "")
        assertDiffKmPaths("foo", "", "foo")
        assertDiffKmPaths("", "foo", "..")
    }

    @Test
    fun testRelative() {
        assertDiffPaths("../foo", "../bar", "../foo")
        assertDiffPaths("../foo", "../foo/bar/baz", "../..")
        assertDiffPaths("../foo/bar/baz", "../foo", "bar/baz")

        assertDiffPaths("foo/bar/baz", "foo", "bar/baz")
        assertDiffPaths("foo/bar/baz", "foo/bar", "baz")
        assertDiffPaths("foo/bar/baz", "foo/bar/baz", "")
        assertDiffPaths("foo/bar/baz", "foo/bar/baz/", "")

        assertDiffPaths("foo/bar/baz/", "foo", "bar/baz")
        assertDiffPaths("foo/bar/baz/", "foo/bar", "baz")
        assertDiffPaths("foo/bar/baz/", "foo/bar/baz", "")
        assertDiffPaths("foo/bar/baz/", "foo/bar/baz/", "")

        assertDiffPaths("foo/bar/baz", "foo/", "bar/baz")
        assertDiffPaths("foo/bar/baz", "foo/bar/", "baz")
        assertDiffPaths("foo/bar/baz", "foo/bar/baz", "")

        assertDiffKmPaths("../foo", "../bar", "../foo")
        assertDiffKmPaths("../foo", "../foo/bar/baz", "../..")
        assertDiffKmPaths("../foo/bar/baz", "../foo", "bar/baz")
        assertDiffKmPaths("foo/bar/baz", "foo", "bar/baz")
        assertDiffKmPaths("foo/bar/baz", "foo/bar", "baz")
        assertDiffKmPaths("foo/bar/baz/", "foo/bar/", "baz")
    }

    @Test
    fun testCurrentDirectory() {
        assertDiffPaths(".", "foo", "../.")
        assertDiffPaths("foo", ".", "foo")
        assertDiffPaths("/foo", "/.", "foo")

        assertDiffKmPaths(".", "foo", "../.")
        assertDiffKmPaths("foo", ".", "foo")
        assertDiffKmPaths("/foo", "/.", "foo")
    }

    @Test
    fun testBaseWithParentDirAndRoot() {
        assertDiffPaths("foo", "../bar", null)
        assertDiffPaths("foo/bar", "foo/../baz", null)
        assertDiffPaths("/", "/foo", "..")
        assertDiffPaths("/foo", "/", "foo")

        assertDiffKmPaths("foo", "../bar", null)
        assertDiffKmPaths("foo/bar", "foo/../baz", null)
        assertDiffKmPaths("/", "/foo", "..")
        assertDiffKmPaths("/foo", "/", "foo")
    }
}
