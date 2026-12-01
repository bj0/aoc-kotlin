package util

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

fun findDirectoryInAncestors(name: String): Path? =
  generateSequence(Paths.get("").toAbsolutePath()) { it.parent }
    .map { it.resolve(name) }
    .firstOrNull { Files.isDirectory(it) }
