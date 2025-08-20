package dev.bakuplayz.spigotstore.persistence.yaml.api

interface PersistentYamlKey {

    fun getPath(): String


    fun getDefaultValue(): Any

}