package dev.bakuplayz.spigotstore.persistence.yaml.observers

import dev.bakuplayz.spigotstore.persistence.yaml.api.PersistentYamlKey

interface PersistentYamlValueObserver {

    fun <T> onValueChanged(key: PersistentYamlKey, value: T)

}