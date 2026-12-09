package net.dzultra.ui_utils_updated;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.jspecify.annotations.NonNull;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return net.dzultra.ui_utils_updated.config.ConfigScreenFactory::create;
    }
}
