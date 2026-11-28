package com.adrium.opt;

public class AdriumConfig {
    public enum Profile {
        BALANCED,
        ADRENO_MAX,
        SHADER_SAFE
    }

    public Profile profile = Profile.BALANCED;
    public boolean entityParticleCulling = true;
    public boolean frameBudgetGuard = true;
    public boolean zeroAllocationHotPath = true;
    public boolean shaderLoadGuard = true;
    public int cullingDistance = 64;
    public int shaderCullingDistance = 48;

    public void applyProfile(Profile selected) {
        this.profile = selected;
        switch (selected) {
            case ADRENO_MAX -> {
                this.entityParticleCulling = true;
                this.frameBudgetGuard = true;
                this.zeroAllocationHotPath = true;
                this.shaderLoadGuard = true;
                this.cullingDistance = 48;
                this.shaderCullingDistance = 32;
            }
            case SHADER_SAFE -> {
                this.entityParticleCulling = true;
                this.frameBudgetGuard = true;
                this.zeroAllocationHotPath = true;
                this.shaderLoadGuard = true;
                this.cullingDistance = 80;
                this.shaderCullingDistance = 64;
            }
            case BALANCED -> {
                this.entityParticleCulling = true;
                this.frameBudgetGuard = true;
                this.zeroAllocationHotPath = true;
                this.shaderLoadGuard = true;
                this.cullingDistance = 64;
                this.shaderCullingDistance = 48;
            }
        }
        sanitize();
    }

    public void sanitize() {
        if (this.cullingDistance < 16) {
            this.cullingDistance = 16;
        } else if (this.cullingDistance > 256) {
            this.cullingDistance = 256;
        }

        if (this.shaderCullingDistance < 16) {
            this.shaderCullingDistance = 16;
        } else if (this.shaderCullingDistance > this.cullingDistance) {
            this.shaderCullingDistance = this.cullingDistance;
        }
    }
}
