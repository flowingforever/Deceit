package io.github.flowingforever.deceit.util

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.minecraft.network.chat.MutableComponent

object MessageUtil {

    fun formatComponent(message: String, vararg resolvers: TagResolver): MutableComponent {
        return FormattingUtil.parse("<red>\uD83D\uDDE1</red> $message", *resolvers)
    }

    fun formatLang(key: String, vararg resolvers: TagResolver): MutableComponent {
        return FormattingUtil.parse("<red>\uD83D\uDDE1</red> ${FormattingUtil.rawLang(key)}", *resolvers)
    }
}
