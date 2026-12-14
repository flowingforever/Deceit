package io.github.flowingforever.deceit.module

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.github.flowingforever.deceit.Deceit
import net.casual.arcade.minigame.data.MinigameData
import net.casual.arcade.minigame.data.MinigameDataProvider
import net.casual.arcade.minigame.data.MinigameDataType
import net.casual.arcade.utils.file.ReadableArchive
import net.casual.arcade.utils.file.ReadableArchive.Companion.parseJson
import net.casual.arcade.utils.math.location.Location
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer

class DeceitMapData(
    val name: String = "...?",
    val id: Identifier = Deceit.id("unknown"),
    val credits: String = "Made by ???",
    val spawn: Location = Location.DEFAULT,
    val initialTime: Int = 4800,
    val bellHandoutTime: Int = initialTime / 2,
    val explorationPhaseTime: Int = 400,
    val addedTime: Int = 400
) : MinigameData {

    override fun type(): MinigameDataType<*> = type

    companion object : MinigameDataProvider<DeceitMapData> {
        private const val DATA_FILE = "deceit_map_data.json"

        val DEFAULT = DeceitMapData()

        override val type: MinigameDataType<DeceitMapData> = MinigameDataType(Deceit.id("map_data"))

        val codec: Codec<DeceitMapData> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.optionalFieldOf("name", "...?").forGetter(DeceitMapData::name),
                Identifier.CODEC.optionalFieldOf("id", Deceit.id("unknown")).forGetter(DeceitMapData::id),
                Codec.STRING.optionalFieldOf("credits", "Made by ???").forGetter(DeceitMapData::credits),
                Location.CODEC.optionalFieldOf("spawn", Location.DEFAULT).forGetter(DeceitMapData::spawn),
                Codec.INT.optionalFieldOf("initial_time", 4800).forGetter(DeceitMapData::initialTime),
                Codec.INT.optionalFieldOf("bell_handout_time", 2400).forGetter(DeceitMapData::bellHandoutTime),
                Codec.INT.optionalFieldOf("exploration_phase_time", 400).forGetter(DeceitMapData::explorationPhaseTime),
                Codec.INT.optionalFieldOf("added_time", 400).forGetter(DeceitMapData::addedTime)
            ).apply(instance, ::DeceitMapData)
        }

        override fun get(archive: ReadableArchive, server: MinecraftServer): DeceitMapData {
            return archive.parseJson(DATA_FILE, this.codec, server).getOrThrow()
        }
    }
}
