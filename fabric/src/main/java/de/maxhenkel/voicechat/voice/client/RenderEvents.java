package de.maxhenkel.voicechat.voice.client;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.onboarding.OnboardingManager;
import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.plugins.ClientPluginManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.Window;
import net.minecraft.client.render.BufferBuilder;
import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class RenderEvents {

    private static final Identifier MICROPHONE_ICON = new Identifier(Voicechat.MODID, "textures/icons/microphone.png");
    private static final Identifier WHISPER_MICROPHONE_ICON = new Identifier(Voicechat.MODID, "textures/icons/microphone_whisper.png");
    private static final Identifier MICROPHONE_OFF_ICON = new Identifier(Voicechat.MODID, "textures/icons/microphone_off.png");
    private static final Identifier SPEAKER_ICON = new Identifier(Voicechat.MODID, "textures/icons/speaker.png");
    private static final Identifier WHISPER_SPEAKER_ICON = new Identifier(Voicechat.MODID, "textures/icons/speaker_whisper.png");
    private static final Identifier SPEAKER_OFF_ICON = new Identifier(Voicechat.MODID, "textures/icons/speaker_off.png");
    private static final Identifier DISCONNECT_ICON = new Identifier(Voicechat.MODID, "textures/icons/disconnected.png");
    private static final Identifier GROUP_ICON = new Identifier(Voicechat.MODID, "textures/icons/group.png");

    private final MinecraftClient minecraft;

    public RenderEvents() {
        minecraft = MinecraftClient.getInstance();
        ClientCompatibilityManager.INSTANCE.onRenderNamePlate(this::onRenderName);
        ClientCompatibilityManager.INSTANCE.onRenderHUD(this::onRenderHUD);
    }

    private void onRenderHUD(float tickDelta) {
        if (!shouldShowIcons()) {
            return;
        }
        if (VoicechatClient.CLIENT_CONFIG.hideIcons.get()) {
            return;
        }
        if (!VoicechatClient.CLIENT_CONFIG.showHudIcons.get()) {
            return;
        }

        ClientPlayerStateManager manager = ClientManager.getPlayerStateManager();
        ClientVoicechat client = ClientManager.getClient();

        if (manager.isDisconnected() && isStartup()) {
            return;
        }

        if (!ClientPluginManager.instance().shouldRenderHudIcons()) {
            return;
        }

        if (manager.isDisconnected()) {
            renderIcon(DISCONNECT_ICON);
        } else if (manager.isDisabled()) {
            renderIcon(SPEAKER_OFF_ICON);
        } else if (manager.isMuted() && VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.VOICE)) {
            renderIcon(MICROPHONE_OFF_ICON);
        } else if (client != null && client.getMicThread() != null) {
            if (client.getMicThread().isWhispering()) {
                renderIcon(WHISPER_MICROPHONE_ICON);
            } else if (client.getMicThread().isTalking()) {
                renderIcon(MICROPHONE_ICON);
            }
        }

        if (manager.getGroupID() != null && VoicechatClient.CLIENT_CONFIG.showGroupHud.get()) {
            GroupChatManager.renderIcons();
        }
    }

    private boolean isStartup() {
        ClientVoicechat client = ClientManager.getClient();
        return client != null && (System.currentTimeMillis() - client.getStartTime()) < 5000;
    }

    private void renderIcon(Identifier texture) {
        GlStateManager.pushMatrix();
        Window scaledResolution = new Window(minecraft);
        minecraft.getTextureManager().bindTexture(texture);
        int posX = VoicechatClient.CLIENT_CONFIG.hudIconPosX.get();
        int posY = VoicechatClient.CLIENT_CONFIG.hudIconPosY.get();
        if (posX < 0) {
            GlStateManager.translate(scaledResolution.getWidth(), 0D, 0D);
        }
        if (posY < 0) {
            GlStateManager.translate(0D, scaledResolution.getHeight(), 0D);
        }
        GlStateManager.translate(posX, posY, 0D);
        float scale = VoicechatClient.CLIENT_CONFIG.hudIconScale.get().floatValue();
        GlStateManager.scale(scale, scale, 1F);

        Screen.drawTexture(posX < 0 ? -16 : 0, posY < 0 ? -16 : 0, 0, 0, 16, 16, 16, 16);
        GlStateManager.popMatrix();
    }

    private void onRenderName(Entity entity, String str, double x, double y, double z, int maxDistance) {
        if (str == null) {
            return;
        }
        if (!shouldShowIcons()) {
            return;
        }
        if (VoicechatClient.CLIENT_CONFIG.hideIcons.get()) {
            return;
        }
        if (!VoicechatClient.CLIENT_CONFIG.showNametagIcons.get()) {
            return;
        }
        if (!(entity instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) entity;
        if (entity == minecraft.player) {
            return;
        }

        if (!minecraft.options.hudHidden) {
            ClientPlayerStateManager manager = ClientManager.getPlayerStateManager();
            ClientVoicechat client = ClientManager.getClient();
            UUID groupId = manager.getGroup(player);

            if (client != null && client.getTalkCache().isWhispering(player)) {
                renderPlayerIcon(player, str, x, y, z, maxDistance, WHISPER_SPEAKER_ICON);
            } else if (client != null && client.getTalkCache().isTalking(player)) {
                renderPlayerIcon(player, str, x, y, z, maxDistance, SPEAKER_ICON);
            } else if (manager.isPlayerDisconnected(player)) {
                renderPlayerIcon(player, str, x, y, z, maxDistance, DISCONNECT_ICON);
            } else if (groupId != null && !groupId.equals(manager.getGroupID())) {
                renderPlayerIcon(player, str, x, y, z, maxDistance, GROUP_ICON);
            } else if (manager.isPlayerDisabled(player)) {
                renderPlayerIcon(player, str, x, y, z, maxDistance, SPEAKER_OFF_ICON);
            }
        }
    }

    private void renderPlayerIcon(PlayerEntity entity, String str, double x, double y, double z, int maxDistance, Identifier texture) {
        if (!ClientPluginManager.instance().shouldRenderPlayerIcons(entity.getUuid(), texture == DISCONNECT_ICON)) {
            return;
        }
        EntityRenderDispatcher renderManager = minecraft.getEntityRenderManager();
        boolean isThirdPersonFrontal = renderManager.options.perspective == 2;
        int verticalShift = "deadmau5".equals(str) ? -10 : 0;

        float height = entity.height + 0.5F - (entity.isSneaking() ? 0.25F : 0F);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + height, z);
        GL11.glNormal3f(0F, 1F, 0F);
        GlStateManager.rotate(-renderManager.yaw, 0F, 1F, 0F);
        GlStateManager.rotate((float) (isThirdPersonFrontal ? -1 : 1) * renderManager.pitch, 1F, 0F, 0F);
        GlStateManager.scale(-0.025F, -0.025F, 0.025F);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);

        if (!entity.isSneaking()) {
            GlStateManager.disableDepthTest();
        }

        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        int halfNameWidth = minecraft.textRenderer.getStringWidth(str) / 2;
        GlStateManager.translate(halfNameWidth, verticalShift - 1F, 0F);
        if (!entity.isSneaking()) {
            drawIcon(texture, true);
            GlStateManager.enableDepthTest();
        }

        GlStateManager.depthMask(true);
        drawIcon(texture, entity.isSneaking());
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.popMatrix();
    }

    private void drawIcon(Identifier texture, boolean transparent) {
        minecraft.getTextureManager().bindTexture(texture);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, VertexFormats.POSITION_TEXTURE_COLOR);
        bufferbuilder.vertex(2D, 10D, 0D).texture(0D, 1D).color(255, 255, 255, transparent ? 32 : 255).next();
        bufferbuilder.vertex(2D + 10D, 10D, 0D).texture(1D, 1D).color(255, 255, 255, transparent ? 32 : 255).next();
        bufferbuilder.vertex(2D + 10D, 0D, 0D).texture(1D, 0D).color(255, 255, 255, transparent ? 32 : 255).next();
        bufferbuilder.vertex(2D, 0D, 0D).texture(0D, 0D).color(255, 255, 255, transparent ? 32 : 255).next();
        tessellator.draw();
    }

    private boolean shouldShowIcons() {
        if (ClientPluginManager.instance().shouldForceShowIcons()) {
            return true;
        }
        if (OnboardingManager.isOnboarding()) {
            return false;
        }
        if (ClientManager.getClient() != null && ClientManager.getClient().getConnection() != null && ClientManager.getClient().getConnection().isInitialized()) {
            return true;
        }
        return minecraft.getServer() == null || minecraft.getServer().isPublished();
    }

}
