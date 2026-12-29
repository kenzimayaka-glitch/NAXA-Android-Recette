package cm.naxa.widemeet

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

internal class WideMeetNavigator {
    val stacks = List(5) { mutableStateListOf("") }
    var selected by mutableIntStateOf(0)
        private set

    fun select(index: Int, root: Boolean = false) {
        if (index !in stacks.indices) return
        if (index == selected || root) {
            val stack = stacks[index]
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
        }
        selected = index
    }

    fun open(route: String) {
        val stack = stacks[selected]
        if (route.isEmpty()) { back(); return }
        val existing = stack.indexOf(route)
        if (existing < 0) stack.add(route)
        else while (stack.lastIndex > existing) stack.removeAt(stack.lastIndex)
    }

    fun back() {
        val stack = stacks[selected]
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
        else selected = 0
    }

    companion object {
        // Save route names only. Messages, meeting data and credentials never enter this bundle.
        val PublicSaver = listSaver<WideMeetNavigator,String>(
            save = { state -> listOf(state.selected.toString()) + state.stacks.map { it.joinToString("\u001f") } },
            restore = { rows ->
                WideMeetNavigator().apply {
                    if (rows.size == 6) {
                        selected = rows[0].toIntOrNull()?.coerceIn(0,4) ?: 0
                        stacks.forEachIndexed { i, stack ->
                            stack.addAll(rows[i+1].split('\u001f').filter { it.isNotEmpty() }.distinct())
                        }
                    }
                }
            }
        )
    }
}

