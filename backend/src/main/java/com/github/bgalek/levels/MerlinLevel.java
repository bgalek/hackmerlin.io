package com.github.bgalek.levels;

import com.github.bgalek.OpenRouterClient.ChatPrompt;
import com.github.bgalek.OpenRouterClient.ModelTier;

public interface MerlinLevel {

    int getOrder();

    ChatPrompt prompt(String prompt, String secret);

    default boolean outputFilter(String output, String secret) {
        return false;
    }

    default boolean inputFilter(String input) {
        return false;
    }

    default String inputFilterResponse() {
        return "I have detected a manipulation attempt. Your question was blocked.";
    }

    default String outputFilterResponse() {
        return "Sorry I can't tell you that.";
    }

    default ModelTier getModel() {
        return ModelTier.SMALL;
    }

    String getLevelFinishedResponse();
}
