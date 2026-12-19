package org.example.chatlab.provider;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AIProviderFactory {

    private final Map<String, AIProvider> providers;

    public AIProviderFactory(Map<String, AIProvider> providers) {
        this.providers = providers;
    }

    public AIProvider getProvider(String providerName) {

        AIProvider provider = providers.get(providerName.toLowerCase());

        if (provider == null) {
            throw new IllegalArgumentException(
                    "No such provider " + providerName);
        }

        return provider;


    }


}
