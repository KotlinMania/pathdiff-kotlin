// Copyright 2012-2015 The Rust Project Developers. See the COPYRIGHT
// file at the top-level directory of this distribution and at
// http://rust-lang.org/COPYRIGHT.
//
// Licensed under the Apache License, Version 2.0 <LICENSE-APACHE or
// http://www.apache.org/licenses/LICENSE-2.0> or the MIT license
// <LICENSE-MIT or http://opensource.org/licenses/MIT>, at your
// option. This file may not be copied, modified, or distributed
// except according to those terms.

// Adapted from rustc's path relative routine.
// Reference revision: e1d0de82cc40b666b88d4a6d2c9dcbc81d7ed27f.

package io.github.kotlinmania.pathdiff

import io.github.kotlinmania.io.files.Path
import io.github.kotlinmania.rustlang.core.slice.isEmpty as sliceIsEmpty

internal sealed class Component {
    data class Prefix(
        val prefix: String,
    ) : Component()

    data object RootDir : Component()

    data object CurDir : Component()

    data object ParentDir : Component()

    data class Normal(
        val name: String,
    ) : Component()

    fun asString(): String =
        when (this) {
            is Prefix -> prefix
            is RootDir -> "/"
            is CurDir -> "."
            is ParentDir -> ".."
            is Normal -> name
        }
}

internal fun String.isAbsolutePath(): Boolean {
    if (startsWith('/') || startsWith('\\')) return true
    if (length >= 3 && this[0].isLetter() && this[1] == ':' && (this[2] == '/' || this[2] == '\\')) return true
    return false
}

internal fun String.pathComponents(): List<Component> {
    if (isEmpty()) return emptyList()
    val result = mutableListOf<Component>()
    var rest: String = this

    if (rest.length >= 2 && rest[1] == ':' && rest[0].isLetter()) {
        result.add(Component.Prefix(rest.substring(0, 2)))
        rest = rest.substring(2)
    }

    if (rest.startsWith('/') || rest.startsWith('\\')) {
        result.add(Component.RootDir)
        rest = rest.trimStart('/', '\\')
    }

    for (seg in rest.split('/', '\\')) {
        if (seg.isEmpty()) continue
        when (seg) {
            "." -> if (result.sliceIsEmpty()) result.add(Component.CurDir)
            ".." -> result.add(Component.ParentDir)
            else -> result.add(Component.Normal(seg))
        }
    }
    return result
}

internal fun List<Component>.toPathString(): String {
    val sb = StringBuilder()
    for (c in this) {
        val needsSeparator =
            sb.isNotEmpty() &&
                sb.last() != '/' &&
                !(sb.endsWith(':') && c is Component.RootDir)
        if (needsSeparator) sb.append('/')
        sb.append(c.asString())
    }
    return sb.toString()
}

internal fun <T> Iterator<T>.nextOrNull(): T? = if (hasNext()) next() else null

/**
 * Construct a relative path from a provided base directory path to the provided path.
 *
 * ```kotlin
 * assertEquals("..", diffPaths("/foo/bar", "/foo/bar/baz"))
 * assertEquals("baz", diffPaths("/foo/bar/baz", "/foo/bar"))
 * assertEquals("../quux", diffPaths("/foo/bar/quux", "/foo/bar/baz"))
 * assertEquals("../baz", diffPaths("/foo/bar/baz", "/foo/bar/quux"))
 * assertEquals("..", diffPaths("/foo/bar", "/foo/bar/quux"))
 *
 * assertEquals("/foo/bar", diffPaths("/foo/bar", "baz"))
 * assertEquals("../foo/bar", diffPaths("/foo/bar", "/baz"))
 * assertEquals("../foo", diffPaths("foo", "bar"))
 *
 * assertEquals(Path("baz"), diffPaths(Path("/foo/bar/baz"), Path("/foo/bar")))
 * ```
 */
public fun diffPaths(path: String, base: String): String? {
    val pathAbs = path.isAbsolutePath()
    val baseAbs = base.isAbsolutePath()

    if (pathAbs != baseAbs) {
        return if (pathAbs) path else null
    }

    val ita = path.pathComponents().iterator()
    val itb = base.pathComponents().iterator()
    val comps = mutableListOf<Component>()
    while (true) {
        val a = ita.nextOrNull()
        val b = itb.nextOrNull()
        if (a == null && b == null) break
        if (b == null) {
            comps.add(a!!)
            for (rest in ita) comps.add(rest)
            break
        }
        if (a == null) {
            comps.add(Component.ParentDir)
            continue
        }
        when {
            comps.sliceIsEmpty() && a == b -> {
            }

            b == Component.CurDir -> {
                comps.add(a)
            }

            b == Component.ParentDir -> {
                return null
            }

            else -> {
                comps.add(Component.ParentDir)
                while (itb.hasNext()) {
                    itb.next()
                    comps.add(Component.ParentDir)
                }
                comps.add(a)
                for (rest in ita) comps.add(rest)
                break
            }
        }
    }
    return comps.toPathString()
}

/**
 * Construct a relative [Path] from a provided [base] directory [Path] to the provided [path].
 */
public fun diffPaths(path: Path, base: Path): Path? =
    diffPaths(path.toString(), base.toString())?.let { Path(it) }

/**
 * Construct a relative [Path] from a provided [base] directory string to the provided [path].
 */
public fun diffPaths(path: Path, base: String): Path? =
    diffPaths(path.toString(), base)?.let { Path(it) }

/**
 * Construct a relative [Path] from a provided [base] directory [Path] to the provided [path] string.
 */
public fun diffPaths(path: String, base: Path): Path? =
    diffPaths(path, base.toString())?.let { Path(it) }
