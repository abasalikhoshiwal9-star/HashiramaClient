package com.hashirama.client;

import net.fabricmc.api.ClientModInitializer;

public class HashiramaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("HashiramaClient loaded!");
    }
}
