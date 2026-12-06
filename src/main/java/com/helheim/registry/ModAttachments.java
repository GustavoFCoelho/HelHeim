package com.helheim.registry;

import com.helheim.Helheim;
import com.helheim.traversal.ReturnAnchor;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;

/**
 * Vínculo de retorno de cada jogador: a fogueira das almas de onde ele partiu.
 *
 * <p>Fica preso à entidade do jogador e é gravado junto com o {@code playerdata/<uuid>.dat},
 * de modo que sobrevive a salvar, sair e reiniciar o servidor. Cada jogador tem o seu próprio
 * vínculo; nada é compartilhado em escala de mundo.</p>
 */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Helheim.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<ReturnAnchor>>> RETURN_ANCHOR =
            ATTACHMENT_TYPES.register("return_anchor", () -> new Serializer().type());

    private ModAttachments() {
    }

    /**
     * Grava a âncora como NBT. Vínculo vazio não é gravado: o jogador simplesmente fica sem a
     * chave, e ao recarregar o valor padrão (sem vínculo) volta a valer.
     */
    private static final class Serializer implements IAttachmentSerializer<Tag, Optional<ReturnAnchor>> {
        private static final Codec<ReturnAnchor> CODEC = ReturnAnchor.CODEC;

        AttachmentType<Optional<ReturnAnchor>> type() {
            return AttachmentType.<Optional<ReturnAnchor>>builder(Optional::empty)
                    .serialize(this)
                    .build();
        }

        @Override
        public Optional<ReturnAnchor> read(IAttachmentHolder holder, Tag tag, HolderLookup.Provider provider) {
            return Optional.of(CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
                    .getOrThrow(msg -> new IllegalStateException("Vínculo de retorno corrompido: " + msg)));
        }

        @Override
        public Tag write(Optional<ReturnAnchor> value, HolderLookup.Provider provider) {
            return value.map(anchor -> CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), anchor)
                            .getOrThrow(msg -> new IllegalStateException("Vínculo de retorno não gravável: " + msg)))
                    .orElse(null);
        }
    }
}
