package uz.kidsbase.animalsound.feature.animals.data

import uz.kidsbase.animalsound.feature.animals.domain.Animal
import uz.kidsbase.animalsound.feature.animals.domain.AnimalRepository

class AnimalRepositoryImpl : AnimalRepository {
    private val animals: List<Animal> = AnimalCatalog.animals
    private val byId = animals.associateBy { it.id }

    override fun all(): List<Animal> = animals
    override fun byId(id: String): Animal? = byId[id]
}
