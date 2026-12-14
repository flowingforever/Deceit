package io.github.flowingforever.deceit.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.github.flowingforever.deceit.Deceit
import io.github.flowingforever.deceit.util.FormattingUtil
import io.github.flowingforever.deceit.util.MessageUtil
import net.casual.arcade.commands.CommandTree
import net.casual.arcade.commands.argument
import net.casual.arcade.commands.literal
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.permissions.Permission
import net.minecraft.server.permissions.PermissionLevel

object ConfigCommand : CommandTree<CommandSourceStack> {

    override fun create(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
        return CommandTree.buildLiteral("deceitconfig") {
            requires { it.permissions().hasPermission(Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS)) }

            literal("reload") {
                executes { ctx ->
                    Deceit.config.reload()
                    ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reloaded_main"))
                    Command.SINGLE_SUCCESS
                }
            }

            literal("reset") {
                executes { ctx ->
                    Deceit.config.reset()
                    ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reset_main"))
                    Command.SINGLE_SUCCESS
                }
            }

            literal("role") {
                argument("role", StringArgumentType.word()) {
                    suggests { _, builder ->
                        Deceit.roleManager.registry.keys.forEach { builder.suggest(it) }
                        builder.buildFuture()
                    }
                    literal("reload") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "role")
                            val role = Deceit.roleManager.getRole(id) ?: return@executes unknown(ctx.source, "role", id)
                            role.reload()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reloaded", FormattingUtil.unparsed("id", role.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                    literal("reset") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "role")
                            val role = Deceit.roleManager.getRole(id) ?: return@executes unknown(ctx.source, "role", id)
                            role.reset()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reset", FormattingUtil.unparsed("id", role.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                }
            }

            literal("ability") {
                argument("ability", StringArgumentType.word()) {
                    suggests { _, builder ->
                        Deceit.abilityManager.registry.keys.forEach { builder.suggest(it) }
                        builder.buildFuture()
                    }
                    literal("reload") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "ability")
                            val ability = Deceit.abilityManager.getAbility(id) ?: return@executes unknown(ctx.source, "ability", id)
                            ability.reload()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reloaded", FormattingUtil.unparsed("id", ability.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                    literal("reset") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "ability")
                            val ability = Deceit.abilityManager.getAbility(id) ?: return@executes unknown(ctx.source, "ability", id)
                            ability.reset()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reset", FormattingUtil.unparsed("id", ability.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                }
            }

            literal("modifier") {
                argument("modifier", StringArgumentType.word()) {
                    suggests { _, builder ->
                        Deceit.modifierManager.registry.keys.forEach { builder.suggest(it) }
                        builder.buildFuture()
                    }
                    literal("reload") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "modifier")
                            val mod = Deceit.modifierManager.getModifier(id) ?: return@executes unknown(ctx.source, "modifier", id)
                            mod.reload()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reloaded", FormattingUtil.unparsed("id", mod.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                    literal("reset") {
                        executes { ctx ->
                            val id = StringArgumentType.getString(ctx, "modifier")
                            val mod = Deceit.modifierManager.getModifier(id) ?: return@executes unknown(ctx.source, "modifier", id)
                            mod.reset()
                            ctx.source.sendSystemMessage(MessageUtil.formatLang("deceit.command.config.reset", FormattingUtil.unparsed("id", mod.id)))
                            Command.SINGLE_SUCCESS
                        }
                    }
                }
            }
        }
    }

    private fun unknown(source: CommandSourceStack, kind: String, id: String): Int {
        source.sendSystemMessage(MessageUtil.formatLang(
            "deceit.command.config.unknown",
            FormattingUtil.unparsed("kind", kind),
            FormattingUtil.unparsed("id", id)
        ))
        return Command.SINGLE_SUCCESS
    }
}
