package com.adrium.opt;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AdriumConfigScreen extends Screen {
    private enum Category {
        ADRENO_GPU("Adreno & GPU"),
        SHADER_PACE("Shader & Pace"),
        PROFILES("Profil Cepat");

        final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private final Screen parent;
    private final AdriumConfig workingConfig;
    private Category activeCategory = Category.ADRENO_GPU;
    private String hoveredInfo = "Pilih opsi untuk melihat dampaknya pada Adreno dan shader.";

    public AdriumConfigScreen(Screen parent) {
        super(Component.literal("Adrium v1.0.1 Settings"));
        this.parent = parent;
        this.workingConfig = copyConfig(AdriumConfigManager.get());
    }

    private static AdriumConfig copyConfig(AdriumConfig src) {
        AdriumConfig copy = new AdriumConfig();
        copy.profile = src.profile;
        copy.entityParticleCulling = src.entityParticleCulling;
        copy.frameBudgetGuard = src.frameBudgetGuard;
        copy.zeroAllocationHotPath = src.zeroAllocationHotPath;
        copy.shaderLoadGuard = src.shaderLoadGuard;
        copy.cullingDistance = src.cullingDistance;
        copy.shaderCullingDistance = src.shaderCullingDistance;
        copy.sanitize();
        return copy;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int leftX = 16;
        int tabWidth = 110;
        int tabHeight = 22;
        int startY = 36;

        // Panel kiri: Kategori ala Sodium
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Category cat = categories[i];
            int y = startY + (i * 26);
            Button tabBtn = Button.builder(
                    Component.literal((activeCategory == cat ? "> " : "") + cat.label),
                    btn -> {
                        this.activeCategory = cat;
                        this.init();
                    }
            ).bounds(leftX, y, tabWidth, tabHeight).build();
            this.addRenderableWidget(tabBtn);
        }

        // Panel tengah: Kontrol opsi sesuai kategori aktif
        int optX = leftX + tabWidth + 16;
        int optWidth = Math.max(160, this.width - optX - 16);
        int optY = startY;

        if (activeCategory == Category.ADRENO_GPU) {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Entity/Particle Culling: " + (workingConfig.entityParticleCulling ? "ON" : "OFF")),
                    btn -> {
                        workingConfig.entityParticleCulling = !workingConfig.entityParticleCulling;
                        hoveredInfo = "Mengurangi beban render entitas kecil & partikel jauh pada GPU Adreno.";
                        this.init();
                    }
            ).bounds(optX, optY, optWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Culling Distance: " + workingConfig.cullingDistance + "m (+16)"),
                    btn -> {
                        workingConfig.cullingDistance += 16;
                        if (workingConfig.cullingDistance > 256) {
                            workingConfig.cullingDistance = 16;
                        }
                        workingConfig.sanitize();
                        hoveredInfo = "Batas jarak culling utama (16-256m) di luar chunk rendering Sodium.";
                        this.init();
                    }
            ).bounds(optX, optY + 26, optWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Zero-Allocation Hot Path: " + (workingConfig.zeroAllocationHotPath ? "ON" : "OFF")),
                    btn -> {
                        workingConfig.zeroAllocationHotPath = !workingConfig.zeroAllocationHotPath;
                        hoveredInfo = "Menekan alokasi objek berulang di hot-path untuk membantu kestabilan 1% low.";
                        this.init();
                    }
            ).bounds(optX, optY + 52, optWidth, 20).build());
        } else if (activeCategory == Category.SHADER_PACE) {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Shader Load Guard (Iris): " + (workingConfig.shaderLoadGuard ? "ON" : "OFF")),
                    btn -> {
                        workingConfig.shaderLoadGuard = !workingConfig.shaderLoadGuard;
                        hoveredInfo = "Menyesuaikan batas beban tambahan di luar shader pass saat shader aktif.";
                        this.init();
                    }
            ).bounds(optX, optY, optWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Shader Culling Distance: " + workingConfig.shaderCullingDistance + "m (+16)"),
                    btn -> {
                        workingConfig.shaderCullingDistance += 16;
                        if (workingConfig.shaderCullingDistance > workingConfig.cullingDistance) {
                            workingConfig.shaderCullingDistance = 16;
                        }
                        workingConfig.sanitize();
                        hoveredInfo = "Batas jarak culling khusus saat shader aktif (maksimal sama dengan Culling Distance).";
                        this.init();
                    }
            ).bounds(optX, optY + 26, optWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Frame Budget Guard: " + (workingConfig.frameBudgetGuard ? "ON" : "OFF")),
                    btn -> {
                        workingConfig.frameBudgetGuard = !workingConfig.frameBudgetGuard;
                        hoveredInfo = "Membatasi beban non-kritis saat frame time melonjak agar frametime lebih rata.";
                        this.init();
                    }
            ).bounds(optX, optY + 52, optWidth, 20).build());
        } else {
            for (int i = 0; i < AdriumConfig.Profile.values().length; i++) {
                AdriumConfig.Profile prof = AdriumConfig.Profile.values()[i];
                boolean selected = workingConfig.profile == prof;
                this.addRenderableWidget(Button.builder(
                        Component.literal((selected ? "[AKTIF] " : "") + "Profil: " + prof.name()),
                        btn -> {
                            workingConfig.applyProfile(prof);
                            hoveredInfo = "Preset " + prof.name() + " diterapkan ke seluruh opsi.";
                            this.init();
                        }
                ).bounds(optX, optY + (i * 26), optWidth, 20).build());
            }
        }

        // Tombol bawah: Reset & Save
        int bottomY = this.height - 28;
        int btnW = 110;

        this.addRenderableWidget(Button.builder(
                Component.literal("Reset Default"),
                btn -> {
                    workingConfig.applyProfile(AdriumConfig.Profile.BALANCED);
                    hoveredInfo = "Seluruh opsi dikembalikan ke profil BALANCED.";
                    this.init();
                }
        ).bounds(leftX, bottomY, btnW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Save & Done"),
                btn -> {
                    AdriumConfig target = AdriumConfigManager.get();
                    target.profile = workingConfig.profile;
                    target.entityParticleCulling = workingConfig.entityParticleCulling;
                    target.frameBudgetGuard = workingConfig.frameBudgetGuard;
                    target.zeroAllocationHotPath = workingConfig.zeroAllocationHotPath;
                    target.shaderLoadGuard = workingConfig.shaderLoadGuard;
                    target.cullingDistance = workingConfig.cullingDistance;
                    target.shaderCullingDistance = workingConfig.shaderCullingDistance;
                    target.sanitize();
                    AdriumConfigManager.save();
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(this.parent);
                    }
                }
        ).bounds(this.width - btnW - 16, bottomY, btnW, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);

        // Kotak informasi & dampak di bagian bawah atas tombol aksi
        int infoY = this.height - 52;
        guiGraphics.drawString(this.font, hoveredInfo, 16, infoY, 0xA0E7E5, false);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
