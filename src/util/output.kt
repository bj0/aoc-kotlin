package util

import java.nio.file.Path
import kotlin.LazyThreadSafetyMode
import kotlin.io.path.isReadable
import kotlinx.serialization.Serializable

private val searchPaths: List<Path> by
  lazy(LazyThreadSafetyMode.NONE) {
    listOfNotNull(
        findDirectoryInAncestors("output"),
      )
      .also { require(it.isNotEmpty()) { "Could not locate input directory" } }
  }

private fun findFile(path: String) = searchPaths.firstNotNullOfOrNull {
  it.resolve(path).takeIf(Path::isReadable)
}

@Serializable data class Answer(val result: String, val timestamp: String)

@Serializable data class Record(val key: PuzKey, val answer: List<Answer>)
