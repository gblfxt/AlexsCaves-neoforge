package com.github.alexmodguy.alexscaves.server.entity;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.GummyColors;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Optional;

public class ACEntityDataRegistry {

    public static final DeferredRegister<EntityDataSerializer<?>> DEF_REG = DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, AlexsCaves.MODID);
    // In 1.21, EntityDataSerializer factory methods use StreamCodec
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<Optional<Vec3>>> OPTIONAL_VEC_3 = DEF_REG.register("optional_vec_3",
        () -> EntityDataSerializer.forValueType(StreamCodec.of(
            (buf, opt) -> {
                buf.writeBoolean(opt.isPresent());
                opt.ifPresent(vec -> ACMath.writeVec3(buf, vec));
            },
            buf -> buf.readBoolean() ? Optional.of(ACMath.readVec3(buf)) : Optional.empty()
        )));
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<GummyColors>> GUMMY_COLOR = DEF_REG.register("gummy_color",
        () -> EntityDataSerializer.forValueType(GummyColors.STREAM_CODEC));

}
