package io.github.kotlinmania.pathdiff

import io.github.kotlinmania.io.files.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class ParentDirTest {
    @Test
    fun testParentDirDiff() {
        assertEquals("..", diffPaths("/a/b", "/a/b/c"))
        assertEquals("..", diffUtf8Paths("/a/b", "/a/b/c"))
        assertEquals("c", diffPaths("/a/b/c", "/a/b"))
        assertEquals("c", diffUtf8Paths("/a/b/c", "/a/b"))

        assertEquals(Path(".."), diffPaths(Path("/a/b"), Path("/a/b/c")))
        assertEquals(Path(".."), diffUtf8Paths(Path("/a/b"), Path("/a/b/c")))
        assertEquals(Path("c"), diffPaths(Path("/a/b/c"), Path("/a/b")))
        assertEquals(Path("c"), diffUtf8Paths(Path("/a/b/c"), Path("/a/b")))
    }
}
