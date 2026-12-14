package com.ghostsoul;

public class CommonProxy {
    public void init() {}

    /** Resposta do servidor; só tem efeito no cliente (ver ClientProxy). */
    public void onState(SoulNetworkHandler.State state) {}
}
